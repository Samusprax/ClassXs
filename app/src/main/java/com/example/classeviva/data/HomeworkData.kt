package com.example.classeviva.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.classeviva.api.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.OffsetDateTime

suspend fun loaduser(): String? {
    val user = whoAmI()
    return user.id
}

class AgendaViewModel : ViewModel() {

    var agenda by mutableStateOf<List<Agenda>>(emptyList())
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun refreshAgenda(
        studentId: String,
        dateFrom: String,
        dateTo: String
    ) {
        viewModelScope.launch {
            try {
                errorMessage = null
                agenda = agenda(
                    studentId = studentId,
                    dateFrom = dateFrom,
                    dateTo = dateTo
                )
            } catch (error: Exception) {
                errorMessage = error.message ?: "Could not load the agenda"
            }
        }
    }

    fun eventsForDay(date: LocalDate): List<Agenda> {
        return agenda.filter { event ->
            val eventDate = event.evtDatetimeBegin?.let { value ->
                runCatching { LocalDate.parse(value) }
                    .recoverCatching { OffsetDateTime.parse(value).toLocalDate() }
                    .getOrNull()
            }

            eventDate == date
        }
    }
}




// dati dallapi di classeviva
data class Homework(
    val evtId: Int,
    val evtCode: String,
    val evtDatetimeBegin: String,
    val evtDatetimeEnd: String,
    val isFullDay: Boolean,
    val notes: String,
    val authorName: String,
    val classDesc: String,
    val subjectId: Int?,
    val subjectDesc: String?,
    val homeworkId: Int?
)

val homeworkList = listOf(
    Homework(
        evtId = 1878740,
        evtCode = "AGHW",
        evtDatetimeBegin = "2026-03-16T11:00:00+01:00",
        evtDatetimeEnd = "2026-03-16T12:00:00+01:00",
        isFullDay = false,
        notes = "interrogazione",
        authorName = "redacted teacher 1",
        classDesc = "redacted class",
        subjectId = 211511,
        subjectDesc = "chimica",
        homeworkId = null
    ),
    Homework(
        evtId = 1893972,
        evtCode = "AGHW",
        evtDatetimeBegin = "2026-03-17T08:00:00+01:00",
        evtDatetimeEnd = "2026-03-17T09:00:00+01:00",
        isFullDay = false,
        notes = "Sezioni: 354 - figura B",
        authorName = "redacted teacher 2",
        classDesc = "redacted class",
        subjectId = 211496,
        subjectDesc = "disegno",
        homeworkId = null
    ),
    Homework(
        evtId = 1878767,
        evtCode = "AGHW",
        evtDatetimeBegin = "2026-03-20T09:00:00+01:00",
        evtDatetimeEnd = "2026-03-20T10:00:00+01:00",
        isFullDay = false,
        notes = "interrogazione",
        authorName = "redacted teacher 1",
        classDesc = "redacted class",
        subjectId = 211511,
        subjectDesc = "chimica",
        homeworkId = null
    )
)