package com.example.paper_tracker_project_487.data.local

import androidx.room.TypeConverter

// SQLite has no list type, so a list is stored as one text with a line per item
class Converters {

    @TypeConverter
    fun fromList(list: List<String>): String = list.joinToString("\n")

    @TypeConverter
    fun toList(text: String): List<String> = if (text.isEmpty()) emptyList() else text.split("\n")
}
