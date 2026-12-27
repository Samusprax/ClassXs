package com.samusprax.classeviva.ui.school

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.samusprax.classeviva.api.AbsenceCategory
import com.samusprax.classeviva.api.AbsenceEvent
import com.samusprax.classeviva.api.toCategory
import com.samusprax.classeviva.data.AgendaViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val PositiveBg = Color(0xFF1B5E20).copy(alpha = 0.15f)
private val PositiveFg = Color(0xFF2E7D32)
private val NegativeBg = Color(0xFFC62828).copy(alpha = 0.15f)
private val NegativeFg = Color(0xFFC62828)
private val NeutralBg = Color(0xFF1565C0).copy(alpha = 0.15f)
private val NeutralFg = Color(0xFF1565C0)

@Composable
fun AbsencesScreen(
    viewModel: AgendaViewModel,
    contentPadding: PaddingValues
) {
    var selectedCategory by remember { mutableStateOf<AbsenceCategory?>(null) }

    val sortedEvents = remember(viewModel.absences) {
        viewModel.absences.sortedWith(
            compareByDescending<AbsenceEvent> { event ->
                event.evtDate?.let { raw ->
                    runCatching {
                        LocalDate.parse(raw, DateTimeFormatter.ISO_LOCAL_DATE)
                    }.getOrNull()
                }
            }.thenByDescending { it.evtId ?: 0 }
        )
    }

    val filteredEvents = remember(sortedEvents, selectedCategory) {
        selectedCategory?.let { cat ->
            sortedEvents.filter { it.toCategory() == cat }
        } ?: sortedEvents
    }

    val unjustifiedCount = remember(sortedEvents) {
        sortedEvents.count { it.isJustified == false }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "absences_header") {
            AbsencesDetailHeader(
                totalEvents = sortedEvents.size,
                unjustifiedCount = unjustifiedCount
            )
        }

        item(key = "absences_filters") {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("Tutti (${sortedEvents.size})") }
                    )
                }
                items(
                    items = AbsenceCategory.entries,
                    key = { it.name }
                ) { category ->
                    val count = sortedEvents.count { it.toCategory() == category }
                    val categoryLabel = stringResource(category.labelRes)

                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            selectedCategory =
                                if (selectedCategory == category) null else category
                        },
                        label = {
                            Text("$categoryLabel ($count)")
                        }
                    )
                }
            }
        }

        if (filteredEvents.isEmpty()) {
            item(key = "absences_empty_state") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = PositiveFg,
                            modifier = Modifier.size(36.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Nessun evento trovato",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (selectedCategory == null) {
                                    "Non ci sono assenze, ritardi o uscite anticipate registrate."
                                } else {
                                    "Nessun evento per il filtro \"${selectedCategory!!.labelRes}\"."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            items(
                items = filteredEvents,
                key = { it.evtId ?: "${it.evtDate}_${it.evtCode}_${it.hashCode()}" }
            ) { event ->
                AbsenceDetailCard(event = event)
            }
        }
    }
}

@Composable
private fun AbsencesDetailHeader(
    totalEvents: Int,
    unjustifiedCount: Int
) {
    val (badgeBg, badgeFg) = when {
        unjustifiedCount > 0 -> NegativeBg to NegativeFg
        totalEvents > 0 -> PositiveBg to PositiveFg
        else -> NeutralBg to NeutralFg
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.EventBusy,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = "Assenze e ritardi",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (totalEvents > 0) {
                Surface(
                    shape = CircleShape,
                    color = badgeBg,
                    contentColor = badgeFg
                ) {
                    Text(
                        text = if (unjustifiedCount > 0) {
                            "$unjustifiedCount da giustificare"
                        } else {
                            "Tutto giustificato"
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Text(
            text = "$totalEvents ${if (totalEvents == 1) "evento registrato" else "eventi registrati"}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AbsenceDetailCard(
    event: AbsenceEvent
) {
    var expanded by remember(event.evtId, event.evtDate) { mutableStateOf(false) }

    val category = event.toCategory()
    val formattedDate = event.evtDate?.let { raw ->
        runCatching {
            LocalDate.parse(raw, DateTimeFormatter.ISO_LOCAL_DATE)
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        }.getOrDefault(raw)
    } ?: "Data n/d"

    val justified = event.isJustified == true
    val (statusBg, statusFg, statusText) = if (justified) {
        Triple(PositiveBg, PositiveFg, "Giustificata")
    } else {
        Triple(NegativeBg, NegativeFg, "Da giustificare")
    }

    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "AbsenceChevron_${event.evtId}"
    )

    Card(
        onClick = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (justified) NeutralBg else NegativeBg,
                    contentColor = if (justified) NeutralFg else NegativeFg,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.EventBusy,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "${category.labelRes} • $formattedDate",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subtitle = event.justifReasonDesc?.takeIf { it.isNotBlank() }
                        ?: event.evtValue?.takeIf { it.isNotBlank() }?.let { "Valore: $it" }
                        ?: event.evtCode?.takeIf { it.isNotBlank() }?.let { "Codice: $it" }
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = CircleShape,
                    color = statusBg,
                    contentColor = statusFg
                ) {
                    Text(
                        text = statusText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .size(22.dp)
                        .rotate(chevronRotation)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    DetailRow(label = "Tipo", value = stringResource(category.labelRes))
                    DetailRow(label = "Data", value = formattedDate)
                    DetailRow(label = "Stato", value = statusText)
                    event.justifReasonDesc?.takeIf { it.isNotBlank() }?.let {
                        DetailRow(label = "Motivazione", value = it)
                    }
                    event.justifReasonCode?.takeIf { it.isNotBlank() }?.let {
                        DetailRow(label = "Codice giustifica", value = it)
                    }
                    event.evtValue?.takeIf { it.isNotBlank() }?.let {
                        DetailRow(label = "Dettaglio valore", value = it)
                    }
                    event.evtHPos?.let {
                        DetailRow(label = "Ora / Posizione", value = it.toString())
                    }
                    if (event.hoursAbsence.isNotEmpty()) {
                        DetailRow(label = "Ore coinvolte", value = event.hoursAbsence.joinToString(", "))
                    }
                    event.evtCode?.takeIf { it.isNotBlank() }?.let {
                        DetailRow(label = "Codice evento", value = it)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.58f)
        )
    }
}