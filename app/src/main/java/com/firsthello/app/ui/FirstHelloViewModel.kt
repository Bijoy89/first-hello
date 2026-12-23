package com.firsthello.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.firsthello.app.analytics.AnalyticsEvent
import com.firsthello.app.analytics.AnalyticsTracker
import com.firsthello.app.analytics.LogcatAnalyticsTracker
import com.firsthello.app.analytics.ReplyOpenSource
import com.firsthello.app.data.PeopleRepository
import com.firsthello.app.data.SamplePeopleRepository
import com.firsthello.app.model.ChatGoal
import com.firsthello.app.model.Message
import com.firsthello.app.model.MessageAuthor
import com.firsthello.app.model.Person
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FirstHelloViewModel(
    private val peopleRepository: PeopleRepository,
    private val analyticsTracker: AnalyticsTracker,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FirstHelloUiState())
    val uiState: StateFlow<FirstHelloUiState> = _uiState.asStateFlow()

    fun selectGoal(goal: ChatGoal) {
        val people = peopleRepository.getSuggestions(goal)
        val firstPerson = people.firstOrNull()
        _uiState.update {
            it.copy(
                step = Step.SUGGESTIONS,
                goal = goal,
                people = people,
                selectedPerson = firstPerson,
                draft = firstPerson?.openers?.firstOrNull().orEmpty(),
            )
        }
        analyticsTracker.track(AnalyticsEvent.GoalSelected(goal))
    }

    fun selectPerson(person: Person) {
        _uiState.update {
            it.copy(
                selectedPerson = person,
                draft = person.openers.firstOrNull().orEmpty(),
            )
        }
    }

    fun updateDraft(text: String) {
        _uiState.update { it.copy(draft = text) }
    }

    fun sendMessage() {
        val state = _uiState.value
        if (!state.canSend) return
        when (state.step) {
            Step.GOAL -> Unit
            Step.SUGGESTIONS -> sendFirstMessage(state)
            Step.CHAT -> if (state.hasReply) sendFollowUp(state)
        }
    }

    fun answerReplyAlert(enabled: Boolean) {
        _uiState.update {
            it.copy(replyAlert = if (enabled) ReplyAlert.ENABLED else ReplyAlert.DECLINED)
        }
        analyticsTracker.track(AnalyticsEvent.ReplyAlertAnswered(enabled))
    }

    fun receiveReply() {
        val state = _uiState.value
        val person = state.selectedPerson ?: return
        if (state.step != Step.CHAT || state.hasReply) return
        _uiState.update {
            it.copy(
                hasReply = true,
                messages = it.messages.append(MessageAuthor.THEM, person.reply, REPLY_DAY),
            )
        }
    }

    fun onReplyOpened(source: ReplyOpenSource) {
        if (_uiState.value.hasReply) {
            analyticsTracker.track(AnalyticsEvent.ReplyOpened(source))
        }
    }

    fun returnToGoal() {
        _uiState.update { it.copy(step = Step.GOAL) }
    }

    fun restart() {
        _uiState.value = FirstHelloUiState()
    }

    private fun sendFirstMessage(state: FirstHelloUiState) {
        val person = state.selectedPerson ?: return
        val goal = state.goal ?: return
        val text = state.draft.trim()
        _uiState.update {
            it.copy(
                step = Step.CHAT,
                draft = "",
                messages = it.messages.append(MessageAuthor.ME, text, FIRST_DAY),
            )
        }
        analyticsTracker.track(
            AnalyticsEvent.FirstMessageSent(
                goal = goal,
                usedSuggestion = text in person.openers,
            ),
        )
    }

    private fun sendFollowUp(state: FirstHelloUiState) {
        val isFirstFollowUp = state.messages.lastOrNull()?.author == MessageAuthor.THEM
        _uiState.update {
            it.copy(
                draft = "",
                messages = it.messages.append(MessageAuthor.ME, state.draft.trim(), REPLY_DAY),
            )
        }
        if (isFirstFollowUp) {
            analyticsTracker.track(AnalyticsEvent.TwoWayChatStarted)
        }
    }

    private fun List<Message>.append(author: MessageAuthor, text: String, day: Int): List<Message> =
        this + Message(id = size, author = author, text = text, day = day)

    companion object {
        const val FIRST_DAY = 0
        const val REPLY_DAY = 1

        val Factory = viewModelFactory {
            initializer {
                FirstHelloViewModel(
                    peopleRepository = SamplePeopleRepository(),
                    analyticsTracker = LogcatAnalyticsTracker(),
                )
            }
        }
    }
}