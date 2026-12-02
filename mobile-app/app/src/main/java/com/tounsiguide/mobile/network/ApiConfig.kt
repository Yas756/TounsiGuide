package com.tounsiguide.mobile.network

/**
 * The ONLY place where the server address is chosen.
 *
 * - Android Studio emulator: USE_EMULATOR = true. 10.0.2.2 is the emulator's alias for the PC's own localhost.
 * - Physical phone: USE_EMULATOR = false and PHONE_SERVER_IP = the PC's IPv4 address
 *   (Windows: run `ipconfig`, read "Adresse IPv4" of the Wi-Fi adapter). Phone and PC on the same Wi-Fi.
 *   That IP must also be listed in res/xml/network_security_config.xml (cleartext HTTP is allowed only there).
 */
object ApiConfig {
    const val USE_EMULATOR = true
    const val EMULATOR_HOST_IP = "10.0.2.2"
    const val PHONE_SERVER_IP = "192.168.1.10"

    val SERVER_IP = if (USE_EMULATOR) EMULATOR_HOST_IP else PHONE_SERVER_IP

    /** API Gateway: single entry point of the backend (posts, comments, places, users). */
    val GATEWAY_URL = "http://$SERVER_IP:8080/"

    /** Keycloak: identity provider that issues the JWT access token. */
    val KEYCLOAK_URL = "http://$SERVER_IP:8180/"

    /** Keycloak realm and public client declared for the mobile app. */
    const val REALM = "tounsiguide"
    const val CLIENT_ID = "tounsiguide-mobile"

    /** The API returns media paths like "/api/v1/media/{id}/file": we prefix them with the gateway address. */
    fun mediaUrl(path: String): String = GATEWAY_URL.trimEnd('/') + path
}
