package com.donewhen.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.donewhen.data.TaskEntity
import com.donewhen.util.userReadableDateFormatter
import java.time.LocalDate
import java.time.format.DateTimeFormatter


@Composable
fun TaskCard(
    item: TaskEntity,
    viewModel: TaskViewModel,
    useTwoColumnDisplay: Boolean
) {
    Card(
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp, draggedElevation = 4.dp
        ),
        onClick = { viewModel.setSelectedTask(item.id) },
    ) {
        Row(Modifier.fillMaxWidth(1.0f)) {
            // TODO: add a nice animation on click
            Checkbox(
                checked = false,
                onCheckedChange = { viewModel.addDate(item.id, LocalDate.now()) },
                Modifier.align(Alignment.CenterVertically)
            )
            Column(
                Modifier
                    .padding(start = 15.dp, end = 20.dp, top = 20.dp, bottom = 20.dp)
            ) {
                Text(
                    item.text,
                )
                if (!useTwoColumnDisplay && !item.datescompleted.dates.isEmpty()) {
                    Text(
                        item.datescompleted.dates.last().toString(),
                        Modifier.padding(top = 10.dp)
                    )
                }
            }
            if (useTwoColumnDisplay && !item.datescompleted.dates.isEmpty()) {
                Spacer(Modifier.weight(1f))
                Text(
                    userReadableDateFormatter(item.datescompleted.dates.last()),
                    Modifier
                        .align(Alignment.CenterVertically)
                        .padding(end = 15.dp)
                )
            }
            if (!useTwoColumnDisplay) {
                IconButton(
                    { println("show details") },
                    Modifier.align(Alignment.CenterVertically)
                ) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "See task details",
                    )
                }
            }
        }
    }
}

