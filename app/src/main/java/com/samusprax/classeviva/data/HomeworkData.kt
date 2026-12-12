package com.samusprax.classeviva.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samusprax.classeviva.api.*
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

    var grades by mutableStateOf<List<Grade>>(emptyList())
        private set

    var notes by mutableStateOf<List<Notes>>(emptyList())
        private set

    var user by mutableStateOf<WhoAmI?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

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
            try {
                errorMessage = null
                agenda = agenda(
                    studentId = loaduser().toString(),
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
                errorMessage = null
                val studentId = loaduser().toString()
                grades = grades(studentId = studentId)
            } catch (error: Exception) {
                errorMessage = error.message ?: "Could not load grades"
            }
        }
    }

    fun refreshNotes() {
        viewModelScope.launch {
            try {
                errorMessage = null
                val studentId = loaduser().toString()
                notes = notes(studentId = studentId).toSortedNotes()
            } catch (error: Exception) {
                errorMessage = error.message ?: "Could not load notes"
            }
        }
    }
}