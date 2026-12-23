package com.firsthello.app.ui

import com.firsthello.app.model.ChatGoal
import com.firsthello.app.model.Message
import com.firsthello.app.model.Person

enum class Step {
    GOAL,
    SUGGESTIONS,
    CHAT,
}

enum class ReplyAlert {
    NOT_ASKED,
    ENABLED,
    DECLINED,
}

data class FirstHelloUiState(
    val step: Step = Step.GOAL,
    val goal: ChatGoal? = null,
    val people: List<Person> = emptyList(),
    val selectedPerson: Person? = null,
    val draft: String = "",
    val messages: List<Message> = emptyList(),
    val replyAlert: ReplyAlert = ReplyAlert.NOT_ASKED,
    val hasReply: Boolean = false,
) {
    val canSend: Boolean
        get() = selectedPerson != null && draft.isNotBlank()
}