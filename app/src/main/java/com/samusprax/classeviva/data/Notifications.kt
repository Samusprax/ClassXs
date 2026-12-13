package com.samusprax.classeviva.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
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
import java.util.concurrent.TimeUnit

class UpdateWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val userPrefs = applicationContext.getSharedPreferences(
                "user_prefs",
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

                    latestAgenda
                        .filter { it.key() !in oldAgendaKeys }
                        .forEach { event ->
                            showNotification(
                                title = "Agenda event added",
                                text = listOfNotNull(
                                    event.subjectDesc,
                                    event.notes,
                                    event.evtDatetimeBegin
                                )
                                    .filter { it.isNotBlank() }
                                    .joinToString(" — ")
                                    .ifBlank { "A new agenda event was added." },
                                notificationId = "agenda:${event.key()}".hashCode()
                            )
                        }

                    latestGrades
                        .filter { it.key() !in oldGradeKeys }
                        .forEach { grade ->
                            val value = grade.displayValue
                                ?: grade.decimalValue?.toString()
                                ?: "Value unavailable"

                            showNotification(
                                title = "Grade added",
                                text = listOfNotNull(
                                    grade.subjectDesc,
                                    value,
                                    grade.evtDate,
                                    grade.notesForFamily
                                )
                                    .filter { it.isNotBlank() }
                                    .joinToString(" — "),
                                notificationId = "grade:${grade.key()}".hashCode()
                            )
                        }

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
                                    .ifBlank { "A new note was added." },
                                notificationId = "note:${note.key()}".hashCode()
                            )
                        }
                }
            }

            // Save this check as the baseline for the next run.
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
        notificationId: Int
    ) {
        createNotificationChannel()

        val notification = NotificationCompat.Builder(
            applicationContext,
            CHANNEL_ID
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(applicationContext)
                .notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Notifications may be disabled or permission may not be granted.
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "School updates",
                NotificationManager.IMPORTANCE_DEFAULT
            )

            val manager = applicationContext.getSystemService(
                NotificationManager::class.java
            )
            manager.createNotificationChannel(channel)
        }
    }

    private data class Snapshot(
        val agenda: List<Agenda>? = emptyList(),
        val grades: List<Grade>? = emptyList(),
        val notes: List<Notes>? = emptyList()
    )

    companion object {
        private const val PREFS_NAME = "update_check_preferences"
        private const val CHANNEL_ID = "school_updates"
    }
}

/*
 * These keys identify items across checks. The fallback uses the item's
 * contents if the API item doesn't have enough ID fields.
 */
private fun Agenda.key(): String =
    evtId?.let { "agenda:$it" }
        ?: listOf(evtCode, evtDatetimeBegin, subjectId, notes).joinToString("|")

private fun Grade.key(): String =
    listOf(evtId, subjectId, evtDate, displayPos)
        .joinToString("|")

private fun Notes.key(): String =
    listOf(category.name, evtId).joinToString("|")

fun scheduleUpdateChecks(context: Context) {
    val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    val request = PeriodicWorkRequestBuilder<UpdateWorker>(
        15,
        TimeUnit.MINUTES
    )
        .setConstraints(constraints)
        .build()

    WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
        "school_update_check",
        ExistingPeriodicWorkPolicy.KEEP,
        request
    )

    WorkManager.getInstance(context)
        .enqueue(OneTimeWorkRequestBuilder<UpdateWorker>().build())

}
