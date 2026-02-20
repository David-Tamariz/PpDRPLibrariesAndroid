package com.globalpayments.ppcommands

import android.util.Log
import com.globalpayments.ppcommands.CMD.FLOW_H
import com.globalpayments.ppcommands.CMD.FLOW_T
import com.globalpayments.ppcommands.entity.Command
import com.globalpayments.ppcommands.enum.PinpadSentinel
import com.globalpayments.ppcommands.utils.toAscii
import com.globalpayments.ppcommands.utils.toHex
import kotlin.experimental.xor

class CommandBuilder {
    private val TAG = "CommandManager"
    private lateinit var cmdName:String
    private var cmd: Command? = null
    private var fieldsMap: MutableMap<String,String> = mutableMapOf("" to "")
    private var fieldsMapHex: MutableMap<String, ByteArray> = mutableMapOf("" to byteArrayOf())

    fun parse(data: ByteArray): Boolean {
        if(data.size < 3){
            Log.e(TAG, "parse command data hex len too short")
            return false
        }

        val cmdNameHex = data.copyOfRange(0,3)
        cmdName = cmdNameHex.toString(Charsets.UTF_8)

        this.cmd = findCommand(cmdName)

        if(cmd == null){
            Log.e(TAG, "parse command not found" )
            return false
        }else{
            Log.d(TAG, "parse command[${cmdName}] found")
        }

        return initHostFieldsValuesHex(data)

    }

    fun parseAltern(data: ByteArray, altCmd: String): Boolean {
        if(data.size < 3){
            Log.e(TAG, "parse alternate command data hex len too short")
            return false
        }

        val cmdNameHex = data.copyOfRange(0,3)
        val origCmdName = cmdNameHex.toString(Charsets.UTF_8)

        cmdName = altCmd
        this.cmd = findCommand(cmdName)

        if(cmd == null){
            Log.e(TAG, "parse alternate command[${cmdName}] for [${origCmdName}] data not found", )
            return false
        } else {
            Log.d(TAG, "parse alternate command[${cmdName}] found")
        }

        return initHostFieldsValuesHex(data)
    }

    fun getCommand(): Command? {
        return this.cmd
    }

    fun setCommandName(commandName: String){
        this.cmdName = commandName
        initCommand(this.cmdName)
    }

    fun getCommandName(): String {
        return this.cmdName
    }

    private fun initCommand(commandName: String){
        this.cmd = findCommand(commandName)
        if(this.cmd == null){
            Log.e(TAG, "initCommand | command not found")
        }
    }

    private fun findCommand(cmdName: String): Command? {
        //Log.d(TAG, "getCommand[${cmdName}]")
        var command: Command? = null

        var commandList = CommandLoader.getCommandList()   //loadCommands()

        for(cmd in commandList){
            if(cmdName.equals(cmd.cmdname)){
                command = cmd
                //Log.d(TAG, "getCommand found[${command.cmdname}]")
                break
            }
        }

        return command
    }

    private fun initHostFieldsValues(cmdData: String):Boolean{

        var offset: Int = 3     //Command Name

        val dataLen = cmdData.length

        for (field in this.cmd?.fields!!){
            if(field.flow == FLOW_H){
                var fieldLen = field.len.toInt()
                if((offset+fieldLen) > dataLen){    //incorrect data len
                    Log.e(TAG, "initHostFieldValues incorrect data len" )
                    return false
                }
                var value = cmdData.substring(offset, offset + fieldLen)
                setFieldValue(field.name, value)

                offset += fieldLen
            }
        }
        Log.d(TAG, "initHostFieldsValues ok")
        return true
    }

    private fun initHostFieldsValuesHex(cmdData: ByteArray): Boolean{
        var offset: Int = 3     //Command name
        val dataLen = cmdData.size
        //Log.d(TAG, "initHostHexFieldsValues cmdData.size[${dataLen}]")

        for (field in this.cmd?.fields!!){
            if(field.flow == FLOW_H){
                offset += field.len.toInt()
            }
        }

        //Log.d(TAG, "initHostFieldsValuesHex cmdData total len[${cmdData.size}]")
        //Log.d(TAG, "initHostFieldsValuesHex cmd[${cmd?.cmdname}] len to receive[${offset}]")
        //Log.d(TAG, "initHostFieldsValuesHex cmd len[${cmd?.cmdlen}]")
        Log.d(TAG, "initHostFieldsValuesHex cmd num fields[${cmd?.cmdfields}]")

        offset = 3

        for (field in this.cmd?.fields!!){
            if(field.flow == FLOW_H){
                var fieldLen = field.len.toInt()
                //Log.d(TAG, "initHostHexFieldsValues fieldLen[${fieldLen}]")
                var value = byteArrayOf()
                if(field.defined == CMD.LEN_FIX){
                    if((offset+fieldLen) > dataLen){    //incorrect data len
                        Log.e(TAG, "initHostHexFieldsValues incorrect data len ")
                        return false
                    }

                    value = cmdData.copyOfRange(offset, offset + fieldLen)

                }else{      //campo de longitud variable, válido para el último campo del comando

                    value = cmdData.copyOfRange(offset, cmdData.size)       //debe leer el resto del buffer

                    Log.d(TAG, "initHostFieldsValuesHex data len var [${value.size}]")

                    if(value.size > fieldLen){      //el resto del buffer es mayor que la longitud máxima permitida para ese campo
                        return false
                    }

                }

                //Log.d(TAG, "initHostHexFieldsValues field value[${value.toString(Charsets.UTF_8)}]")
                setFieldValueHex(field.name, value)

                if(field.type == CMD.FLD_TYPE_ASC || field.type == CMD.FLD_TYPE_NUM){
                    setFieldValue(field.name, value.toString(Charsets.UTF_8))
                }else if (field.type == CMD.FLD_TYPE_HEX){
                    setFieldValue(field.name, value.toAscii())
                }

                offset += fieldLen
            }
        }

        //Log.d(TAG, "initHostFieldsValuesHex cmdData processed len[${offset}]")

        if(offset < cmdData.size){
            Log.e(TAG, "initHostFieldsValuesHex error incorrect len received")
            return false
        }

        //Log.d(TAG, "initHostFieldsValuesHex ok")
        return true
    }

    fun getHostFieldValue(fieldName: String): String {
        if(!findField(fieldName, FLOW_H)){
            //Log.e(TAG, "getFieldValue field[${fieldName}] not found" )
            return ""
        }
        return fieldsMap.get(fieldName) ?: ""

    }

    private fun setFieldValue(fieldName: String, value: String){
        Log.d(TAG, "setFieldValue field[${fieldName}] value[${value}]")
        fieldsMap.put(fieldName, value)
    }

    fun getHostFieldValueHex(fieldName: String): ByteArray {
        if(!findField(fieldName, FLOW_H)){
            return byteArrayOf()
        }
        return fieldsMapHex[fieldName] ?: byteArrayOf()
    }

    private fun setFieldValueHex(fieldName: String, value: ByteArray) {
        //Log.d(TAG, "setFieldHexValue field[${fieldName}] size[${value.size}] value[${value.toString(Charsets.UTF_8)}]")
        fieldsMapHex[fieldName] = value
    }

    private fun findField(fieldName:String, flow: String): Boolean {
        for(field in cmd?.fields!!){
            //Log.d(TAG, "findField[${fieldName.uppercase()}] field.flow[${field.flow}] field.name[${field.name}]")
            if(field.flow.equals(flow)  && field.name.equals(fieldName.uppercase()) ){
                return true
            }
        }
        return false
    }

    fun setTermFieldValue(fieldName: String, fieldValue: String){
        if(!findField(fieldName, FLOW_T)){
            Log.e(TAG, "setTermFieldValue: field[${fieldName}] not found")
            return
        }
        setFieldValue(fieldName, fieldValue)
    }

    fun setTermFieldValueHex(fieldName: String, fieldValue: ByteArray){
        if(!findField(fieldName, FLOW_T)){
            Log.e(TAG, "setTermHexFieldValue: field[${fieldName}] not found" )
            return
        }
        setFieldValueHex(fieldName, fieldValue)
    }

    fun parseCommand(cmd: Command, cmdData: String){
        var offset: Int = 3     //Command Name
        var cmdFields = cmd.fields
        for (field in cmdFields){
            if(field.flow == FLOW_H){
                var fieldLen = field.len.toInt()
                var value = cmdData.substring(offset, offset + fieldLen)
                Log.d(TAG, "parseCommand field[${field.name}][${fieldLen}][${value}]")
                offset += fieldLen
            }
        }
    }

    private fun getCommandHex(): ByteArray {
        if (cmd == null) {
            return byteArrayOf()
        }

        return cmdName.toByteArray(Charsets.UTF_8) + getBodyHex()
    }

    private fun getBodyHex(): ByteArray{
        var bodyHex = byteArrayOf()

        for (field in cmd?.fields!!){
            if(field.flow == FLOW_T) {
                var hexField = fieldsMapHex.get(field.name) ?: byteArrayOf()
                val fieldLen = field.len.toInt()
                if(hexField.size < fieldLen && (field.defined == CMD.LEN_FIX)){
                    do {
                        hexField += byteArrayOf(0x20)
                    }while (hexField.size < fieldLen)
                }
                if(hexField.size > fieldLen){
                    hexField = hexField.copyOfRange(0,fieldLen)
                }

                bodyHex += hexField
            }
        }

        return bodyHex
    }

    fun getCommandToSendHex(): ByteArray {
        val dataToLrc: ByteArray = getCommandHex() + PinpadSentinel.ETX.sentinel

        return byteArrayOf(PinpadSentinel.STX.sentinel) + dataToLrc + byteArrayOf(
            calculateLRC(
                dataToLrc
            )
        )
    }

    private fun getCommandBody(): ByteArray {
        var bodyHex = byteArrayOf()

        for (field in cmd?.fields!!){
            if(field.flow == FLOW_T) {
                var fieldStr = fieldsMap.get(field.name) ?: ""
                var fieldHex = byteArrayOf()

                if(field.type == CMD.FLD_TYPE_ASC || field.type == CMD.FLD_TYPE_NUM){
                    fieldHex = fieldStr.toByteArray(Charsets.UTF_8)
                } else if (field.type == CMD.FLD_TYPE_HEX){
                    fieldHex = fieldStr.toHex()
                }

                val fieldLen = field.len.toInt()

                if(fieldHex.size < fieldLen && (field.defined == CMD.LEN_FIX)){
                    do {
                        fieldHex += byteArrayOf(0x20)
                    }while (fieldHex.size < fieldLen)
                }
                if(fieldHex.size > fieldLen){
                    fieldHex = fieldHex.copyOfRange(0,fieldLen)
                }

                bodyHex += fieldHex
            }
        }

        return bodyHex
    }

    fun getCommandToSend(): ByteArray{
        if (cmd == null) {
            Log.e(TAG, "getCommandToSendTest: command not initialized")
            return byteArrayOf()
        }

        val dataToLrc: ByteArray = cmdName.toByteArray(Charsets.UTF_8) + getCommandBody() + PinpadSentinel.ETX.sentinel

        return byteArrayOf(PinpadSentinel.STX.sentinel) + dataToLrc + byteArrayOf(calculateLRC(dataToLrc))
    }

    fun calculateLRC(data: ByteArray): Byte {
        var lrc:Byte = 0x00

        for ( b in data){
            lrc = lrc xor b
        }


        return lrc
    }
}