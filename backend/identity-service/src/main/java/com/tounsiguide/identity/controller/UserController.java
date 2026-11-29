package com.tounsiguide.identity.controller;

import com.tounsiguide.identity.dto.PublicUser;
import com.tounsiguide.identity.dto.UpdateAvatarRequest;
import com.tounsiguide.identity.dto.UserResponse;
import com.tounsiguide.identity.dto.UserSummary;
import com.tounsiguide.identity.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        return userService.getMe(jwt.getSubject());
    }

    /** Sets the caller's profile picture (id of a media uploaded with purpose AVATAR). */
    @PutMapping("/me/avatar")
    public UserResponse setAvatar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UpdateAvatarRequest request) {
        return userService.setAvatar(jwt.getSubject(), request.mediaId());
    }

    /** Removes the caller's profile picture (the initials are shown again). */
    @DeleteMapping("/me/avatar")
    public UserResponse removeAvatar(@AuthenticationPrincipal Jwt jwt) {
        return userService.setAvatar(jwt.getSubject(), null);
    }

    /**
     * Public (no token): name and picture of up to 100 accounts, {@code ?ids=a,b,c}. Unknown ids are left out.
     * Never returns the e-mail address or the roles.
     */
    @GetMapping("/public")
    public List<PublicUser> publicProfiles(@RequestParam(name = "ids", required = false) List<String> ids) {
        return userService.publicProfiles(ids);
    }

    /** Profil minimal (id + nom affiché) pour tout utilisateur authentifié. */
    @GetMapping("/{id}")
    public UserSummary summary(@PathVariable String id) {
        return userService.getSummary(id);
    }
}
