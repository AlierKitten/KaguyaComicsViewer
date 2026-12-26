package com.kaguya.comicsviewer.domain.model

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK;

    companion object {
        fun fromOrdinal(value: Int): ThemeMode = entries.getOrNull(value) ?: SYSTEM
    }
}
