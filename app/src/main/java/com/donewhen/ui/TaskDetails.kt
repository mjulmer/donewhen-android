package com.donewhen.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.donewhen.data.TaskEntity
import com.donewhen.util.userReadableDateFormatter

@Composable
fun TaskDetails(selectedTask: TaskEntity?) {
    if (selectedTask == null) {
        Text("Select any task to see details")
        return
    }
    Column {
        Text(
            selectedTask.text,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 15.dp, bottom = 15.dp)
        )
        Text("Notes", style = MaterialTheme.typography.titleLarge)
        Text(
            "Dates completed",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 15.dp)
        )
        // TODO ensure these stay sorted in reverse chron
        // in the list in the DB (incl. ones added out of
        // chron), and fix the date displayed in the main
        // list to be the first
        LazyColumn() {
            items(selectedTask.datescompleted.dates) { date ->
                Text(userReadableDateFormatter(date))
            }
        }
    }
}