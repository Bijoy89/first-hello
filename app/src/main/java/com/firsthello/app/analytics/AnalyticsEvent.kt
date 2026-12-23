package com.firsthello.app.analytics

import com.firsthello.app.model.ChatGoal

enum class ReplyOpenSource {
    NOTIFICATION,
    IN_APP,
}

sealed interface AnalyticsEvent {
    val name: String
    val params: Map<String, String>

    data class GoalSelected(val goal: ChatGoal) : AnalyticsEvent {
        override val name = "goal_selected"
        override val params = mapOf("goal" to goal.name.lowercase())
    }

    data class FirstMessageSent(
        val goal: ChatGoal,
        val usedSuggestion: Boolean,
    ) : AnalyticsEvent {
        override val name = "first_message_sent"
        override val params = mapOf(
            "goal" to goal.name.lowercase(),
            "used_suggestion" to usedSuggestion.toString(),
        )
    }

    data class ReplyAlertAnswered(val enabled: Boolean) : AnalyticsEvent {
        override val name = "reply_alert_answered"
        override val params = mapOf("enabled" to enabled.toString())
    }

    data class ReplyOpened(val source: ReplyOpenSource) : AnalyticsEvent {
        override val name = "reply_opened"
        override val params = mapOf("source" to source.name.lowercase())
    }

    data object TwoWayChatStarted : AnalyticsEvent {
        override val name = "two_way_chat_started"
        override val params = emptyMap<String, String>()
    }
}