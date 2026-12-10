package com.calimuun.tasky.ui.utils

import com.calimuun.tasky.database.TaskCompletedEntity
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

fun formatTaskDateTime(date: LocalDate?, time: LocalTime?): String {
    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    var dateText = ""
    if (date != null) {
        dateText += date.format(dateFormatter)
    }
    if (time != null) {
        dateText += " " + time.format(timeFormatter)
        dateText = dateText.trim()
    }
    return dateText
}