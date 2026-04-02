package com.donewhen.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.donewhen.data.TodoEntity

@Composable
fun TaskDetails(selectedTask: TodoEntity?) {
    if (selectedTask == null) {
        Text("Select any task to see details")
        return
    }
    Column {
        Text(selectedTask.text)
        Text("Notes")
        Text("Dates completed")
    }
}