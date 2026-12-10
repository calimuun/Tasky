package com.calimuun.tasky.ui.utils

import android.text.format.DateFormat
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.calimuun.tasky.R
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

object TimeDatePicker {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun TimePicker(
        onConfirm: (TimePickerState) -> Unit,
        onDismiss: () -> Unit,
        initialTime: LocalTime? = null
    ) {
        val initialTime = initialTime ?: LocalTime.now()

        val timePickerState = rememberTimePickerState(
            initialHour = initialTime.hour,
            initialMinute = initialTime.minute,
            is24Hour = DateFormat.is24HourFormat(LocalContext.current)
        )

        var isTimePicker by remember { mutableStateOf(true) }

        TaskyDialogPopup(
            title = stringResource(R.string.time_picker_title),
            positiveButtonText = stringResource(R.string.confirm),
            positiveButtonAction = { onConfirm(timePickerState) },
            negativeButtonText = stringResource(R.string.cancel),
            negativeButtonAction = onDismiss,
            onDismissRequest = onDismiss
        ) {
            if (isTimePicker) {
                androidx.compose.material3.TimePicker(
                    state = timePickerState
                )
            } else {
                TimeInput(
                    state = timePickerState
                )
            }

            TextButton (
                onClick = { isTimePicker = !isTimePicker },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(
                        if (isTimePicker)
                            R.drawable.ic_keyboard
                        else
                            R.drawable.ic_clock
                    ),
                    contentDescription = null,
                    modifier = Modifier.padding(
                        end = 5.dp
                    )
                )

                Text(stringResource(
                    if (isTimePicker)
                        R.string.picker_switch_keyboard
                    else
                        R.string.time_picker_switch_clock
                ))
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun DatePicker(
        onConfirm: (DatePickerState) -> Unit,
        onDismiss: () -> Unit,
        initialDate: LocalDate? = null
    ) {
        val initialDate = initialDate ?: LocalDate.now()

        val datePickerState = rememberDatePickerState(
            initialSelectedDate = initialDate,
            selectableDates = DateSelectablePointForward
        )

        DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(onClick = { onConfirm(datePickerState) }) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            androidx.compose.material3.DatePicker(
                state = datePickerState
            )
        }
    }

    private object DateSelectablePointForward : SelectableDates {
        override fun isSelectableDate(utcTimeMillis: Long): Boolean {
            val startOfTodayUtc = LocalDate.now(ZoneOffset.UTC)
                .atStartOfDay()
                .toInstant(ZoneOffset.UTC)
                .toEpochMilli()

            return utcTimeMillis >= startOfTodayUtc
        }

        override fun isSelectableYear(year: Int): Boolean {
            return year >= LocalDate.now().year
        }
    }
}