package io.github.farerworks.wifibest.about

import android.content.Context

/**
 * Keeps the last crash on the phone so "Report a problem" can include it. Nothing is sent
 * anywhere by itself. Only the exception types and stack frames are kept: messages are dropped,
 * because they could contain network names.
 */
object CrashRecorder {
    private const val PREFS = "crash"
    private const val MAX_FRAMES = 25

    fun install(context: Context) {
        val app = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching {
                app.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putString("trace", summarize(error))
                    .putLong("at", System.currentTimeMillis())
                    .commit()
            }
            previous?.uncaughtException(thread, error)
        }
    }

    /** Exception classes and frames, outermost first, without messages. */
    fun summarize(error: Throwable): String = buildString {
        var e: Throwable? = error
        var depth = 0
        while (e != null && depth < 4) {
            if (depth > 0) append("Caused by: ")
            appendLine(e.javaClass.name)
            e.stackTrace.take(MAX_FRAMES).forEach { appendLine("  at $it") }
            e = e.cause
            depth++
        }
    }.trim()

    /** "last crash: <time>\n<trace>", or null when the app has not crashed. */
    fun last(context: Context): String? {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val trace = p.getString("trace", null) ?: return null
        return "lastCrashAt=${p.getLong("at", 0)}\n$trace"
    }

    fun clear(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
}
