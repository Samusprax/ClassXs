package com.samusprax.classeviva.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.samusprax.classeviva.api.Agenda
import com.samusprax.classeviva.api.AgendaResponse
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import android.R.attr.subtitle
import androidx.compose.foundation.layout.aspectRatio
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.RadioButton
import androidx.core.os.LocaleListCompat
import com.samusprax.classeviva.ThemeMode

@Composable
fun SettingsScreen(contentPadding: PaddingValues,
                   themeMode: ThemeMode,
                   onThemeModeChange: (ThemeMode) -> Unit,
                   pureBlack: Boolean,
                   onPureBlackChange: (Boolean) -> Unit
) {
    var isDarkModeEnabled by remember { mutableStateOf(false) }
    var isNotificationsEnabled by remember { mutableStateOf(true) }
    var expanded by remember { mutableStateOf(false) }
    LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {
                Text(
                    text = "Preferenze",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            item {
                SettingSwitchItem(
                    subtitle = "",
                    title = "Dark mode",
                    checked = isDarkModeEnabled,
                    onCheckedChange = { isDarkModeEnabled = it }
                )
            }
            item {
                SettingSwitchItem(
                    title = "Notifications",
                    subtitle = "",
                    checked = isNotificationsEnabled,
                    onCheckedChange = { isNotificationsEnabled = it }
                )
            }

            item {
                HorizontalDivider(modifier = Modifier
                    .padding(vertical = 8.dp)
                    )
            }

            item {
                Text(
                    text = "Altro",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            item {
                SettingClickableItem(
                    title = "Account",
                    subtitle = "",
                    onClick = {}
                )
            }

            item {
                SettingClickableItem(
                    title = "Informazioni sull'app",
                    subtitle = "Versione 1.0.0",
                    onClick = {}
                )
            }
        item {
            Column {
                Button(onClick = { expanded = true }) {
                    Text("Language")
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("English") },
                        onClick = {
                            expanded = false
                            AppCompatDelegate.setApplicationLocales(
                                LocaleListCompat.forLanguageTags("en")
                            )
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("Italiano") },
                        onClick = {
                            expanded = false
                            AppCompatDelegate.setApplicationLocales(
                                LocaleListCompat.forLanguageTags("it")
                            )
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("Use device language") },
                        onClick = {
                            expanded = false
                            AppCompatDelegate.setApplicationLocales(
                                LocaleListCompat.getEmptyLocaleList()
                            )
                        }
                    )
                }
            }
        }
        item {
            Column {
                Text("Theme")

                ThemeMode.entries.forEach { mode ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = themeMode == mode,
                            onClick = { onThemeModeChange(mode) }
                        )
                        Text(
                            text = mode.name,
                            modifier = Modifier.clickable {
                                onThemeModeChange(mode)
                            }
                        )
                    }
                }

                if (themeMode == ThemeMode.Dark) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = pureBlack,
                            onCheckedChange = onPureBlackChange
                        )
                        Text("Pure black background")
                    }
                }
            }
        }

    }
}


@Composable
fun SettingSwitchItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable{ onCheckedChange(!checked) }
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun SettingClickableItem(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
        }
    }
}