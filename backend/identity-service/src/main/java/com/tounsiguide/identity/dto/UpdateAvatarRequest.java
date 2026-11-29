package com.tounsiguide.identity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Body of PUT /api/v1/users/me/avatar: the id returned by POST /api/v1/media?purpose=AVATAR. */
public record UpdateAvatarRequest(
        @NotBlank(message = "L'identifiant de la photo est obligatoire")
        @Pattern(regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$",
                message = "Identifiant de photo invalide")
        String mediaId
) {
}
