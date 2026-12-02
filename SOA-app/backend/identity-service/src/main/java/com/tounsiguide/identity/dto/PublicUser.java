package com.tounsiguide.identity.dto;

import com.tounsiguide.identity.domain.User;

/**
 * What anyone (even a visitor) may know about an account: the name and the picture shown next to its posts.
 * Never the e-mail address or the roles.
 */
public record PublicUser(String id, String displayName, String avatarUrl) {

    public static PublicUser from(User user) {
        return new PublicUser(user.getId(), user.getDisplayName(), UserResponse.avatarUrl(user.getAvatarMediaId()));
    }
}
