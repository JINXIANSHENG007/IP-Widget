package com.w2sv.domain.networking

/**
 * Transport carrying the current default internet route. Widget and home-screen presentation
 * use it to choose between Wi-Fi and cellular properties.
 */
enum class ActiveNetworkTransport {
    Wifi,
    Cellular,
    None
}
