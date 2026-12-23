package com.firsthello.app.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.firsthello.app.R
import com.firsthello.app.model.ChatGoal
import com.firsthello.app.ui.component.GoalCard
import com.firsthello.app.ui.component.MessageBubble
import com.firsthello.app.ui.theme.FirstHelloTheme

@Composable
fun GoalScreen(
    onGoalSelected: (ChatGoal) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                modifier = Modifier
                    .padding(vertical = 24.dp)
                    .clearAndSetSemantics { },
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MessageBubble(text = stringResource(R.string.goal_bubble_mine), isMine = true)
                MessageBubble(text = stringResource(R.string.goal_bubble_theirs), isMine = false)
            }
            Text(
                text = stringResource(R.string.goal_title),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.goal_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            GoalCard(
                title = stringResource(R.string.goal_known_title),
                description = stringResource(R.string.goal_known_description),
                icon = R.drawable.ic_group,
                onClick = { onGoalSelected(ChatGoal.KNOWN_PEOPLE) },
            )
            GoalCard(
                title = stringResource(R.string.goal_new_title),
                description = stringResource(R.string.goal_new_description),
                icon = R.drawable.ic_person_add,
                onClick = { onGoalSelected(ChatGoal.NEW_PEOPLE) },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GoalScreenPreview() {
    FirstHelloTheme {
        GoalScreen(onGoalSelected = {})
    }
}