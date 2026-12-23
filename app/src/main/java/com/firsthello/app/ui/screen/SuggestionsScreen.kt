package com.firsthello.app.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.firsthello.app.R
import com.firsthello.app.data.SamplePeopleRepository
import com.firsthello.app.model.ChatGoal
import com.firsthello.app.model.Person
import com.firsthello.app.ui.FirstHelloUiState
import com.firsthello.app.ui.component.MessageComposer
import com.firsthello.app.ui.component.PersonCard
import com.firsthello.app.ui.theme.FirstHelloTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuggestionsScreen(
    state: FirstHelloUiState,
    onBack: () -> Unit,
    onPersonSelected: (Person) -> Unit,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
        },
        bottomBar = {
            MessageComposer(
                draft = state.draft,
                suggestions = state.selectedPerson?.openers.orEmpty(),
                canSend = state.canSend,
                onDraftChange = onDraftChange,
                onSend = onSend,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .selectableGroup(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    text = stringResource(R.string.suggestions_title),
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            item {
                Text(
                    text = stringResource(R.string.suggestions_body),
                    modifier = Modifier.padding(bottom = 8.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(items = state.people, key = { it.id }) { person ->
                PersonCard(
                    person = person,
                    isSelected = person.id == state.selectedPerson?.id,
                    onClick = { onPersonSelected(person) },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SuggestionsScreenPreview() {
    val people = SamplePeopleRepository().getSuggestions(ChatGoal.NEW_PEOPLE)
    FirstHelloTheme {
        SuggestionsScreen(
            state = FirstHelloUiState(
                people = people,
                selectedPerson = people.first(),
                draft = people.first().openers.first(),
            ),
            onBack = {},
            onPersonSelected = {},
            onDraftChange = {},
            onSend = {},
        )
    }
}