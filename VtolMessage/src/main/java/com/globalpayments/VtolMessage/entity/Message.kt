package com.globalpayments.VtolMessage.entity

data class Message (
    val length: Int,
    val answer: Int,
    val values: Map<Int, String>
)