package com.tounsiguide.identity.service;

import com.tounsiguide.identity.config.SecurityProperties;
import com.tounsiguide.identity.domain.Role;
import com.tounsiguide.identity.domain.User;
import com.tounsiguide.identity.dto.PageResponse;
import com.tounsiguide.identity.dto.PublicUser;
import com.tounsiguide.identity.dto.UserResponse;
import com.tounsiguide.identity.dto.UserSummary;
import com.tounsiguide.identity.exception.ApiException;
import com.tounsiguide.identity.keycloak.KeycloakRoleService;
import com.tounsiguide.identity.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Service
public class UserService {

    /** Limit of GET /api/v1/users/public?ids=… */
    public static final int MAX_PUBLIC_IDS = 100;

    private final UserRepository userRepository;
    private final SecurityProperties securityProperties;
    private final KeycloakRoleService keycloakRoleService;

    public UserService(UserRepository userRepository,
                       SecurityProperties securityProperties,
                       KeycloakRoleService keycloakRoleService) {
        this.userRepository = userRepository;
        this.securityProperties = securityProperties;
        this.keycloakRoleService = keycloakRoleService;
    }

    @Transactional(readOnly = true)
    public UserResponse getMe(String userId) {
        return UserResponse.from(find(userId));
    }

    @Transactional
    public UserResponse getMe(Jwt jwt) {
        String userId = jwt.getSubject();
        if (!securityProperties.isKeycloakMode()) {
            return UserResponse.from(find(userId));
        }
        User user = userRepository.findById(userId)
                .orElseGet(() -> provisionFromKeycloakJwt(jwt));
        return UserResponse.from(user);
    }

    private User provisionFromKeycloakJwt(Jwt jwt) {
        String sub = jwt.getSubject();
        String email = firstNonBlank(jwt.getClaimAsString("email"),
                jwt.getClaimAsString("preferred_username"),
                sub + "@keycloak.local").trim().toLowerCase(Locale.ROOT);
        String name = firstNonBlank(jwt.getClaimAsString("name"),
                jwt.getClaimAsString("preferred_username"),
                email).trim();
        if (name.length() > 60) {
            name = name.substring(0, 60);
        }
        Set<Role> roles = EnumSet.of(Role.MEMBER);
        List<String> claimRoles = jwt.getClaimAsStringList("roles");
        if (claimRoles != null) {
            for (String r : claimRoles) {
                try {
                    roles.add(Role.valueOf(r));
                } catch (IllegalArgumentException ignored) {
                    // Ignore Keycloak built-in roles not in Role enum
                }
            }
        }
        return userRepository.save(User.fromKeycloak(sub, email, name, roles));
    }

    private static String firstNonBlank(String... candidates) {
        for (String c : candidates) {
            if (c != null && !c.isBlank()) {
                return c;
            }
        }
        return "";
    }

    @Transactional(readOnly = true)
    public UserSummary getSummary(String userId) {
        return UserSummary.from(find(userId));
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> list(Pageable pageable) {
        Page<User> page = userRepository.findAll(pageable);
        return new PageResponse<>(page.getContent().stream().map(UserResponse::from).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    /**
     * Remplace les rôles d'un utilisateur. MEMBER est toujours conservé. Un administrateur ne peut pas
     * se retirer lui-même le rôle ADMIN (évite de se retrouver sans administrateur par erreur).
     * Les access tokens déjà émis gardent leurs anciens rôles jusqu'à leur expiration (15 min par défaut).
     */
    @Transactional
    public UserResponse updateRoles(String actorId, String targetId, Set<Role> requested) {
        User target = find(targetId);
        Set<Role> newRoles = EnumSet.of(Role.MEMBER);
        newRoles.addAll(requested);
        if (actorId.equals(targetId) && !newRoles.contains(Role.ADMIN)) {
            throw ApiException.badRequest("Un administrateur ne peut pas retirer son propre rôle ADMIN");
        }
        target.getRoles().clear();
        target.getRoles().addAll(newRoles);
        User saved = userRepository.save(target);
        keycloakRoleService.syncRoles(targetId, newRoles);
        return UserResponse.from(saved);
    }

    /**
     * Ajoute un rôle en gardant les autres (idempotent). Utilisé par le Business Service pour BUSINESS_REP.
     * Le nouveau rôle apparaît dans les access tokens émis ensuite (connexion ou refresh).
     */
    @Transactional
    public UserResponse addRole(String targetId, Role role) {
        User target = find(targetId);
        if (target.getRoles().add(role)) {
            target = userRepository.save(target);
        }
        keycloakRoleService.assignRole(targetId, role);
        return UserResponse.from(target);
    }

    /** Sets (or, with null, removes) the caller's profile picture. */
    @Transactional
    public UserResponse setAvatar(String userId, String mediaId) {
        User user = find(userId);
        user.setAvatarMediaId(mediaId == null ? null : mediaId.toLowerCase(Locale.ROOT));
        return UserResponse.from(userRepository.save(user));
    }

    /**
     * Public name and picture of the given accounts (blank and duplicate ids ignored, unknown ids left out),
     * in the order asked. At most {@value #MAX_PUBLIC_IDS} ids (400 otherwise).
     */
    @Transactional(readOnly = true)
    public List<PublicUser> publicProfiles(List<String> requested) {
        if (requested == null) {
            return List.of();
        }
        Set<String> ids = new LinkedHashSet<>();
        for (String id : requested) {
            if (id != null && !id.isBlank()) {
                ids.add(id.trim());
            }
        }
        if (ids.size() > MAX_PUBLIC_IDS) {
            throw ApiException.badRequest("100 identifiants au maximum");
        }
        if (ids.isEmpty()) {
            return List.of();
        }
        Map<String, User> found = new HashMap<>();
        userRepository.findAllById(ids).forEach(user -> found.put(user.getId(), user));
        return ids.stream().map(found::get).filter(Objects::nonNull).map(PublicUser::from).toList();
    }

    private User find(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Utilisateur introuvable"));
    }
}
