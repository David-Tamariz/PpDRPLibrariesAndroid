package com.globalpayments.serialcomm.utils.configuration

interface ConfigurationFormatter <T> {
    fun format(): T
}