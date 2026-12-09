package com.calimuun.tasky.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.calimuun.tasky.App
import com.calimuun.tasky.R
import com.calimuun.tasky.database.TaskCompletedEntity
import com.calimuun.tasky.database.TaskRepository
import com.calimuun.tasky.viewmodel.TaskCompletedViewModel
import com.calimuun.tasky.viewmodel.TaskCompletedViewModelFactory
import java.time.format.DateTimeFormatter

@Composable
fun TaskCompletedScreen(
    viewModel: TaskCompletedViewModel = run {
        val db = (LocalContext.current.applicationContext as App).database
        val repository = TaskRepository(db, db.taskDao(), db.taskCompletedDao())
        viewModel(
            factory = TaskCompletedViewModelFactory(
                db.taskCompletedDao(),
                repository
            )
        )
    }
) {
    val completedTasks by viewModel.allCompletedTasks.collectAsState()

    if (completedTasks.isEmpty()) {
        EmptyWarning(
            text = stringResource(R.string.no_completed_tasks)
        )
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                items = completedTasks,
                key = { it.id }
            ) { task ->
                val dateText = remember(task.date, task.time) {
                    formatTaskDateTime(task)
                }

                TaskRoutineCard(
                    title = task.title,
                    description = task.description,
                    date = dateText,
                    isChecked = true,
                    onClick = {},
                    onCheckedChange = {
                        viewModel.uncompleteTask(task)
                    }
                )
            }
        }
    }
}

fun formatTaskDateTime(task: TaskCompletedEntity): String {
    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    var dateText = ""
    if (task.date != null) {
        dateText += task.date.format(dateFormatter)
    }
    if (task.time != null) {
        dateText += " " + task.time.format(timeFormatter)
        dateText = dateText.trim()
    }
    return dateText
}