package com.calimuun.tasky

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import com.calimuun.tasky.ui.TaskScreen
import com.calimuun.tasky.ui.utils.TaskyTheme
import com.google.android.material.transition.MaterialSharedAxis

/*
* This defines the fragment "Tasks" logic
* Layout: ui/TaskScreen.kt
* */
class TaskFragment : Fragment() {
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
}