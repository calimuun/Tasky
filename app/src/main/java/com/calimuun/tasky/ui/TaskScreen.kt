package com.calimuun.tasky.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.calimuun.tasky.App
import com.calimuun.tasky.R
import com.calimuun.tasky.database.TaskEntity
import com.calimuun.tasky.database.TaskRepository
import com.calimuun.tasky.ui.utils.formatTaskDateTime
import com.calimuun.tasky.utils.AlarmScheduler
import com.calimuun.tasky.viewmodel.TaskViewModel
import com.calimuun.tasky.viewmodel.TaskViewModelFactory
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.compose.rememberKonfettiState
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.emitter.Emitter
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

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
            AddTaskRoutineBottomSheet(
                onDismiss = { showBottomSheet = false },
                viewModel = viewModel
            )
        }
    }

    KonfettiView(
        state = konfettiState,
        modifier = Modifier.fillMaxSize()
    )
}