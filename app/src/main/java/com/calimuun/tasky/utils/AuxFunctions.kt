package com.calimuun.tasky.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.calimuun.tasky.database.RoutineEntity
import com.calimuun.tasky.database.TaskEntity
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.time.Duration.Companion.seconds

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

fun TaskEntity.isDelayed(now: LocalDateTime = LocalDateTime.now()): Boolean {
	return when {
		date != null && time != null -> {
			LocalDateTime.of(date, time).isBefore(now)
		}
		else -> false
	}
}

fun RoutineEntity.isDelayed(now: LocalDateTime = LocalDateTime.now()): Boolean {
	return LocalDateTime.of(date, time).isBefore(now)
}

@Composable
fun rememberCurrentDateTime(): LocalDateTime {
	var currentDateTime by remember { mutableStateOf(LocalDateTime.now()) }

	LaunchedEffect(Unit) {
		while (true) {
			delay(10.seconds)
			currentDateTime = LocalDateTime.now()
		}
	}

	return currentDateTime
}