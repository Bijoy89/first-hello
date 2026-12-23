package com.firsthello.app

import com.firsthello.app.analytics.AnalyticsEvent
import com.firsthello.app.analytics.ReplyOpenSource
import com.firsthello.app.data.SamplePeopleRepository
import com.firsthello.app.model.ChatGoal
import com.firsthello.app.model.MessageAuthor
import com.firsthello.app.ui.FirstHelloUiState
import com.firsthello.app.ui.FirstHelloViewModel
import com.firsthello.app.ui.ReplyAlert
import com.firsthello.app.ui.Step
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FirstHelloViewModelTest {

    private val events = mutableListOf<AnalyticsEvent>()
    private val viewModel = FirstHelloViewModel(
        peopleRepository = SamplePeopleRepository(),
        analyticsTracker = events::add,
    )
    private val state: FirstHelloUiState
        get() = viewModel.uiState.value

    @Test
    fun selectingGoalShowsMatchingPeopleWithReadyDraft() {
        viewModel.selectGoal(ChatGoal.NEW_PEOPLE)

        assertEquals(Step.SUGGESTIONS, state.step)
        assertEquals(3, state.people.size)
        assertTrue(state.people.all { it.goal == ChatGoal.NEW_PEOPLE })
        assertEquals(state.people.first().openers.first(), state.draft)
    }

    @Test
    fun selectingPersonReplacesDraft() {
        viewModel.selectGoal(ChatGoal.KNOWN_PEOPLE)
        val person = state.people.last()

        viewModel.selectPerson(person)

        assertEquals(person, state.selectedPerson)
        assertEquals(person.openers.first(), state.draft)
    }

    @Test
    fun blankDraftIsNotSent() {
        viewModel.selectGoal(ChatGoal.NEW_PEOPLE)
        viewModel.updateDraft("   ")

        viewModel.sendMessage()

        assertFalse(state.canSend)
        assertEquals(Step.SUGGESTIONS, state.step)
        assertTrue(state.messages.isEmpty())
    }

    @Test
    fun sendingFirstMessageOpensChatAndTracksActivation() {
        viewModel.selectGoal(ChatGoal.NEW_PEOPLE)

        viewModel.sendMessage()

        assertEquals(Step.CHAT, state.step)
        assertEquals(MessageAuthor.ME, state.messages.single().author)
        assertEquals("", state.draft)
        assertEquals(
            AnalyticsEvent.FirstMessageSent(ChatGoal.NEW_PEOPLE, usedSuggestion = true),
            events.last(),
        )
    }

    @Test
    fun replyIsAddedOnlyOnce() {
        startChat()

        viewModel.receiveReply()
        viewModel.receiveReply()

        assertTrue(state.hasReply)
        assertEquals(2, state.messages.size)
        assertEquals(MessageAuthor.THEM, state.messages.last().author)
    }

    @Test
    fun answeringReplyAlertUpdatesStateAndTracksChoice() {
        startChat()

        viewModel.answerReplyAlert(enabled = true)

        assertEquals(ReplyAlert.ENABLED, state.replyAlert)
        assertEquals(AnalyticsEvent.ReplyAlertAnswered(enabled = true), events.last())
    }

    @Test
    fun followUpTracksTwoWayChatOnce() {
        startChat()
        viewModel.receiveReply()
        viewModel.onReplyOpened(ReplyOpenSource.NOTIFICATION)

        viewModel.updateDraft("Same here!")
        viewModel.sendMessage()
        viewModel.updateDraft("Where do you go?")
        viewModel.sendMessage()

        assertEquals(4, state.messages.size)
        assertEquals(1, events.count { it == AnalyticsEvent.TwoWayChatStarted })
    }

    @Test
    fun restartResetsState() {
        startChat()

        viewModel.restart()

        assertEquals(FirstHelloUiState(), state)
    }

    private fun startChat() {
        viewModel.selectGoal(ChatGoal.NEW_PEOPLE)
        viewModel.sendMessage()
    }
}