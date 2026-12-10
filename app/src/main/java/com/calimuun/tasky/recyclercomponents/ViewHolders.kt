package com.calimuun.tasky.recyclercomponents

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.calimuun.tasky.database.RoutineEntity
import com.calimuun.tasky.database.TaskCompletedEntity
import com.calimuun.tasky.database.TaskEntity
import com.calimuun.tasky.databinding.TaskLayoutBinding
import com.google.android.material.color.MaterialColors
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import com.google.android.material.R as MaterialR

/*
* This is a RecyclerView component named "Adapter"
* An Adapter is responsible for providing data to the RecyclerView and creating views for the items
* And after creating views for the items, the Adapter binds the data to the views via an ViewHolder
* */
class ViewHolders(private val binding: TaskLayoutBinding): RecyclerView.ViewHolder(binding.root) {

	private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
	private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

	fun bindRoutine(routine: RoutineEntity, onCheckedChange: (RoutineEntity) -> Unit, onClick: (RoutineEntity) -> Unit) {
		var dateText = ""
		binding.itemName.text = routine.title

		if (!routine.description.isNullOrBlank()) {
			binding.itemDescription.text = routine.description
		} else {
			binding.itemDescription.visibility = View.GONE
		}

		dateText += routine.date.format(dateFormatter)

		dateText += " " + routine.time.format(timeFormatter)
		dateText = dateText.trim()

		binding.itemDate.text = dateText

		val now = LocalDate.now()
		val isNow = routine.date.isEqual(now)

		binding.radioButton.setOnCheckedChangeListener(null)

		binding.radioButton.isEnabled = isNow || routine.date.isBefore(now)

		binding.radioButton.setOnCheckedChangeListener { _, isChecked ->
			if (isChecked && isNow) {
				binding.radioButton.isChecked = false
				onCheckedChange(routine)
			}
		}

		binding.root.setOnClickListener {
			onClick(routine)
		}
	}
}