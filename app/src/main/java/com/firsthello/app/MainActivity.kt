package com.firsthello.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.firsthello.app.analytics.ReplyOpenSource
import com.firsthello.app.model.Person
import com.firsthello.app.notification.ReplyNotifier
import com.firsthello.app.ui.FirstHelloApp
import com.firsthello.app.ui.FirstHelloViewModel
import com.firsthello.app.ui.ReplyAlert
import com.firsthello.app.ui.theme.FirstHelloTheme

class MainActivity : ComponentActivity() {

    private val viewModel: FirstHelloViewModel by viewModels { FirstHelloViewModel.Factory }
    private val replyNotifier by lazy { ReplyNotifier(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        replyNotifier.createChannel()
        setContent {
            FirstHelloTheme {
                FirstHelloApp(
                    viewModel = viewModel,
                    areNotificationsEnabled = replyNotifier::canNotify,
                    onSkipToTomorrow = ::skipToTomorrow,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        replyNotifier.clear()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra(ReplyNotifier.EXTRA_OPENED_FROM_REPLY, false)) {
            viewModel.onReplyOpened(ReplyOpenSource.NOTIFICATION)
        }
    }

    private fun skipToTomorrow(person: Person, replyAlert: ReplyAlert) {
        viewModel.receiveReply()
        if (replyAlert == ReplyAlert.ENABLED && replyNotifier.canNotify()) {
            moveTaskToBack(true)
            replyNotifier.showReply(person)
        } else {
            viewModel.onReplyOpened(ReplyOpenSource.IN_APP)
        }
    }
}