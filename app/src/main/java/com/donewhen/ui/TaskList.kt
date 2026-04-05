package com.donewhen.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.donewhen.DraggableLazyList
import com.donewhen.data.TaskEntity

@Composable
fun TaskList(
    viewModel: TaskViewModel,
    useTwoColumnDisplay: Boolean,
    setSelectedTask: (TaskEntity?) -> Unit = {}
) {
    val categories = viewModel.categoriesState.collectAsStateWithLifecycle().value
    if (categories.isEmpty()) {
        return
    }
    val allTasks = viewModel.tasksState.collectAsStateWithLifecycle().value
    val category = categories[0]

    DraggableLazyList(
        category.tasks.taskIds,
        { list ->
            viewModel.updateTaskOrder(category.id, list)
        }) { taskId ->
        allTasks.find { it.id == taskId }?.let { task ->
            TaskCard(task, viewModel, useTwoColumnDisplay, setSelectedTask)
        }
    }
}