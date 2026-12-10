package com.calimuun.tasky

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.ui.platform.ComposeView
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.calimuun.tasky.database.TaskEntity
import com.calimuun.tasky.database.TaskRepository
import com.calimuun.tasky.databinding.NewTaskLayoutBinding
import com.calimuun.tasky.ui.TaskScreen
import com.calimuun.tasky.ui.utils.TaskyTheme
import com.calimuun.tasky.utils.AlarmScheduler
import com.calimuun.tasky.utils.AppDataStore
import com.calimuun.tasky.utils.Pickers
import com.calimuun.tasky.viewmodel.TaskViewModel
import com.calimuun.tasky.viewmodel.TaskViewModelFactory
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.transition.MaterialSharedAxis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/*
* This defines the fragment "Tasks" logic
* Layout: ui/TaskScreen.kt
* */
class TaskFragment : Fragment() {
	private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM")
	private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

	// creates the ViewModel
	// "by lazy" means that the ViewModel will be created only when it is needed (when the constant is called for the first time)
	// by -> delegate the initialization for something
	// lazy -> initialization method that is only called the first time the constant is called
	private val viewModel: TaskViewModel by lazy {
		val app = requireActivity().application as App
		val repository = TaskRepository(app.database, app.database.taskDao(), app.database.taskCompletedDao())
		val factory = TaskViewModelFactory(app.database.taskDao(), repository)

		ViewModelProvider(this, factory)[TaskViewModel::class.java]
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		exitTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)
		reenterTransition = MaterialSharedAxis(MaterialSharedAxis.X, false)
	}

	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
		return ComposeView(requireContext()).apply {
			setContent {
				TaskyTheme {
					TaskScreen(
						onClick = { task ->
							parentFragmentManager.beginTransaction()
								.setReorderingAllowed(true)
								.replace(
									R.id.fragment_container,
									EditTaskFragment.newInstance(
										"task",
										task.id,
										task.title,
										task.description,
										task.date?.toString(),
										task.time?.toString()
									)
								)
								.addToBackStack(null)
								.commit()
						}
					)
				}
			}
		}
	}

	fun onViewCreated() {
		val dataStore = AppDataStore(requireContext())
		val bottomSheet = BottomSheetDialog(requireContext())
		val menuBinding = NewTaskLayoutBinding.inflate(layoutInflater)
		bottomSheet.setContentView(menuBinding.root)

		var newTaskDate: LocalDate? = null
		var newTaskTime: LocalTime? = null

		menuBinding.taskTitleInput.doOnTextChanged { _, _, _, _ ->
			if (menuBinding.taskTitleInput.text.isNullOrEmpty()) {
				menuBinding.taskTitleInputLayout.error = getString(R.string.required_input_error)
				menuBinding.saveButton.isEnabled = false
			} else {
				menuBinding.taskTitleInputLayout.error = null
				menuBinding.saveButton.isEnabled = true
			}
		}

		menuBinding.dateButton.setOnClickListener {
			Pickers.showDatePicker(this) { date ->
				menuBinding.dateChip.text = date.format(dateFormatter)
				menuBinding.dateChip.visibility = View.VISIBLE
				newTaskDate = date
			}
		}

		menuBinding.timeButton.setOnClickListener {
			Pickers.showTimePicker(this) { time ->
				val now = LocalDateTime.now()
				val selectedDateTime = LocalDateTime.of(newTaskDate ?: LocalDate.now(), time)

				if (selectedDateTime.isAfter(now)) {
					menuBinding.timeChip.text = time.format(timeFormatter)
					menuBinding.timeChip.visibility = View.VISIBLE
					newTaskTime = time
				} else {
					Toast.makeText(context, getString(R.string.time_past_error), Toast.LENGTH_SHORT).show()
				}
			}
		}

		menuBinding.dateChip.setOnCloseIconClickListener {
			menuBinding.dateChip.visibility = View.GONE
			newTaskDate = null
		}

		menuBinding.timeChip.setOnCloseIconClickListener {
			menuBinding.timeChip.visibility = View.GONE
			newTaskTime = null
		}

		menuBinding.saveButton.setOnClickListener {
			if (menuBinding.taskTitleInput.text.isNullOrEmpty()) {
				menuBinding.taskTitleInputLayout.error = getString(R.string.required_input_error)
				menuBinding.saveButton.isEnabled = false
				return@setOnClickListener
			}

			val title = menuBinding.taskTitleInput.text.toString().trim()

			val description = menuBinding.taskDescriptionInput.text.toString().trim()

			lifecycleScope.launch {
				if (newTaskTime != null && newTaskDate == null) {
					newTaskDate = LocalDate.now()
				} else if(newTaskDate != null && newTaskTime == null) {
					val defaultAlarmTime = LocalTime.parse(dataStore.getDefaultAlarmTime().first())

					if (LocalDateTime.of(LocalDate.now(), defaultAlarmTime).isBefore(LocalDateTime.now())) {
						Toast.makeText(requireContext(), getString(R.string.time_past_error), Toast.LENGTH_SHORT).show()
						return@launch
					}

					newTaskTime = defaultAlarmTime
				}

				val newTask = TaskEntity(
					title = title,
					description = description,
					date = newTaskDate,
					time = newTaskTime
				)

				viewModel.insertTask(newTask)

				if (newTaskDate != null) {
					lifecycleScope.launch(Dispatchers.IO) {
						val db = (requireActivity().application as App).database
						AlarmScheduler.rescheduleNext(requireContext(), db)
					}
				}

				bottomSheet.dismiss()
			}
		}

		bottomSheet.show()
	}
}