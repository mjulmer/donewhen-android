package com.todone.ui


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.todone.data.CategoryEntity
import com.todone.data.TodoEntity
import com.todone.data.TodoRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class TodoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TodoRepository(application)

    private val coroutineScope = CoroutineScope(Job())

    val tasksState: StateFlow<List<TodoEntity>> = repository.getTodos().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = emptyList()
    )

    val categoriesState: StateFlow<List<CategoryEntity>> = repository.getCategories().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = emptyList()
    )

    fun addTodo(todo: String) {
        coroutineScope.launch {
            repository.addNewTodo(todo, "uncategorized")
        }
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
                    return TodoViewModel(application) as T
                }
            }
    }
}