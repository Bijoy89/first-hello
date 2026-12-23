package com.firsthello.app.analytics

import android.util.Log

class LogcatAnalyticsTracker : AnalyticsTracker {

    override fun track(event: AnalyticsEvent) {
        Log.i(TAG, "${event.name} ${event.params}")
    }

    private companion object {
        const val TAG = "FirstHelloAnalytics"
    }
}