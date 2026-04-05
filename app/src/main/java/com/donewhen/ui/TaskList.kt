package com.donewhen.ui

import androidx.compose.runtime.Composable
import com.donewhen.DraggableLazyList
import com.donewhen.data.TaskEntity

@Composable
fun TaskList(
    viewModel: TaskViewModel,
    useTwoColumnDisplay: Boolean,
    setSelectedTask: (TaskEntity?) -> Unit = {}
) {
    DraggableLazyList(viewModel, useTwoColumnDisplay, setSelectedTask)
}