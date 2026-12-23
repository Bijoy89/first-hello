package com.firsthello.app.notification

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.Person as NotificationPerson
import com.firsthello.app.MainActivity
import com.firsthello.app.R
import com.firsthello.app.model.Person

class ReplyNotifier(private val context: Context) {

    private val notificationManager = NotificationManagerCompat.from(context)

    fun createChannel() {
        val channel = NotificationChannelCompat
            .Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_HIGH)
            .setName(context.getString(R.string.notification_channel_name))
            .setDescription(context.getString(R.string.notification_channel_description))
            .build()
        notificationManager.createNotificationChannel(channel)
    }

    fun canNotify(): Boolean = notificationManager.areNotificationsEnabled()

    @SuppressLint("MissingPermission")
    fun showReply(person: Person) {
        if (!canNotify()) return

        val me = NotificationPerson.Builder()
            .setName(context.getString(R.string.notification_me))
            .build()
        val sender = NotificationPerson.Builder()
            .setName(person.name)
            .build()
        val style = NotificationCompat.MessagingStyle(me)
            .addMessage(person.reply, System.currentTimeMillis(), sender)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notifications)
            .setStyle(style)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(createContentIntent())
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    fun clear() {
        notificationManager.cancel(NOTIFICATION_ID)
    }

    private fun createContentIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(EXTRA_OPENED_FROM_REPLY, true)
        return PendingIntent.getActivity(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    companion object {
        const val EXTRA_OPENED_FROM_REPLY = "opened_from_reply"
        private const val CHANNEL_ID = "replies"
        private const val NOTIFICATION_ID = 1
        private const val REQUEST_CODE = 0
    }
}