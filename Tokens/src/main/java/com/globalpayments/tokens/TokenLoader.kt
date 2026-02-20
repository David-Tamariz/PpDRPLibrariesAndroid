package com.globalpayments.tokens

import android.content.Context
import android.util.Log
import com.globalpayments.tokens.entity.Token
import com.globalpayments.tokens.entity.TokenData
import com.globalpayments.tokens.utils.readJsonFile
import com.google.gson.Gson

object TokenLoader {
    private val TAG = "TokenLoader"
    private var TokenFileName = "Tokens.json"
    private var tokens : ArrayList<Token>? = null

    fun initialize(ctx: Context){
        this.tokens = loadTokens(ctx)
    }

    private fun loadTokens(ctx: Context): ArrayList<Token> {
        //Log.d(TAG, "loadTokens")
        val strJSONObject = readJsonFile(ctx, "Tokens.json")
        val gson = Gson()
        val tokens = gson.fromJson(strJSONObject, TokenData::class.java)

        return tokens.tokens
    }

    fun getTokenList(): ArrayList<Token> {
        return this.tokens ?: ArrayList<Token>()
    }

    fun getToken(tokenName: String): Token {
        Log.d(TAG, "getToken[${tokenName}]")
        var token: Token? = null

        for(tkn in this.tokens!!){
            if(tokenName.equals(tkn.tokenname)){
                token = tkn
                Log.d(TAG, "getToken found[${tkn.tokenname}]")
            }
        }

        return token ?: Token()
    }
}