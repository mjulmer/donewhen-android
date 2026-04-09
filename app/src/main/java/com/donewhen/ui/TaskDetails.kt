package com.donewhen.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.donewhen.data.DatesHolder
import com.donewhen.data.TaskEntity
import com.donewhen.util.userReadableDateFormatter

@Composable
fun TaskDetails(viewModel: TaskViewModel) {
    var showEditMode by remember { mutableStateOf(false) }
    var selectedTask = viewModel.selectedTaskState.collectAsStateWithLifecycle()?.value

    if (selectedTask == null) {
        Text("Select any task to see details")
        return
    }
    // TODO this thing needs a scroll container for if the dates or notes get long
    if (showEditMode) {
        TaskDetailsEdit(selectedTask, viewModel, { showEditMode = false })
    } else {
        TaskDetailsShow(selectedTask, { showEditMode = true })
    }
}

@Composable
fun TaskDetailsShow(selectedTask: TaskEntity, enableEditMode: () -> Unit) {
    Column {
        Row {
            Column(modifier = Modifier.fillMaxWidth(0.7f)) {
                Text(
                    selectedTask.text,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(top = 15.dp, bottom = 15.dp)
                )
            }
            IconButton(enableEditMode) {
                Icon(Icons.Filled.Edit, "Edit task")
            }
        }
        Text("Notes", style = MaterialTheme.typography.titleLarge)
        Text(selectedTask.notes)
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

@Composable
fun TaskDetailsEdit(
    selectedTask: TaskEntity,
    viewModel: TaskViewModel,
    disableEditMode: () -> Unit
) {
    // These should be rememberSaveable but you'll have to make them parcelable
    var editedTask by remember { mutableStateOf(selectedTask.copy()) }
    var editedDatesList by remember { mutableStateOf(selectedTask.datescompleted.dates) }
    if (selectedTask == null) {
        Text("Select any task to see details")
        return
    }
    Column {
        TextField(
            label = { Text("Task name") },
            value = editedTask.text,
            onValueChange = { value -> editedTask = editedTask.copy(text = value) },
            textStyle = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 15.dp, bottom = 15.dp)
        )
        TextField(
            label = { Text("Notes", style = MaterialTheme.typography.titleLarge) },
            value = editedTask.notes,
            onValueChange = { value -> editedTask = editedTask.copy(notes = value) })
        Text(
            "Dates completed",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 15.dp)
        )

        // TODO add category picker

        // TODO add a "new date" button with date picker
        LazyColumn {
            itemsIndexed(editedDatesList) { index, date ->
                Row() {
                    Column(
                        Modifier
                            .fillMaxWidth(0.7f)
                    ) {
                        Text(
                            userReadableDateFormatter(date),
                        )
                    }
                    IconButton(
                        {
                            editedDatesList = editedDatesList.toMutableList()
                                .filterIndexed { filterIndex, item -> filterIndex != index }
                            editedTask =
                                editedTask.copy(datescompleted = DatesHolder(editedDatesList))
                        },
                        modifier = Modifier.align(Alignment.CenterVertically)
                    ) {
                        Icon(Icons.Filled.Delete, "Delete date")
                    }
                }
            }
        }

        Row() {
            FilledTonalButton(disableEditMode, Modifier.padding(end = 15.dp)) {
                Text("Cancel")
            }
            Button({
                viewModel.editTask(editedTask)
                disableEditMode()
            }) { Text("Save changes") }
        }
    }
}