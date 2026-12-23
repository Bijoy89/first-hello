package com.firsthello.app.model

data class Person(
    val id: String,
    val name: String,
    val reason: String,
    val isActiveNow: Boolean,
    val goal: ChatGoal,
    val openers: List<String>,
    val reply: String,
    val quickReplies: List<String>,
)