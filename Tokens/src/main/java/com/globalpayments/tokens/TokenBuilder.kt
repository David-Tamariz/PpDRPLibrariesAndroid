package com.globalpayments.tokens

import android.util.Log
import com.globalpayments.tokens.entity.Token

class TokenBuilder{
    private val TAG = "TokenBuilder"
    private var tokenName: String = ""
    private var fieldsMap: MutableMap<String, String>
    private var fieldsMapHex: MutableMap<String, ByteArray> = mutableMapOf("" to byteArrayOf())
    private var token: Token? = null

    init {
        fieldsMap = mutableMapOf("" to "")
    }

    constructor(){
        //fieldsMap = mutableMapOf("" to "")
    }

    constructor(tokenName:String) {
        this.tokenName = tokenName
        initToken(this.tokenName)
        //fieldsMap = mutableMapOf("" to "")
    }

    fun setTokenName(token: String){
        this.tokenName = token
        initToken(this.tokenName)
    }

    fun getTokenName():String{
        return this.tokenName
    }

    fun parse(data: ByteArray): Boolean{
        if(data.isEmpty() || data.size <= 10){
            return false
        }

        // TODO parse token
        return false
    }

    fun parse(data: String): Boolean{
        if(data.length <= 10){
            Log.e(TAG, "parse data len too short" )
            return false
        }

        this.tokenName = data.substring(2, 4)
        //Log.d(TAG, "parse tokenName[${this.tokenName}]")

        token = findToken(tokenName)

        if (token == null){
            Log.e(TAG, "parse | token not found")
            return false
        }

        var tokenDataLen = token?.tokenlen?.toInt() ?: 0
        val tokenBody = data.substring(10)
        //Log.d(TAG, "parse tokenBody[${tokenDataLen}][${tokenBody}]")

        if(tokenDataLen != tokenBody.length){
            Log.e(TAG, "parse Data len incorrect")
            return false
        }

        var offset = 0
        for(field in token?.fields!!){
            var fieldLen = field.len.toInt()
            setField(field.name, tokenBody.substring(offset, offset + fieldLen))
            offset += fieldLen
        }

        return true
    }

    private fun initToken(tokenName: String){
        token = findToken(tokenName)
        if(token == null){
            Log.e(TAG, "initToken | token not found")
        }
    }

    private fun findToken(tokenName: String): Token? {
        //Log.d(TAG, "findToken ${tokenName}")
        var token: Token? = null

        val tokenList = TokenLoader.getTokenList()//loadTokens()

        for(iToken in tokenList){
            if (iToken.tokenname.equals(tokenName)){
                //Log.d(TAG, "Token [${tokenName}] found")
                token = iToken
                break
            }
        }

        return token
    }

    private fun findField(fieldName: String): Boolean{
        if(token == null) return false
        for(field in token?.fields!!){
            if(field.name.equals(fieldName)){
                //Log.d(TAG, "token field[${fieldName}] found")
                return true
            }
        }
        return false
    }

    fun setField(fieldName:String, value: String){
        if(findField(fieldName)){
            //Log.d(TAG, "setField[${fieldName}][${value}]")
            fieldsMap.put(fieldName, value)
        }
    }

    fun getField(fieldName: String) : String {
        return fieldsMap.get(fieldName) ?: ""
    }

    fun getTokenString():String{
        if(token == null){
            return ""
        }

        val tokenData: StringBuilder = StringBuilder()

        tokenData.append(getHeader())
        tokenData.append(getBody())

        return tokenData.toString()
    }

    fun getTokenRPString():String{
        if(token == null){
            return ""
        }
        val tokenData: StringBuilder = StringBuilder()

        tokenData.append(getTokenName())
        tokenData.append(getBodyRP())

        return tokenData.toString()
    }

    fun setFieldHex(fieldName:String, value: ByteArray){
        if(findField(fieldName)){
            fieldsMapHex.put(fieldName, value)
        }
    }

    fun getFieldHex(fieldName:String) : ByteArray {
        return fieldsMapHex.get(fieldName) ?: byteArrayOf()
    }

    fun getTokenHex(): ByteArray {
        if(token == null){
            return byteArrayOf()
        }

        return getHeader().toByteArray(Charsets.UTF_8) + getBodyHex()
    }

    private fun getHeader(): String{
        val header = StringBuilder()
        header.append("!")
        header.append(" ")
        header.append(tokenName)
        header.append(token?.tokenlen)
        header.append(" ")

        return header.toString()
    }

    private fun getBody(): String{
        val body = StringBuilder()

        for(field in token?.fields!!){
            var strField = fieldsMap.get(field.name) ?: ""
            val fieldLen = field.len.toInt()
            if(strField.length < fieldLen){
                strField = strField.padEnd(fieldLen, ' ')
            }
            if(strField.length > fieldLen){
                strField = strField.substring(0, fieldLen)
            }
            body.append(strField)
        }

        return body.toString()

    }

    private fun getBodyRP():String{
        val body = StringBuilder()

        for(field in token?.fields!!){
            val strField = fieldsMap.get(field.name) ?: ""
            body.append("|")
            body.append(strField)
        }
        return body.toString()
    }

    private fun getBodyHex(): ByteArray{
        var bodyHex = byteArrayOf()

        for(field in token?.fields!!){
            var hexField = fieldsMapHex.get(field.name) ?: byteArrayOf()
            val fieldLen = field.len.toInt()

            if(hexField.size < fieldLen){
                do {
                    hexField += byteArrayOf(0x20)
                }while (hexField.size < fieldLen)
            }

            if(hexField.size > fieldLen)
                hexField = hexField.copyOfRange(0,fieldLen)

            bodyHex += hexField

        }

        return bodyHex
    }

    fun logToken(){
        if(token == null) return

        Log.d(TAG, "logToken[${this.tokenName}]")

        for(field in token?.fields!!){
            Log.d(TAG, "field[${field.name}][${fieldsMap.get(field.name) }]")
        }
    }
}