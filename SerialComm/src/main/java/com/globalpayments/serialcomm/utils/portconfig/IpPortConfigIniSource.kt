package com.globalpayments.serialcomm.utils.portconfig

import com.globalpayments.serialcomm.ip.IpPortConfig
import com.globalpayments.serialcomm.utils.configuration.ConfigurationFormatter
import java.io.File
import java.util.Properties

class IpPortConfigIniSource : ConfigurationFormatter<IpPortConfig> {
    override fun format(): IpPortConfig {
        val IpPort = IpPortConfig()
        val configFile = File("config.ini")
        val props = Properties()
        configFile.inputStream().use {
            props.load(it)
        }
        IpPort.mIpPort = props.getProperty("port").toInt()

        return IpPort
    }
}