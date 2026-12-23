package com.firsthello.app.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.firsthello.app.model.Person
import com.firsthello.app.ui.screen.ChatScreen
import com.firsthello.app.ui.screen.GoalScreen
import com.firsthello.app.ui.screen.SuggestionsScreen

@Composable
fun FirstHelloApp(
    viewModel: FirstHelloViewModel,
    areNotificationsEnabled: () -> Boolean,
    onSkipToTomorrow: (Person, ReplyAlert) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = viewModel::answerReplyAlert,
    )

    BackHandler(enabled = state.step == Step.SUGGESTIONS, onBack = viewModel::returnToGoal)

    AnimatedContent(targetState = state.step, label = "step") { step ->
        when (step) {
            Step.GOAL -> GoalScreen(onGoalSelected = viewModel::selectGoal)
            Step.SUGGESTIONS -> SuggestionsScreen(
                state = state,
                onBack = viewModel::returnToGoal,
                onPersonSelected = viewModel::selectPerson,
                onDraftChange = viewModel::updateDraft,
                onSend = viewModel::sendMessage,
            )
            Step.CHAT -> state.selectedPerson?.let { person ->
                ChatScreen(
                    person = person,
                    state = state,
                    onEnableReplyAlert = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            viewModel.answerReplyAlert(areNotificationsEnabled())
                        }
                    },
                    onDeclineReplyAlert = { viewModel.answerReplyAlert(false) },
                    onSkipToTomorrow = { onSkipToTomorrow(person, state.replyAlert) },
                    onDraftChange = viewModel::updateDraft,
                    onSend = viewModel::sendMessage,
                    onRestart = viewModel::restart,
                )
            }
        }
    }
}