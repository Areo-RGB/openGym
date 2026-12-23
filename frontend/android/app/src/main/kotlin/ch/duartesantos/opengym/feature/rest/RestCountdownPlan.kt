package ch.duartesantos.opengym.feature.rest

import kotlin.math.abs

/** Platform-independent countdown rules, exposed as static methods for the Java alarm services. */
object RestCountdownPlan {
    const val END_GRACE_MS = 10_000L
    const val IN_FRONT_TICK_MS = 5_000L
    const val EARLY_SLACK_MS = 1_500L
    const val WAIT_MAX_MS = 5_000L
    const val SAME_END_MS = 2_000L

    const val FIRE = 0
    const val WAIT = 1
    const val REBOOK = 2
    const val STALE = 3

    @JvmStatic
    fun cpuHoldMs(exactAlarm: Boolean, leftMs: Long): Long =
        if (exactAlarm) 0 else maxOf(0L, leftMs) + END_GRACE_MS

    @JvmStatic
    fun nextTickMs(leftMs: Long, interactive: Boolean, inFront: Boolean): Long = when {
        leftMs <= 0 -> 0
        !interactive -> leftMs
        inFront -> minOf(leftMs, IN_FRONT_TICK_MS)
        else -> ((leftMs - 1) % 1000) + 1
    }

    @JvmStatic
    fun chronometerBase(elapsedNow: Long, leftMs: Long): Long = elapsedNow + maxOf(0L, leftMs) + 999

    @JvmStatic
    fun chronometerShows(base: Long, elapsedNow: Long): Long = (base - elapsedNow) / 1000

    @JvmStatic
    fun alreadyRang(at: Long, rang: Long, nearEnough: Boolean): Boolean {
        if (at <= 0 || rang <= 0) return false
        return if (nearEnough) abs(at - rang) <= SAME_END_MS else at == rang
    }

    /** The caller holds its lock while using the ledger. */
    class EndLedger {
        private var firedFor = 0L
        private var byPage = false

        fun claimNative(at: Long, appInFront: Boolean): Boolean {
            if (appInFront || alreadyRang(at, firedFor, byPage)) return false
            firedFor = at
            byPage = false
            return true
        }

        fun claimPage(at: Long): Boolean {
            if (alreadyRang(at, firedFor, true)) return false
            if (at > 0) {
                firedFor = at
                byPage = true
            }
            return true
        }

        fun pageRang(at: Long): Boolean = byPage && alreadyRang(at, firedFor, true)
    }

    @JvmStatic
    fun alarmVerdict(at: Long, now: Long, bookedAt: Long, fromCountdown: Boolean): Int {
        if (!fromCountdown && bookedAt > 0 && at > 0 && at != bookedAt) return STALE
        val early = at - now
        return when {
            at <= 0 || early <= EARLY_SLACK_MS -> FIRE
            early <= WAIT_MAX_MS -> WAIT
            else -> REBOOK
        }
    }

    @JvmStatic
    fun clockSeconds(leftMs: Long): Long = (maxOf(0L, leftMs) + 999) / 1000
}
