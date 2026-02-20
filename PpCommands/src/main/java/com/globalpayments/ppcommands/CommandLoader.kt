package com.globalpayments.ppcommands

import android.content.Context
import android.util.Log
import com.globalpayments.ppcommands.entity.Command
import com.globalpayments.ppcommands.entity.PpCmdData
import com.globalpayments.ppcommands.utils.readJsonFile
import com.google.gson.Gson

object CommandLoader {
    private val TAG = "CommandLoader"
    private var CmdFileName = "PpCommands.json"
    private var commands: ArrayList<Command>? = null
    fun initialize(ctx: Context){
        this.commands = loadCommands(ctx)
    }

    private fun loadCommands(ctx: Context): ArrayList<Command> {
        var strJSONObject = readJsonFile(ctx, CmdFileName)

        val gson = Gson()
        var ppCommands = gson.fromJson(strJSONObject, PpCmdData::class.java)

        return ppCommands.commands
    }

    fun getCommandList(): ArrayList<Command>{
        return this.commands ?: ArrayList<Command>()
    }

    fun getCommand(cmdName: String): Command {
        Log.d(TAG, "getCommand[${cmdName}]")
        var command: Command? = null

        for(cmd in this.commands!!){
            if(cmdName.equals(cmd.cmdname)){
                command = cmd
                //Log.d(TAG, "getCommand found[${cmd.cmdname}]")
            }
        }

        return command ?: Command()
    }
}