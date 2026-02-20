package com.globalpayments.serialcomm.usb.serial

import android.content.Context
import com.globalpayments.serialcomm.utils.configuration.ConfigurationFactory
import com.globalpayments.serialcomm.utils.configuration.ConfigurationFormat
import com.globalpayments.serialcomm.utils.configuration.ConfigurationFormatter
import com.globalpayments.serialcomm.utils.portconfig.SerialPortConfigLocalSource
import com.globalpayments.serialcomm.utils.portconfig.SerialPortConfigSharedSource

class SerialConfigurationFactory : ConfigurationFactory<SerialPortConfig> {
    override fun getConfigurationFormat(ctx: Context, dataOriginFormat: ConfigurationFormat): ConfigurationFormatter<SerialPortConfig> {
        return when(dataOriginFormat){
            ConfigurationFormat.LOCAL -> SerialPortConfigLocalSource()
            ConfigurationFormat.SHARED -> SerialPortConfigSharedSource(ctx)
            else -> SerialPortConfigLocalSource()
        }
    }
}