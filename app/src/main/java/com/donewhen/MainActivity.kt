package com.donewhen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import com.donewhen.data.TaskEntity
import com.donewhen.ui.NewTaskDialog
import com.donewhen.ui.TaskDetails
import com.donewhen.ui.TaskList
import com.donewhen.ui.TaskViewModel
import com.donewhen.ui.theme.DonewhenTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val viewModel: TaskViewModel by viewModels()

        enableEdgeToEdge()
        setContent {
            DonewhenTheme {
                AppScreen(viewModel)
            }
        }
    }
}

@Composable
fun AppScreen(viewModel: TaskViewModel) {
    var showNewTaskDialog by remember { mutableStateOf(false) }
    val windowSizeClass =
        currentWindowAdaptiveInfo(supportLargeAndXLargeWidth = true).windowSizeClass
    val useTwoColumnDisplay =
        windowSizeClass.isWidthAtLeastBreakpoint(
            WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND
        )

    var selectedTask: String? by rememberSaveable { mutableStateOf(null) }
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 10.dp),
        // TODO move outside of scaffold so it shows in the task list
        // right now it's on the details page which is less intuitive
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    showNewTaskDialog = true
                },
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp),

                ) {
                Icon(Icons.Filled.Add, "Floating action button.")
            }
        }) { innerPadding ->
        if (showNewTaskDialog) {
            NewTaskDialog(viewModel, { showNewTaskDialog = false }, {
                showNewTaskDialog = false
            })
        }
        if (useTwoColumnDisplay) {
            Row(Modifier.padding(top = 10.dp)) {
                Column(Modifier.weight(2f)) {
                    TaskList(viewModel, useTwoColumnDisplay, { selectedTask = it })
                }
                Column(Modifier.weight(1f)) {
                    val taskDetails: TaskEntity? =
                        selectedTask?.let {
                            viewModel.getTask(it)
                                .collectAsStateWithLifecycle().value
                        }
                    TaskDetails(
                        taskDetails,
                        viewModel
                    )
                }
            }
        } else {
            TaskList(viewModel, useTwoColumnDisplay)
        }
    }
}