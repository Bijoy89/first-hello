package com.firsthello.app.analytics

fun interface AnalyticsTracker {
    fun track(event: AnalyticsEvent)
}