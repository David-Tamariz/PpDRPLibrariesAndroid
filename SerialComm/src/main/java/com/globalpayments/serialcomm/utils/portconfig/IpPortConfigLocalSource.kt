package com.globalpayments.serialcomm.utils.portconfig

import com.globalpayments.serialcomm.ip.IpPortConfig
import com.globalpayments.serialcomm.utils.configuration.ConfigurationFormatter

class IpPortConfigLocalSource : ConfigurationFormatter<IpPortConfig> {
    override fun format(): IpPortConfig {
        val IpPort = IpPortConfig()
        IpPort.mIpPort = 5050
        return IpPort
    }
}