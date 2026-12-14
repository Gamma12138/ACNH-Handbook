package com.devil.acnhandbook.data

import java.io.Closeable
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

interface AcnhTimeSource {
    /** Emits at most once per hour/day boundary (plus explicit [refresh] calls on resume). */
    val hourTick: StateFlow<LocalDateTime>
    fun now(): LocalDateTime
    fun refresh()
}

/**
 * Process-scoped clock source that updates on foreground resume and rolls automatically shortly
 * after each hour/midnight boundary so seasonal critter windows, birthdays, and events stay fresh.
 */
class SystemAcnhTimeSource(
    private val clockProvider: () -> LocalDateTime = { LocalDateTime.now() },
    scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) : AcnhTimeSource, Closeable {
    private val _hourTick = MutableStateFlow(truncatedToHalfHour(clockProvider()))
    override val hourTick: StateFlow<LocalDateTime> = _hourTick.asStateFlow()
    private val tickJob: Job

    init {
        tickJob = scope.launch {
            while (isActive) {
                val current = clockProvider()
                val nextHalfHour = truncatedToHalfHour(current).plusMinutes(30)
                val waitMs = ChronoUnit.MILLIS.between(current, nextHalfHour).coerceIn(1_000L, 1_800_000L)
                delay(waitMs + 250L)
                refresh()
            }
        }
    }

    override fun now(): LocalDateTime = clockProvider()

    override fun refresh() {
        val currentSlot = truncatedToHalfHour(clockProvider())
        if (_hourTick.value != currentSlot) {
            _hourTick.value = currentSlot
        }
    }

    override fun close() {
        tickJob.cancel()
    }

    private companion object {
        fun truncatedToHalfHour(dt: LocalDateTime): LocalDateTime {
            val halfHourMinute = if (dt.minute < 30) 0 else 30
            return dt.truncatedTo(ChronoUnit.HOURS).withMinute(halfHourMinute)
        }
    }
}
