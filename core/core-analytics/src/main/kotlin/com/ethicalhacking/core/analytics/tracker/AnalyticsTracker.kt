package com.ethicalhacking.core.analytics.tracker

import com.ethicalhacking.core.analytics.events.AnalyticsEvent
import javax.inject.Inject
import javax.inject.Singleton

interface AnalyticsTracker {
    fun track(event: AnalyticsEvent)
}

@Singleton
class CompositeAnalyticsTracker @Inject constructor(
    private val trackers: Set<@JvmSuppressWildcards AnalyticsTracker>,
) : AnalyticsTracker {
    override fun track(event: AnalyticsEvent) = trackers.forEach { it.track(event) }
}

@Singleton
class LocalAnalyticsTracker @Inject constructor(
    private val repository: com.ethicalhacking.core.analytics.repository.AnalyticsRepository,
) : AnalyticsTracker {
    override fun track(event: AnalyticsEvent) {
        repository.logEvent(event.name, event.params)
    }
}

class NoOpAnalyticsTracker : AnalyticsTracker {
    override fun track(event: AnalyticsEvent) = Unit
}
