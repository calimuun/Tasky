package com.calimuun.tasky.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.calimuun.tasky.App
import com.calimuun.tasky.R
import com.calimuun.tasky.database.TaskEntity
import com.calimuun.tasky.database.TaskRepository
import com.calimuun.tasky.ui.utils.TimeDatePicker
import com.calimuun.tasky.ui.utils.formatTaskDateTime
import com.calimuun.tasky.utils.AlarmScheduler
import com.calimuun.tasky.utils.AppDataStore
import com.calimuun.tasky.viewmodel.TaskViewModel
import com.calimuun.tasky.viewmodel.TaskViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.compose.rememberKonfettiState
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.emitter.Emitter
import org.w3c.dom.Text
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import java.util.concurrent.TimeUnit
import java.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(
    onClick: (TaskEntity) -> Unit,
    viewModel: TaskViewModel = run {
        val db = (LocalContext.current.applicationContext as App).database
        val repository = TaskRepository(db, db.taskDao(), db.taskCompletedDao())
        viewModel(
            factory = TaskViewModelFactory(
                db.taskDao(),
                repository
            )
        )
    }
) {
    val tasks by viewModel.allTasks.collectAsState()
    val context = LocalContext.current
    val party = remember {
        Party(
            speed = 0f,
            maxSpeed = 30f,
            damping = 0.9f,
            spread = 360,
            colors = listOf(0x5248cf, 0x1b155b, 0x03002d, 0x958dfd),
            emitter = Emitter(duration = 100, TimeUnit.MILLISECONDS).max(100)
        )
    }
    val konfettiState = rememberKonfettiState()
    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showBottomSheet = true }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = null
                )
            }
        },
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) { innerPadding ->
        if (tasks.isEmpty()) {
            EmptyWarning(
                text = stringResource(R.string.no_pending_tasks),
                subtitle = stringResource(R.string.tap_plus_to_add)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                contentPadding = innerPadding,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val sortedTasks = tasks.sortedBy { task ->
                    if (task.date != null && task.time != null) {
                        LocalDateTime.of(task.date, task.time)
                    } else if (task.date != null) {
                        LocalDateTime.of(task.date, LocalTime.now())
                    }  else if (task.time != null) {
                        LocalDateTime.of(LocalDate.now(), task.time)
                    } else {
                        LocalDateTime.now()
                    }
                }.sortedBy { task ->
                    if (task.date == null && task.time == null) {
                        task.title
                    } else {
                        ""
                    }
                }

                items(
                    items = sortedTasks,
                    key = { it.id }
                ) { task ->
                    val dateText = remember(task.date, task.time) {
                        formatTaskDateTime(task.date, task.time)
                    }

                    TaskRoutineCard(
                        title = task.title,
                        description = task.description,
                        date = dateText,
                        onClick = { onClick(task) },
                        onCheckedChange = {
                            if (tasks.size == 1) {
                                konfettiState.start(party)
                            }

                            viewModel.completeTask(task)
                            AlarmScheduler.cancelTask(context, task.id)
                        }
                    )
                }
            }
        }

        if (showBottomSheet) {
            val taskTitle = rememberTextFieldState()
            val taskDescription = rememberTextFieldState()
            var hasUserTyped by remember { mutableStateOf(false) }
            var selectedDate: LocalDate? by remember { mutableStateOf(null) }
            var selectedTime: LocalTime? by remember { mutableStateOf(null) }
            var showDatePicker by remember { mutableStateOf(false) }
            var showTimePicker by remember { mutableStateOf(false) }
            val pastTimeErrorText = stringResource(R.string.time_past_error)
            val coroutineScope = rememberCoroutineScope()

            fun verifyDate(
                date: LocalDate,
                time: LocalTime
            ): Boolean {
                val selectedDateTime = LocalDateTime.of(date, time)

                return selectedDateTime.isAfter(LocalDateTime.now())
            }

            LaunchedEffect(taskTitle.text) {
                if (taskTitle.text.isNotEmpty()) {
                    hasUserTyped = true
                }
            }

            val isError = taskTitle.text.isEmpty() && hasUserTyped
            val canSave = taskTitle.text.isNotEmpty()

            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextField(
                        modifier = Modifier.fillMaxWidth(),
                        state = taskTitle,
                        isError = isError,
                        label = { Text(stringResource(R.string.task_title_input_hint)) },
                        supportingText = {
                            if (isError) {
                                Text(
                                    text = stringResource(R.string.required_input_error),
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else {
                                Text(stringResource(R.string.required_input))
                            }
                        }
                    )

                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        state = taskDescription,
                        label = { Text(stringResource(R.string.task_description_input_hint)) },
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (selectedDate != null) {
                            InputChip(
                                selected = true,
                                onClick = { showDatePicker = true },
                                label = { Text(formatTaskDateTime(selectedDate, null)) },
                                trailingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_close),
                                        contentDescription = stringResource(R.string.remove_date),
                                        modifier = Modifier
                                            .size(InputChipDefaults.IconSize)
                                            .clickable { selectedDate = null }
                                    )
                                }
                            )
                        } else {
                            IconButton(
                                onClick = { showDatePicker = true }
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_calendar),
                                    contentDescription = stringResource(R.string.content_desc_date)
                                )
                            }
                        }

                        if (selectedTime != null) {
                            InputChip(
                                selected = true,
                                onClick = { showTimePicker = true },
                                label = { Text(formatTaskDateTime(null, selectedTime)) },
                                trailingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_close),
                                        contentDescription = stringResource(R.string.remove_time),
                                        modifier = Modifier
                                            .size(InputChipDefaults.IconSize)
                                            .clickable { selectedTime = null }
                                    )
                                },
                                modifier = Modifier.padding(start = 5.dp)
                            )
                        } else {
                            IconButton(
                                onClick = { showTimePicker = true }
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_clock),
                                    contentDescription = stringResource(R.string.content_desc_time)
                                )
                            }
                        }

                        Spacer(Modifier.weight(1f))

                        FilledTonalButton(
                            enabled = canSave,
                            onClick = {
                                val dataStore = AppDataStore(context)

                                coroutineScope.launch {
                                    if (selectedTime != null && selectedDate == null) {
                                        selectedDate = LocalDate.now()
                                    } else if (selectedTime == null && selectedDate != null) {
                                        val defaultAlarmTime = LocalTime.parse(dataStore.getDefaultAlarmTime().first())
                                        selectedTime = defaultAlarmTime
                                    }

                                    if (selectedTime != null && selectedDate != null) {
                                        if (!verifyDate(selectedDate!!, selectedTime!!)) {
                                            Toast.makeText(context, pastTimeErrorText, Toast.LENGTH_SHORT).show()
                                            return@launch
                                        }
                                    }

                                    val newTask = TaskEntity(
                                        title = taskTitle.text.toString().trim(),
                                        description = taskDescription.text.toString().trim(),
                                        date = selectedDate,
                                        time = selectedTime
                                    )

                                    viewModel.insertTask(newTask)

                                    if (selectedTime != null) {
                                        withContext(Dispatchers.IO) {
                                            val db = (context.applicationContext as App).database
                                            AlarmScheduler.rescheduleNext(context, db)
                                        }
                                    }

                                    showBottomSheet = false
                                }
                            }
                        ) {
                            Text(stringResource(R.string.save_button))
                        }
                    }
                }
            }

            if (showDatePicker) {
                TimeDatePicker.DatePicker(
                    onConfirm = { state ->
                        val selected = Instant
                            .ofEpochMilli(state.selectedDateMillis!!)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()

                        if (verifyDate(selected, selectedTime ?: LocalTime.MAX)) {
                            selectedDate = selected
                            showDatePicker = false
                        } else {
                            Toast.makeText(context, pastTimeErrorText, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onDismiss = { showDatePicker = false },
                    initialDate = selectedDate
                )
            }

            if (showTimePicker) {
                TimeDatePicker.TimePicker(
                    onConfirm = { state ->
                        val selected = LocalTime.of(state.hour, state.minute)

                        if (verifyDate(selectedDate ?: LocalDate.now(), selected)) {
                            selectedTime = selected
                            showTimePicker = false
                        } else {
                            Toast.makeText(context, pastTimeErrorText, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onDismiss = { showTimePicker = false },
                    initialTime = selectedTime
                )
            }
        }
    }

    KonfettiView(
        state = konfettiState,
        modifier = Modifier.fillMaxSize()
    )
}