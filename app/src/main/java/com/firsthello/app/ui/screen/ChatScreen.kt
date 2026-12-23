package com.firsthello.app.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.firsthello.app.R
import com.firsthello.app.data.SamplePeopleRepository
import com.firsthello.app.model.ChatGoal
import com.firsthello.app.model.Message
import com.firsthello.app.model.MessageAuthor
import com.firsthello.app.model.Person
import com.firsthello.app.ui.FirstHelloUiState
import com.firsthello.app.ui.ReplyAlert
import com.firsthello.app.ui.Step
import com.firsthello.app.ui.component.Avatar
import com.firsthello.app.ui.component.MessageBubble
import com.firsthello.app.ui.component.MessageComposer
import com.firsthello.app.ui.component.ReplyAlertCard
import com.firsthello.app.ui.theme.FirstHelloTheme

@Composable
fun ChatScreen(
    person: Person,
    state: FirstHelloUiState,
    onEnableReplyAlert: () -> Unit,
    onDeclineReplyAlert: () -> Unit,
    onSkipToTomorrow: () -> Unit,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { ChatTopBar(person = person, onRestart = onRestart) },
        bottomBar = {
            if (state.hasReply) {
                val canSuggest = state.messages.lastOrNull()?.author == MessageAuthor.THEM
                MessageComposer(
                    draft = state.draft,
                    suggestions = if (canSuggest) person.quickReplies else emptyList(),
                    canSend = state.canSend,
                    onDraftChange = onDraftChange,
                    onSend = onSend,
                )
            } else {
                SkipToTomorrowBar(onClick = onSkipToTomorrow)
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(items = state.messages, key = { _, message -> message.id }) { index, message ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (index == 0 || state.messages[index - 1].day != message.day) {
                        DayLabel(day = message.day)
                    }
                    MessageBubble(
                        text = message.text,
                        isMine = message.author == MessageAuthor.ME,
                    )
                }
            }
            if (!state.hasReply) {
                item {
                    WaitingForReply(
                        person = person,
                        replyAlert = state.replyAlert,
                        onEnable = onEnableReplyAlert,
                        onDecline = onDeclineReplyAlert,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatTopBar(
    person: Person,
    onRestart: () -> Unit,
) {
    TopAppBar(
        title = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Avatar(name = person.name, isActiveNow = person.isActiveNow, size = 40.dp)
                Column {
                    Text(
                        text = person.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = person.reason,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        actions = {
            IconButton(onClick = onRestart) {
                Icon(
                    painter = painterResource(R.drawable.ic_refresh),
                    contentDescription = stringResource(R.string.action_restart),
                )
            }
        },
    )
}

@Composable
private fun DayLabel(day: Int) {
    Text(
        text = stringResource(if (day == 0) R.string.day_first else R.string.day_next),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun WaitingForReply(
    person: Person,
    replyAlert: ReplyAlert,
    onEnable: () -> Unit,
    onDecline: () -> Unit,
) {
    val firstName = person.name.substringBefore(" ")
    when (replyAlert) {
        ReplyAlert.NOT_ASKED -> ReplyAlertCard(
            personName = firstName,
            onEnable = onEnable,
            onDecline = onDecline,
            modifier = Modifier.padding(top = 12.dp),
        )
        ReplyAlert.ENABLED -> StatusText(
            text = stringResource(R.string.reply_alert_enabled, firstName),
        )
        ReplyAlert.DECLINED -> StatusText(
            text = stringResource(R.string.reply_alert_declined, firstName),
        )
    }
}

@Composable
private fun StatusText(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun SkipToTomorrowBar(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.demo_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.demo_skip_to_tomorrow))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatScreenPreview() {
    val person = SamplePeopleRepository().getSuggestions(ChatGoal.NEW_PEOPLE).first()
    FirstHelloTheme {
        ChatScreen(
            person = person,
            state = FirstHelloUiState(
                step = Step.CHAT,
                selectedPerson = person,
                messages = listOf(
                    Message(id = 0, author = MessageAuthor.ME, text = person.openers.first(), day = 0),
                ),
            ),
            onEnableReplyAlert = {},
            onDeclineReplyAlert = {},
            onSkipToTomorrow = {},
            onDraftChange = {},
            onSend = {},
            onRestart = {},
        )
    }
}