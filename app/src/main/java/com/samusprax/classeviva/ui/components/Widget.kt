package com.samusprax.classeviva.ui.components

import android.content.Context
import androidx.compose.runtime.mutableStateListOf

enum class SchoolWidgetType(val defaultOrder: Int) {
    GRADES_SUMMARY(defaultOrder = 0),
    BELOW_SIX_SUBJECTS(defaultOrder = 1)
}

data class SchoolWidgetItem(
    val type: SchoolWidgetType,
    val isVisible: Boolean = true,
    val order: Int = type.defaultOrder
)
class WidgetStorage(context: Context) {
    private val prefs = context.getSharedPreferences("school_widgets", Context.MODE_PRIVATE)

    fun save(widgets: List<SchoolWidgetItem>) {
        val raw = widgets
            .sortedBy { it.order }
            .joinToString(",") { "${it.type.name}:${it.isVisible}" }
        prefs.edit().putString("layout", raw).apply()
    }

    fun load(): List<SchoolWidgetItem> {
        val raw = prefs.getString("layout", null) ?: return defaultList()

        val saved = raw.split(",").mapIndexedNotNull { index, entry ->
            val (name, vis) = entry.split(":").takeIf { it.size == 2 } ?: return@mapIndexedNotNull null
            val type = runCatching { SchoolWidgetType.valueOf(name) }.getOrNull() ?: return@mapIndexedNotNull null
            SchoolWidgetItem(type = type, isVisible = vis.toBoolean(), order = index)
        }

        // Add any brand-new widgets you add to the enum later
        val missing = SchoolWidgetType.entries
            .filter { type -> saved.none { it.type == type } }
            .mapIndexed { i, type -> SchoolWidgetItem(type, isVisible = true, order = saved.size + i) }

        return saved + missing
    }

    private fun defaultList() = SchoolWidgetType.entries
        .sortedBy { it.defaultOrder }
        .mapIndexed { i, type -> SchoolWidgetItem(type, isVisible = true, order = i) }
}
// Esempio di gestione stato reattivo
class SchoolDashboardController(context: Context) {
    private val storage = WidgetStorage(context)
    private val _widgets = mutableStateListOf<SchoolWidgetItem>().apply {
        addAll(storage.load())
    }

    val widgets: List<SchoolWidgetItem>
        get() = _widgets.sortedBy { it.order }

    fun toggleVisibility(type: SchoolWidgetType) {
        val i = _widgets.indexOfFirst { it.type == type }
        if (i >= 0) {
            _widgets[i] = _widgets[i].copy(isVisible = !_widgets[i].isVisible)
            storage.save(widgets)
        }
    }

    fun moveUp(type: SchoolWidgetType) {
        val sorted = widgets.toMutableList()
        val pos = sorted.indexOfFirst { it.type == type }
        if (pos > 0) {
            sorted[pos] = sorted[pos - 1].also { sorted[pos - 1] = sorted[pos] }
            applyOrder(sorted)
        }
    }

    fun moveDown(type: SchoolWidgetType) {
        val sorted = widgets.toMutableList()
        val pos = sorted.indexOfFirst { it.type == type }
        if (pos in 0 until sorted.lastIndex) {
            sorted[pos] = sorted[pos + 1].also { sorted[pos + 1] = sorted[pos] }
            applyOrder(sorted)
        }
    }

    fun resetDefaults() {
        _widgets.clear()
        SchoolWidgetType.entries.sortedBy { it.defaultOrder }.forEachIndexed { i, type ->
            _widgets.add(SchoolWidgetItem(type, isVisible = true, order = i))
        }
        storage.save(widgets)
    }

    private fun applyOrder(sorted: List<SchoolWidgetItem>) {
        sorted.forEachIndexed { idx, item ->
            val i = _widgets.indexOfFirst { it.type == item.type }
            if (i >= 0) _widgets[i] = item.copy(order = idx)
        }
        storage.save(widgets)
    }
}