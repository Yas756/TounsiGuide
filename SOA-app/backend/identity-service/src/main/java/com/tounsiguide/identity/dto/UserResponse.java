package com.tounsiguide.identity.dto;

import com.tounsiguide.identity.domain.Role;
import com.tounsiguide.identity.domain.User;

import java.time.Instant;
import java.util.Set;
import java.util.TreeSet;

/**
 * The caller's own account (login, refresh, /users/me) or an account in the admin list.
 *
 * @param avatarUrl path of the profile picture on the Gateway ({@code /api/v1/media/{id}/file}), or null
 */
public record UserResponse(String id, String email, String displayName, Set<Role> roles, Instant createdAt,
                           String avatarUrl) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getDisplayName(),
                new TreeSet<>(user.getRoles()), user.getCreatedAt(), avatarUrl(user.getAvatarMediaId()));
    }

    /** Path of a media file on the Gateway (served by the community-service), or null. */
    public static String avatarUrl(String mediaId) {
        return mediaId == null ? null : "/api/v1/media/" + mediaId + "/file";
    }
}
