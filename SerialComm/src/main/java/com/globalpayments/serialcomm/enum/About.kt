package com.globalpayments.serialcomm.enum

data class About(
    val affiliation: String = "",
    val versionPSU: String = "",
    val versionLAC: String = "",
    val model: String = "",
    val sn: String = "",
    val typeConnectPSU: String = "",
    val typeConnectHost: String = "",
    val signal: Int = 0,
    val assignment: String = "",
    val ip: String = "",
    val netmask: String = "",
    val dns: String = "",
    val physicalAddress: String = "",
    val versionAXO: String = ""
)
