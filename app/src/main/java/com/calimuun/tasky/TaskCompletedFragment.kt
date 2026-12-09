package com.calimuun.tasky

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import com.calimuun.tasky.ui.TaskCompletedScreen
import com.calimuun.tasky.ui.utils.TaskyTheme
import com.google.android.material.transition.MaterialSharedAxis

/*
* This defines the fragment "Completed Tasks" logic
* Layout: ui/TaskCompletedScreen.kt
* */
class TaskCompletedFragment : Fragment() {

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		enterTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)
		returnTransition = MaterialSharedAxis(MaterialSharedAxis.X, false)
	}

	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
		return ComposeView(requireContext()).apply {
			setContent {
				TaskyTheme {
					TaskCompletedScreen()
				}
			}
		}
	}
}