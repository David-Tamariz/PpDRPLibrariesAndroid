package com.globalpayments.serialcomm.enum

data class NetworkInfo (
    val type: String = "",
    val ipAddress: String = "",
    val netmask: String = "",
    val signalStrength: Int = 0,
    val dnsServers: List<String>,
    val mac: String = ""
)