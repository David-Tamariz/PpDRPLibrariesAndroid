package com.globalpayments.serialcomm.utils.configuration

import android.content.Context

interface ConfigurationFactory <T> {
    fun getConfigurationFormat(ctx: Context, datOriginFormat: ConfigurationFormat) : ConfigurationFormatter<T>
}