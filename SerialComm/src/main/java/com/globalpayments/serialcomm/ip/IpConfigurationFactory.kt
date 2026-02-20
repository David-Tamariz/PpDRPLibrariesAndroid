package com.globalpayments.serialcomm.ip

import com.globalpayments.serialcomm.utils.configuration.ConfigurationFormat
import com.globalpayments.serialcomm.utils.configuration.ConfigurationFormatter
import com.globalpayments.serialcomm.utils.portconfig.IpPortConfigIniSource
import com.globalpayments.serialcomm.utils.portconfig.IpPortConfigLocalSource

class IpConfigurationFactory {
    fun getConfigurationFormat(datOriginFormat: ConfigurationFormat): ConfigurationFormatter<IpPortConfig> {
        return when(datOriginFormat){
            ConfigurationFormat.LOCAL -> IpPortConfigLocalSource()
            ConfigurationFormat.INI -> IpPortConfigIniSource()
            ConfigurationFormat.JSON -> IpPortConfigLocalSource()
            ConfigurationFormat.DB -> IpPortConfigLocalSource()
            ConfigurationFormat.SHARED -> IpPortConfigLocalSource()
        }
    }
}