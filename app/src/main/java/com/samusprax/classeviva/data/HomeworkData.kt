package com.samusprax.classeviva.data

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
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
        dateTo: String,
    ) {
        viewModelScope.launch {
            try {
                val studentId = loaduser().toString()
                val loadedAgenda = agenda(
                    studentId = studentId,
                    dateFrom = dateFrom,
                    dateTo = dateTo
                )
                val overrides = loadIsTestOverrides()

                val updatedEvents = loadedAgenda.map { event ->
                    val savedChoice = event.evtId?.let { overrides[it.toString()] }
                    event.copy(isTest = savedChoice ?: isTestEvent(event))
                }

                val mergedById = LinkedHashMap<Int, Agenda>()

                agenda.filter { it.evtId != null }.forEach { event ->
                    mergedById[event.evtId!!] = event
                }

                updatedEvents.filter { it.evtId != null }.forEach { event ->
                    mergedById[event.evtId!!] = event
                }

                val eventsWithoutId =
                    agenda.filter { it.evtId == null } +
                            updatedEvents.filter { it.evtId == null }

                agenda = mergedById.values.toList() + eventsWithoutId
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
                grades = grades(studentId = loaduser().toString())
            } catch (error: Exception) {
                errorMessage = error.message ?: "Could not load grades"
            }
        }
    }

    fun refreshNotes() {
        viewModelScope.launch {
            try {
                notes = notes(studentId = loaduser().toString()).toSortedNotes()
            } catch (error: Exception) {
                errorMessage = error.message ?: "Could not load notes"
            }
        }
    }

    fun refreshAbsences(
        dateFrom: String? = null,
        dateTo: String? = null,
    ) {
        viewModelScope.launch {
            try {
                absences = absences(
                    studentId = loaduser().toString(),
                    dateFrom = dateFrom,
                    dateTo = dateTo
                )
            } catch (error: Exception) {
                errorMessage = error.message ?: "Could not load absences"
            }
        }
    }
    private val testPattern = Regex(
        """(?i)(?<![\p{L}\p{N}])(?:verifica|test|interrogazione|exam|esame|compito(?:\s+in\s+classe)?|prova\s+(?:scritta|orale|di recupero))(?![\p{L}\p{N}])"""
    )

    private fun isTestEvent(event: Agenda): Boolean {
        val text = listOfNotNull(event.notes).joinToString(" ")

        return testPattern.containsMatchIn(text)
    }
    private val prefs
        get() = getApplication<Application>().getSharedPreferences(
            UpdateStorage.PREFS_NAME,
            Context.MODE_PRIVATE
        )

    private val overridesKey = "is_test_overrides"

    private fun loadIsTestOverrides(): MutableMap<String, Boolean> =
        runCatching {
            val json = prefs.getString(overridesKey, null) ?: return mutableMapOf()
            val type = object : com.google.gson.reflect.TypeToken<MutableMap<String, Boolean>>() {}.type
            Gson().fromJson<MutableMap<String, Boolean>>(json, type) ?: mutableMapOf()
        }.getOrDefault(mutableMapOf())

    fun setEventIsTest(eventId: Int, isTest: Boolean) {
        val overrides = loadIsTestOverrides()
        overrides[eventId.toString()] = isTest

        prefs.edit()
            .putString(overridesKey, Gson().toJson(overrides))
            .apply()

        agenda = agenda.map { event ->
            if (event.evtId == eventId) event.copy(isTest = isTest) else event
        }
    }
    fun loadSampleGrades() {
        agenda = sampleAgenda
        grades = sampleGrades       // keep this here
        notes = sampleNotes
        absences = sampleAbsences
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
        evtDatetimeBegin = "2026-12-29T08:00:00Z",
        evtDatetimeEnd = "2026-12-14T09:00:00Z",
        isFullDay = false,
        notes = "Pag. 128, es. 24–67: completare gli esercizi sulle equazioni di quindicesimo grado. Scrivere tutti i passaggi in modo ordinato, indicando le operazioni eseguite su entrambi i membri. Dopo aver trovato la soluzione, verificarla sostituendola nell’equazione iniziale. Ripassare le regole per eliminare le parentesi e gestire i segni. Portare il quaderno con il lavoro completo alla prossima lezione.",
        authorName = "Prof.ssa Rossi",
        classDesc = "Verifica sui polinomi",
        subjectId = 1,
        subjectDesc = "MATEMATICA",
        isTest = true
    ),
    Agenda(
        evtId = 1002,
        evtCode = "COMP",
        evtDatetimeBegin = "2026-12-30T10:00:00Z",
        evtDatetimeEnd = "2026-12-14T11:00:00Z",
        isFullDay = false,
        notes = "Pag. 76, leggere il brano; pag. 77, es. 1–5. Rileggere il testo e sottolineare le parole sconosciute. Svolgere palle gli esercizi di comprensione, poi scrivere sul quaderno un riassunto di almeno quindici righe, usando parole proprie e seguendo l’ordine degli avvenimenti.",
        authorName = "Prof. Bianchi",
        classDesc = "Interrogazioni",
        subjectId = 2,
        subjectDesc = "ITALIANO",
        isTest = true
    ),
    Agenda(
        evtId = 1003,
        evtCode = "COMP",
        evtDatetimeBegin = "2027-01-03T00:00:00Z",
        evtDatetimeEnd = "2026-12-16T23:59:00Z",
        isFullDay = true,
        notes = "Completare gli esercizi assegnati.",
        authorName = "Prof. Neri",
        classDesc = "Consegna compiti",
        subjectId = 4,
        subjectDesc = "Scienze",
        homeworkId = 2001,
        isTest = true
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
        subjectDesc = "Inglese",
        isTest = true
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

private val sampleAbsences = listOf(
    AbsenceEvent(
        evtId = 13829973,
        evtCode = "ABA0",
        evtDate = "2026-10-10",
        isJustified = false,
        justifReasonCode = "A",
        justifReasonDesc = "Motivi di salute",
        webJustifStatus = 1
    ),
    AbsenceEvent(
        evtId = 16110523,
        evtCode = "ABA0",
        evtDate = "2026-11-10",
        isJustified = false,
        justifReasonCode = "A",
        justifReasonDesc = "Motivi di salute",
        webJustifStatus = 1
    ),
    AbsenceEvent(
        evtId = 16111231,
        evtCode = "ABU0",
        evtDate = "2026-11-20",
        evtHPos = 8,
        evtValue = "1",
        isJustified = false,
        justifReasonCode = "D",
        justifReasonDesc = "Problemi di trasporto / traffico",
        webJustifStatus = 1
    ),
    AbsenceEvent(
        evtId = 16915318,
        evtCode = "ABA0",
        evtDate = "2026-11-21",
        isJustified = true,
        justifReasonCode = "A",
        justifReasonDesc = "Motivi di salute",
        webJustifStatus = 1
    ),
    AbsenceEvent(
        evtId = 16915324,
        evtCode = "ABA0",
        evtDate = "2026-12-03",
        isJustified = true,
        justifReasonCode = "A",
        justifReasonDesc = "Motivi di salute",
        webJustifStatus = 1
    ),
    AbsenceEvent(
        evtId = 17679149,
        evtCode = "ABA0",
        evtDate = "2026-12-12",
        isJustified = true,
        justifReasonCode = "A",
        justifReasonDesc = "Motivi di salute",
        webJustifStatus = 1
    )
)


