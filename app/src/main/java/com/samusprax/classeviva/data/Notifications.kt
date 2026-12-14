package com.samusprax.classeviva.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.compose.ui.res.stringResource
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.google.gson.Gson
import com.samusprax.classeviva.MainActivity
import com.samusprax.classeviva.R
import com.samusprax.classeviva.api.Agenda
import com.samusprax.classeviva.api.Grade
import com.samusprax.classeviva.api.Notes
import com.samusprax.classeviva.api.agenda
import com.samusprax.classeviva.api.grades
import com.samusprax.classeviva.api.login
import com.samusprax.classeviva.api.notes
import com.samusprax.classeviva.api.toSortedNotes
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale
import java.util.concurrent.TimeUnit

class UpdateWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val backgroundPrefs = applicationContext.getSharedPreferences(
            "notification_prefs",
            Context.MODE_PRIVATE
        )

        if (!backgroundPrefs.getBoolean("background_updates_enabled", false)) {
            return Result.success()
        }
        return try {
            val userPrefs = applicationContext.getSharedPreferences(
                UpdateSettings.PREFS_NAME,
                Context.MODE_PRIVATE
            )

            val savedUser = userPrefs.getString("saved_username", null)
            val savedPass = userPrefs.getString("saved_password", null)

            if (savedUser.isNullOrEmpty() || savedPass.isNullOrEmpty()) {
                return Result.failure()
            }

            login(savedUser, savedPass)

            val studentId = loaduser() ?: return Result.retry()

            val formatter = DateTimeFormatter.ofPattern("yyyyMMdd")
            val today = LocalDate.now()

            val latestAgenda = agenda(
                studentId = studentId,
                dateFrom = today.format(formatter),
                dateTo = today.plusDays(30).format(formatter)
            )

            val latestGrades = grades(studentId = studentId)
            val latestNotes = notes(studentId = studentId).toSortedNotes()

            val prefs = applicationContext.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )

            val storageKey = "snapshot_$studentId"
            val gson = Gson()
            val previousJson = prefs.getString(storageKey, null)

            val notifyAgenda = userPrefs.getBoolean(
                UpdateSettings.AGENDA_NOTIFICATIONS,
                true
            )
            val notifyGrades = userPrefs.getBoolean(
                UpdateSettings.GRADE_NOTIFICATIONS,
                true
            )
            val notifyNotes = userPrefs.getBoolean(
                UpdateSettings.NOTE_NOTIFICATIONS,
                true
            )

            if (previousJson != null) {
                val previous = runCatching {
                    gson.fromJson(previousJson, Snapshot::class.java)
                }.getOrNull()

                if (previous != null) {
                    val oldAgendaKeys = previous.agenda
                        .orEmpty()
                        .mapTo(mutableSetOf()) { it.key() }

                    val oldGradeKeys = previous.grades
                        .orEmpty()
                        .mapTo(mutableSetOf()) { it.key() }

                    val oldNoteKeys = previous.notes
                        .orEmpty()
                        .mapTo(mutableSetOf()) { it.key() }

                    if (notifyAgenda) {
                        latestAgenda
                            .filter { it.key() !in oldAgendaKeys }
                            .forEach { event ->
                                val subjectOrAuthor = event.subjectDesc
                                    ?.takeIf { it.isNotBlank() }
                                    ?: event.authorName.orEmpty()

                                val title = applicationContext.getString(
                                    R.string.agenda_homework_title,
                                    subjectOrAuthor
                                )

                                val eventDate = parseNotificationDate(event.evtDatetimeBegin)
                                val selectedDate = eventDate ?: LocalDate.now()

                                val text = listOfNotNull(
                                    event.notes?.takeIf { it.isNotBlank() },
                                    eventDate?.let(::formatMonthAndDay)
                                ).joinToString("\n")

                                showNotification(
                                    title = title,
                                    text = text,
                                    notificationId = "agenda:${event.key()}".hashCode(),
                                    clickUri = Uri.parse(
                                        "schoolapp://home?selectedDate=$selectedDate"
                                    )
                                )
                            }
                    }

                    if (notifyGrades) {
                        latestGrades
                            .filter { it.key() !in oldGradeKeys }
                            .forEach { grade ->
                                val value = grade.displayValue
                                    ?: grade.decimalValue?.toString()
                                    ?: "—"

                                val title = applicationContext.getString(
                                    R.string.grade_notification_title,
                                    value
                                )

                                val gradeDate = parseNotificationDate(grade.evtDate)

                                val text = listOfNotNull(
                                    listOfNotNull(
                                        grade.subjectDesc?.takeIf { it.isNotBlank() },
                                        grade.teacherName?.takeIf { it.isNotBlank() }
                                    ).joinToString(" ").takeIf { it.isNotBlank() },
                                    gradeDate?.let(::formatMonthAndDay),
                                    grade.notesForFamily?.takeIf { it.isNotBlank() }
                                ).joinToString("\n")

                                showNotification(
                                    title = title,
                                    text = text,
                                    notificationId = "grade:${grade.key()}".hashCode(),
                                    clickUri = Uri.parse("schoolapp://grades/Grades")
                                )
                            }
                    }

                    if (notifyNotes) {
                        latestNotes
                            .filter { it.key() !in oldNoteKeys }
                            .forEach { note ->
                                showNotification(
                                    title = "${note.category.label} added",
                                    text = listOfNotNull(
                                        note.evtText,
                                        note.evtDate,
                                        note.authorName
                                    )
                                        .filter { it.isNotBlank() }
                                        .joinToString(" — ")
                                        .ifBlank {
                                            "A new note was added."
                                        },
                                    notificationId =
                                        "note:${note.key()}".hashCode(),
                                    clickUri = Uri.parse("schoolapp://grades/Notes")
                                )
                            }
                    }
                }
            }

            // Save the latest data as the baseline for the next check,
            // even when one or more notification types are disabled.
            val newSnapshot = Snapshot(
                agenda = latestAgenda,
                grades = latestGrades,
                notes = latestNotes
            )

            prefs.edit()
                .putString(storageKey, gson.toJson(newSnapshot))
                .apply()

            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    private fun showNotification(
        title: String,
        text: String,
        notificationId: Int,
        clickUri: Uri
    ) {
        NotificationHelper.show(
            context = applicationContext,
            title = title,
            text = text,
            notificationId = notificationId,
            clickUri = clickUri
        )
    }

    private data class Snapshot(
        val agenda: List<Agenda>? = emptyList(),
        val grades: List<Grade>? = emptyList(),
        val notes: List<Notes>? = emptyList()
    )

    companion object {
        private const val PREFS_NAME = "update_check_preferences"

        /**
         * Posts three test notifications with their navigation destinations.
         * Call from a temporary debug button in your Activity.
         */
        fun postTestNotifications(context: Context) {
            NotificationHelper.show(
                context = context,
                title = "Agenda event added",
                text = "Biology — Lab report due tomorrow",
                notificationId = 91001,
                clickUri = Uri.parse(
                    "schoolapp://home?selectedDate=2026-12-20"
                )
            )

            NotificationHelper.show(
                context = context,
                title = "Grade added",
                text = "History — 88 — Quiz",
                notificationId = 91002,
                clickUri = Uri.parse("schoolapp://grades/Grades")
            )

            NotificationHelper.show(
                context = context,
                title = "Note added",
                text = "Reminder — Bring your materials",
                notificationId = 91003,
                clickUri = Uri.parse("schoolapp://grades/Notes")
            )
        }
    }

    private object NotificationHelper {
        private const val CHANNEL_ID = "school_updates"
        private const val CHANNEL_NAME = "School updates"

        fun show(
            context: Context,
            title: String,
            text: String,
            notificationId: Int,
            clickUri: Uri
        ) {
            createNotificationChannel(context)

            val intent = Intent(context, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                data = clickUri
                putExtra("notification_id", notificationId)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
            }


            val pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()

            try {
                NotificationManagerCompat.from(context)
                    .notify(notificationId, notification)
            } catch (_: SecurityException) {
                // Notifications may be disabled or permission may not be granted.
            }
        }

        private fun createNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
                )

                val manager = context.getSystemService(
                    NotificationManager::class.java
                )
                manager.createNotificationChannel(channel)
            }
        }
    }
}
object UpdateSettings {
    const val PREFS_NAME = "user_prefs"

    const val AGENDA_NOTIFICATIONS = "notify_agenda"
    const val GRADE_NOTIFICATIONS = "notify_grades"
    const val NOTE_NOTIFICATIONS = "notify_notes"
    const val REFRESH_MINUTES = "refresh_minutes"

    fun refreshMinutes(context: Context): Long {
        val prefs = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        return prefs.getString(REFRESH_MINUTES, "15")
            ?.toLongOrNull()
            ?.coerceAtLeast(15L)
            ?: 15L
    }
}
/*
 * These keys identify items across checks. The fallback uses the item's
 * contents if the API item doesn't have enough ID fields.
 */
private fun Agenda.key(): String =
    evtId?.let { "agenda:$it" }
        ?: listOf(evtCode, evtDatetimeBegin, subjectId, notes)
            .joinToString("|")

private fun Grade.key(): String =
    listOf(evtId, subjectId, evtDate, displayPos)
        .joinToString("|")

private fun Notes.key(): String =
    listOf(category.name, evtId)
        .joinToString("|")

fun scheduleUpdateChecks(context: Context) {
    val appContext = context.applicationContext
    val workManager = WorkManager.getInstance(appContext)

    val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    val intervalMinutes = UpdateSettings.refreshMinutes(appContext)

    val periodicRequest =
        PeriodicWorkRequestBuilder<UpdateWorker>(
            intervalMinutes,
            TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .build()

    workManager.enqueueUniquePeriodicWork(
        "school_update_check",
        ExistingPeriodicWorkPolicy.REPLACE,
        periodicRequest
    )
}


/**
 * Optional: call this from a separate "Check now" button.
 * It is deliberately separate from scheduleUpdateChecks(), so saving
 * settings doesn't also start an extra immediate check.
 */
fun runUpdateCheckNow(context: Context) {
    val request = OneTimeWorkRequestBuilder<UpdateWorker>()
        .build()

    WorkManager.getInstance(context.applicationContext)
        .enqueue(request)
}
private fun parseNotificationDate(raw: String?): LocalDate? {
    if (raw.isNullOrBlank()) return null

    // Try the date formats commonly used by ISO date and date-time strings.
    val datePart = raw.take(10)
    return try {
        LocalDate.parse(datePart, DateTimeFormatter.ISO_LOCAL_DATE)
    } catch (_: DateTimeParseException) {
        try {
            LocalDate.parse(raw, DateTimeFormatter.BASIC_ISO_DATE)
        } catch (_: DateTimeParseException) {
            null
        }
    }
}

private fun formatMonthAndDay(date: LocalDate): String {
    val locale = Locale.getDefault()
    val pattern = if (locale.language == "it") "d MMM" else "MMM d"
    return date.format(DateTimeFormatter.ofPattern(pattern, locale))
}
