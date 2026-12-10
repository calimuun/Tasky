package com.calimuun.tasky

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import com.calimuun.tasky.ui.RoutineScreen
import com.calimuun.tasky.ui.utils.TaskyTheme
import com.google.android.material.transition.MaterialSharedAxis

/*
* This defines the fragment "Routines" logic
* Layout: ui/RoutineScreen.kt
* */
class RoutineFragment : Fragment() {
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		exitTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)
		reenterTransition = MaterialSharedAxis(MaterialSharedAxis.X, false)
	}


	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
		return ComposeView(requireContext()).apply {
			setContent {
				TaskyTheme {
					RoutineScreen(
						onClick = { routine ->
							parentFragmentManager.beginTransaction()
								.setReorderingAllowed(true)
								.replace(
									R.id.fragment_container,
									EditTaskFragment.newInstance(
										"routine",
										routine.id,
										routine.title,
										routine.description,
										routine.date.toString(),
										routine.time.toString()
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