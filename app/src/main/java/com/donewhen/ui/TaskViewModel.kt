package com.donewhen.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.donewhen.data.CategoryEntity
import com.donewhen.data.DatesHolder
import com.donewhen.data.TaskEntity
import com.donewhen.data.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TaskRepository(application)

    private val coroutineScope = CoroutineScope(Job())

    private var selectedTask = MutableStateFlow<String?>(null)

    val selectedTaskState: StateFlow<TaskEntity?> = selectedTask.flatMapLatest { taskId: String? ->
        if (taskId == null) flowOf(null) else repository.getTask(taskId)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = null
    )

    val tasksState: StateFlow<List<TaskEntity>> = repository.getTasks().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = emptyList()
    )

    val categoriesState: StateFlow<List<CategoryEntity>> = repository.getCategories().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = emptyList()
    )

    fun getTask(id: String): StateFlow<TaskEntity> {
        return repository.getTask(id).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(),
            initialValue = TaskEntity("", "", "", DatesHolder(emptyList()))
        )
    }

    fun addTask(task: String) {
        coroutineScope.launch {
            repository.addNewTask(task, "uncategorized")
        }
    }

    fun editTask(task: TaskEntity, oldCategoryId: String? = null, newCategoryId: String? = null) {
        coroutineScope.launch {
            repository.editTask(task, oldCategoryId, newCategoryId)
        }
    }

    fun setSelectedTask(selectedTaskId: String?) {
        selectedTask.value = selectedTaskId
    }

    fun updateTaskOrder(categoryid: String, taskIds: List<String>) {
        coroutineScope.launch {
            repository.updateTasksInCategory(categoryid, taskIds)
        }
    }

    fun addDate(id: String, date: LocalDate) {
        coroutineScope.launch {
            repository.addDate(id, date)
        }
    }

    companion object {
        fun provideFactory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return TaskViewModel(application) as T
                }
            }
    }
}