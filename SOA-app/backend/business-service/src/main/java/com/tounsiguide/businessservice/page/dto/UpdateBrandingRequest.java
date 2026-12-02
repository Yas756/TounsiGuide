package com.tounsiguide.businessservice.page.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Body of PUT /api/v1/business-pages/{id}/branding: the whole branding of the page. A null or empty field clears
 * it. Images are ids returned by POST /api/v1/media?purpose=PAGE_LOGO|PAGE_COVER|PAGE_BACKGROUND.
 */
public record UpdateBrandingRequest(
        @Pattern(regexp = UpdateBrandingRequest.UUID_OR_EMPTY, message = "Identifiant d'image invalide")
        String logoMediaId,

        @Pattern(regexp = UpdateBrandingRequest.UUID_OR_EMPTY, message = "Identifiant d'image invalide")
        String coverMediaId,

        @Pattern(regexp = UpdateBrandingRequest.UUID_OR_EMPTY, message = "Identifiant d'image invalide")
        String backgroundMediaId,

        @Pattern(regexp = UpdateBrandingRequest.COLOR_OR_EMPTY, message = "Couleur invalide (format #RRGGBB)")
        String themeColor,

        @Pattern(regexp = UpdateBrandingRequest.COLOR_OR_EMPTY, message = "Couleur invalide (format #RRGGBB)")
        String backgroundColor,

        @Size(max = 160, message = "160 caractères au maximum")
        String tagline
) {
    static final String UUID_OR_EMPTY =
            "^$|^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";
    static final String COLOR_OR_EMPTY = "^$|^#[0-9A-Fa-f]{6}$";
}
