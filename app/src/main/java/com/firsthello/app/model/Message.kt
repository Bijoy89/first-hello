package com.firsthello.app.model

enum class MessageAuthor {
    ME,
    THEM,
}

data class Message(
    val id: Int,
    val author: MessageAuthor,
    val text: String,
    val day: Int,
)