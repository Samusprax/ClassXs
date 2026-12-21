package com.samusprax.classeviva.data

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.samusprax.classeviva.api.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.OffsetDateTime

suspend fun loaduser(): String? {
    val user = whoAmI()
    return user.id
}

class AgendaViewModel(application: Application) : AndroidViewModel(application) {

    var agenda by mutableStateOf<List<Agenda>>(emptyList())
        private set

    fun loadSavedAgenda() {
        val prefs = getApplication<Application>().getSharedPreferences(
            UpdateStorage.PREFS_NAME,
            Context.MODE_PRIVATE
        )

        val savedJson = prefs.getString(UpdateStorage.SNAPSHOT_KEY, null)

        agenda = savedJson?.let { json ->
            runCatching {
                Gson().fromJson(json, AgendaSnapshot::class.java)
                    ?.agenda
                    .orEmpty()
            }.getOrDefault(emptyList())
        }.orEmpty()
    }

    private data class AgendaSnapshot(
        val agenda: List<Agenda>? = emptyList()
    )

    var grades by mutableStateOf<List<Grade>>(emptyList())
        private set

    var notes by mutableStateOf<List<Notes>>(emptyList())
        private set

    var absences by mutableStateOf<List<AbsenceEvent>>(emptyList())
        private set

    var user by mutableStateOf<WhoAmI?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set
    suspend fun refreshUserAndWait(): Boolean {
        return try {
            user = whoAmI()
            true
        } catch (error: Exception) {
            false
        }
    }

    fun refreshUser() {
        viewModelScope.launch {
            try {
                user = whoAmI()
            } catch (error: Exception) {
            }
        }
    }

    fun refreshAgenda(
        dateFrom: String,
        dateTo: String
    ) {
        viewModelScope.launch {
            if (user?.id == null) {
                errorMessage = "User ID is missing."
                return@launch
            }

            try {
                agenda = agenda(
                    studentId = user?.id.toString(),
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

    fun refreshGrades() {
        viewModelScope.launch {
            try {
                grades = grades(studentId = user?.id.toString())
            } catch (error: Exception) {
                errorMessage = error.message ?: "Could not load grades"
            }
        }
    }

    fun refreshNotes() {
        viewModelScope.launch {
            try {
                notes = notes(studentId = user?.id.toString()).toSortedNotes()
            } catch (error: Exception) {
                errorMessage = error.message ?: "Could not load notes"
            }
        }
    }

    fun refreshAbsences(
        dateFrom: String? = null,
        dateTo: String? = null
    ) {
        viewModelScope.launch {
            try {
                absences = absences(
                    studentId = user?.id.toString(),
                    dateFrom = dateFrom,
                    dateTo = dateTo
                )
            } catch (error: Exception) {
                errorMessage = error.message ?: "Could not load absences"
            }
        }
    }
}


private val sampleGrades = listOf(
    Grade(
        subjectId = 1,
        subjectCode = "MAT",
        subjectDesc = "MATEMATICA",
        evtId = 101,
        evtCode = "VER",
        evtDate = "2026-12-10",
        decimalValue = 5.0,
        displayValue = "5",
        componentDesc = "Verifica scritta",
        periodDesc = "Primo quadrimestre",
        teacherName = "Prof.ssa Rossi"
    ),
    Grade(
        subjectId = 1,
        subjectCode = "MAT",
        subjectDesc = "MATEMATICA",
        evtId = 102,
        evtCode = "INT",
        evtDate = "2026-12-03",
        decimalValue = 5.5,
        displayValue = "5.5",
        componentDesc = "Interrogazione",
        periodDesc = "Primo quadrimestre",
        teacherName = "Prof.ssa Rossi"
    ),

    Grade(
        subjectId = 2,
        subjectCode = "ITA",
        subjectDesc = "ITALIANO",
        evtId = 201,
        evtCode = "VER",
        evtDate = "2026-12-09",
        decimalValue = 8.5,
        displayValue = "8½",
        componentDesc = "Tema",
        periodDesc = "Primo quadrimestre",
        teacherName = "Prof. Bianchi"
    ),
    Grade(
        subjectId = 2,
        subjectCode = "ITA",
        subjectDesc = "ITALIANO",
        evtId = 202,
        evtCode = "INT",
        evtDate = "2026-12-02",
        decimalValue = 8.0,
        displayValue = "8",
        componentDesc = "Interrogazione",
        periodDesc = "Primo quadrimestre",
        teacherName = "Prof. Bianchi"
    ),

    Grade(
        subjectId = 3,
        subjectCode = "ENG",
        subjectDesc = "INGLESE",
        evtId = 301,
        evtCode = "VER",
        evtDate = "2026-12-06",
        decimalValue = 6.0,
        displayValue = "6",
        componentDesc = "Test di grammatica",
        periodDesc = "Primo quadrimestre",
        teacherName = "Prof.ssa Verdi"
    ),
    Grade(
        subjectId = 3,
        subjectCode = "ENG",
        subjectDesc = "INGLESE",
        evtId = 302,
        evtCode = "ORA",
        evtDate = "2026-11-28",
        decimalValue = 5.5,
        displayValue = "5.5",
        componentDesc = "Orale",
        periodDesc = "Primo quadrimestre",
        teacherName = "Prof.ssa Verdi"
    ),

    Grade(
        subjectId = 4,
        subjectCode = "SCI",
        subjectDesc = "SCIENZE",
        evtId = 401,
        evtCode = "VER",
        evtDate = "2026-12-05",
        decimalValue = 8.0,
        displayValue = "b",
        componentDesc = "Verifica",
        periodDesc = "Trimestre",
        teacherName = "Prof. Neri",
        notesForFamily = "Verifica scritta su scienze idk"
    ),
    Grade(
        subjectId = 4,
        subjectCode = "SCI",
        subjectDesc = "SCIENZE",
        evtId = 402,
        evtCode = "LAB",
        evtDate = "2026-11-27",
        decimalValue = 9.0,
        displayValue = "9",
        componentDesc = "Laboratorio",
        periodDesc = "Primo quadrimestre",
        teacherName = "Prof. Neri"
    ),

    Grade(
        subjectId = 5,
        subjectCode = "STO",
        subjectDesc = "STORIA",
        evtId = 501,
        evtCode = "VER",
        evtDate = "2026-12-04",
        decimalValue = 7.0,
        displayValue = "7",
        componentDesc = "Verifica",
        periodDesc = "Primo quadrimestre",
        teacherName = "Prof.ssa Gialli"
    ),
    Grade(
        subjectId = 5,
        subjectCode = "STO",
        subjectDesc = "Storia",
        evtId = 502,
        evtCode = "INT",
        evtDate = "2026-11-26",
        decimalValue = 8.0,
        displayValue = "8",
        componentDesc = "Interrogazione",
        periodDesc = "Primo quadrimestre",
        teacherName = "Prof.ssa Gialli"
    )
)

private val sampleAgenda = listOf(
    Agenda(
        evtId = 1001,
        evtCode = "LEZ",
        evtDatetimeBegin = "2026-12-14T08:00:00Z",
        evtDatetimeEnd = "2026-12-14T09:00:00Z",
        isFullDay = false,
        notes = "Pag. 128, es. 24–67: completare gli esercizi sulle equazioni di quindicesimo grado. Scrivere tutti i passaggi in modo ordinato, indicando le operazioni eseguite su entrambi i membri. Dopo aver trovato la soluzione, verificarla sostituendola nell’equazione iniziale. Ripassare le regole per eliminare le parentesi e gestire i segni. Portare il quaderno con il lavoro completo alla prossima lezione.",
        authorName = "Prof.ssa Rossi",
        classDesc = "Verifica sui polinomi",
        subjectId = 1,
        subjectDesc = "MATEMATICA"
    ),
    Agenda(
        evtId = 1002,
        evtCode = "COMP",
        evtDatetimeBegin = "2026-12-14T10:00:00Z",
        evtDatetimeEnd = "2026-12-14T11:00:00Z",
        isFullDay = false,
        notes = "Pag. 76, leggere il brano; pag. 77, es. 1–5. Rileggere il testo e sottolineare le parole sconosciute. Svolgere palle gli esercizi di comprensione, poi scrivere sul quaderno un riassunto di almeno quindici righe, usando parole proprie e seguendo l’ordine degli avvenimenti.",
        authorName = "Prof. Bianchi",
        classDesc = "Interrogazioni",
        subjectId = 2,
        subjectDesc = "ITALIANO"
    ),
    Agenda(
        evtId = 1003,
        evtCode = "COMP",
        evtDatetimeBegin = "2026-12-16T00:00:00Z",
        evtDatetimeEnd = "2026-12-16T23:59:00Z",
        isFullDay = true,
        notes = "Completare gli esercizi assegnati.",
        authorName = "Prof. Neri",
        classDesc = "Consegna compiti",
        subjectId = 4,
        subjectDesc = "Scienze",
        homeworkId = 2001
    ),
    Agenda(
        evtId = 1004,
        evtCode = "LEZ",
        evtDatetimeBegin = "2026-12-17T11:00:00Z",
        evtDatetimeEnd = "2026-12-17T12:00:00Z",
        isFullDay = false,
        notes = "Portare il quaderno di grammatica.",
        authorName = "Prof.ssa Verdi",
        classDesc = "Lezione di grammatica",
        subjectId = 3,
        subjectDesc = "Inglese"
    )
)

private val sampleNotes = listOf(
    Notes(
        evtId = 3001,
        evtText = "L'alunno lancia un banco fuori dalla finestra.",
        evtDate = "2026-12-10",
        authorName = "Prof.ssa Rossi",
        readStatus = true,
        category = NoteCategory.NTTE
    ),
)

