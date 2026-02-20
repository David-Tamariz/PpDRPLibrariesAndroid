package com.globalpayments.VtolMessage

import android.util.Log
import com.globalpayments.VtolMessage.entity.Message
import com.globalpayments.VtolMessage.util.logHexDump
import com.globalpayments.VtolMessage.util.removeLastSemicolon
import java.nio.ByteBuffer
import java.nio.ByteOrder

class VtolMessage {
    private val TAG = VtolMessage::class.java.name

    private var fieldsMessage: MutableMap<Field, String> = mutableMapOf()
    private var fieldsHeader: FieldsHeader = FieldsHeader()

    init {
        fieldsHeader.reqAnswer = FieldsHeader.REQUEST_RESPONSE
    }

    fun pack() : ByteArray {
        return  buildMessage()
    }

    fun unpack(packet: ByteArray) {
        fieldsMessage.clear()
        val rcvMsg = parseMessage(packet)

        rcvMsg?.let {
            Log.d(TAG, "unpack rcvMsg[${rcvMsg}]")

            rcvMsg.values.forEach{ (key,value) ->
                Field.values().getOrNull(key)?.let { field ->
                    fieldsMessage[field] = value
                }
            }
        }
    }

    fun resetFields(){
        fieldsMessage = mutableMapOf()
    }

    fun resetField(field: Field){
        fieldsMessage.remove(field)
    }

    fun setField(field: Field, value: String){
        fieldsMessage[field] = value
    }

    fun getField(field: Field): String {
        return fieldsMessage.get(field) ?: ""
    }

    fun enableRequireAnswer(request: Boolean){
        fieldsHeader.reqAnswer = if(request){
            FieldsHeader.REQUEST_RESPONSE
        } else {
            FieldsHeader.NO_REQUEST_RESPONSE
        }
    }

    private fun buildHeaderMessage(msgLen:Int):String {

        val bufferLen = ByteBuffer.allocate(6)
        bufferLen.order(ByteOrder.LITTLE_ENDIAN)
        bufferLen.putInt(fieldsHeader.length)

        bufferLen.order(ByteOrder.BIG_ENDIAN)
        bufferLen.putInt(fieldsHeader.reqAnswer)

        return bufferLen.array().joinToString (""){ "%02X".format(it) }

        /*
        var header = StringBuilder()

        val totalMsgLen = 2 + 4 + 2 + 1 + msgLen    // llaves + msgLen + reqAnswer + ;
        val lenHex = totalMsgLen.toString(16).uppercase().padStart(4, '0')

        header.append(rotateLenToStart(lenHex))
        header.append(fieldsHeader[Header.REQ_RESPONSE])
        header.append(";")

        return header.toString()*/
    }

    private fun buildBodyMessage():String {
        val body = StringBuilder()

        val valuesToAdd = fieldsMessage.size
        var counter = 1

        body.append("{")

        for (field in Field.values()){
            if(fieldsMessage[field] != null) {
                body.append("${field.ordinal}:${fieldsMessage[field]}")
                if(counter < valuesToAdd)
                    body.append(";")

                counter++
            }
        }

        body.append("}")

        Log.d(TAG, "buildBodyMessage[${body}]")

        return body.toString()  //.removeLastSemicolon()
    }

    private fun buildMessage():ByteArray{
        //val message = StringBuilder()

        val data = buildBodyMessage()

        fieldsHeader.length = data.length

        //message.append(buildHeaderMessage(data.length))
       //message.append(data)

        //TODO la longitud debería de ser en HEX, pero actualmente se envía en dec
        //message.insert(0, (message.length).toString().padStart(4,'0'))

        //Log.d(TAG, "buildMessage[$message]")


        return fieldsHeader.getHeader() + data.toByteArray()
    }

    private fun rotateLenToStart(msgLen: String): String {
        require(msgLen.isNotEmpty())
        return msgLen.last() + msgLen.dropLast(1)
    }



    private fun parseMessage(packet: ByteArray):Message? {
        if(packet.size>=6){

            val buffer = ByteBuffer.wrap(packet, 0, 6)

            buffer.order(ByteOrder.LITTLE_ENDIAN)
            val lenMsg = buffer.int

            buffer.order(ByteOrder.BIG_ENDIAN)
            val reqAns = buffer.short.toInt() and 0xFFFF

            Log.d(TAG, "parseMessage lenMsg[$lenMsg] reqAns[$reqAns]")

            if(packet.size > 6 ){
                val data = packet.copyOfRange(6, packet.size).toString(Charsets.UTF_8)

                val regex = Regex("""^\{\s*\d+:[^;{}]+(\s*;\s*\d+:[^;{}]+)*\s*\}$""")

                if(!regex.matches(data)){
                    Log.e(TAG, "parseMessage msg don't matches...", )
                    return null
                }

                val parts = data.split(";").filter { it.isNotEmpty()}

                val values = mutableMapOf<Int,String>()
                for (i in 1 until parts.size) {
                    val (key, value) = parts[i].split(":")
                    values[key.toInt()] = value
                }

                return Message(
                    length = lenMsg,
                    answer = reqAns,
                    values = values
                )

            } else {
                Log.e(TAG, "parseMessage packet without data" )
                return null
            }


            /*
            val rcvMsg = packet.toString(Charsets.UTF_8)

            val regex = Regex("^\\d{4}\\{[A-Z0-9]{4}\\d{2};([A-Z0-9]+:[a-zA-Z0-9]+;)+\\}$")

            if(!regex.matches(rcvMsg)) {
                Log.e(TAG, "parseMessage msg dont matches...", )

                return null
            }

            //val len = rcvMsg.substring(0,4).toInt()
            val len = rcvMsg.substring(0,4)

            val body = rcvMsg.substring(5, rcvMsg.length -1)    //sin 0000 y { }
            val parts = body.split(";").filter { it.isNotEmpty()}

            val header = parts.first()  //AAAAXX
            val lenHex = header.substring(0, 4)
            val answ = header.substring(4,6)

            val values = mutableMapOf<Int,String>()
            for (i in 1 until parts.size) {
                val (key, value) = parts[i].split(":")
                values[key.toInt()] = value
            }

            return Message(
                length = len,
                lenFmt = lenHex,
                answer = answ,
                values = values
            )*/
        }else {
            Log.e(TAG, "parseMessage packet size too short", )
            return null
        }
    }

}