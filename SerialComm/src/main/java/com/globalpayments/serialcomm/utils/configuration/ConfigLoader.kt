package com.globalpayments.serialcomm.utils.configuration

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.globalpayments.serialcomm.utils.entity.SerialConfig
import com.globalpayments.serialcomm.utils.entity.SerialConfigData
import com.globalpayments.serialcomm.utils.readJsonFile
import com.google.gson.Gson
import java.util.Locale

class ConfigLoader (
    ctx : Context
){
    companion object{
        val SERIALCOMM_SHARED_NAME = "LocalSerialConfig"
        val SERIALCOMM_PORT = "PortSerial"
        val SERIALCOMM_BAUDRATE = "baudRate"
        val SERIALCOMM_TIMEOUT = "timeout"
        val SERIALCOMM_PARITY = "parity"
        val SERIALCOMM_DATABITS = "databits"
        val SERIALCOMM_STOPBITS = "stopbits"
        val SERIALCOMM_FLOWCONTROL = "flowControl"
    }

    private val TAG = "LoadConfig"
    lateinit var ctx: Context
    lateinit var storage: SharedPreferences

    init {
        this.ctx = ctx
        storage = ctx.getSharedPreferences(SERIALCOMM_SHARED_NAME,0)
    }

    fun initSerialConfig(model: String = "DEFAULT"){
        var serialConfig = readConfig(model)
        Log.d(TAG, "initSerialConfig serialConfig[$serialConfig]")
        storage.edit().putString(SERIALCOMM_PORT, serialConfig.serialport).apply()
        storage.edit().putString(SERIALCOMM_BAUDRATE, serialConfig.baudrate).apply()
        storage.edit().putString(SERIALCOMM_TIMEOUT, serialConfig.timeout).apply()
    }

    fun setEnv(varName: String, varValue: String) {
        var varValue = ""
        storage.edit().putString(varName, varValue).apply()
    }

    fun getEnv(varName: String): String {
        var varValue: String?
        varValue = storage.getString(varName, "19200")
        return varValue ?: ""
    }

    fun readConfig(): SerialConfig {
        var strJSONObject = readJsonFile(this.ctx,"SerialConfig.json")
        Log.d(TAG, "readConfig  strJson: " + strJSONObject)

        var gson = Gson()
        var serialConfig = gson.fromJson(strJSONObject, SerialConfig::class.java)
        Log.d(TAG, "serialConfig.name:" + serialConfig.name)

        return serialConfig

    }

    fun readConfig(model: String): SerialConfig {
        var strJSONObject = readJsonFile(this.ctx, "SerialConfig.json")
        Log.d(TAG, "readConfig strJson: " + strJSONObject)

        var gson = Gson()
        var serialConfigs = gson.fromJson(strJSONObject, SerialConfigData::class.java)

        var strModel = model.uppercase(Locale.getDefault())

        if (model.isEmpty()){
            strModel = "DEFAULT"
        }
        var configDefault: SerialConfig = SerialConfig()

        for (config in serialConfigs.serialConfigs){
            if(config.name.startsWith(strModel)){
                return config
            }
            if(config.name.startsWith("DEFAULT")){  //almacena configurnación default. Si al final del bucle no se encuentra modelo, retorna config default
                configDefault = config
            }
        }

        return configDefault

    }
}
