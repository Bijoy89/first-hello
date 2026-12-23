package com.firsthello.app.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.firsthello.app.ui.theme.Blue40
import com.firsthello.app.ui.theme.Coral
import com.firsthello.app.ui.theme.OnlineGreen
import com.firsthello.app.ui.theme.Teal
import com.firsthello.app.ui.theme.Violet

private val AvatarColors = listOf(Coral, Teal, Violet, Blue40)

@Composable
fun Avatar(
    name: String,
    isActiveNow: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
) {
    Box(modifier = modifier.size(size).clearAndSetSemantics { }) {
        Box(
            modifier = Modifier
                .size(size)
                .background(color = name.toAvatarColor(), shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = name.toInitials(),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        if (isActiveNow) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(size / 3.5f)
                    .background(color = OnlineGreen, shape = CircleShape)
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.surface,
                        shape = CircleShape,
                    ),
            )
        }
    }
}

private fun String.toInitials(): String =
    split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }

private fun String.toAvatarColor(): Color = AvatarColors[sumOf { it.code } % AvatarColors.size]