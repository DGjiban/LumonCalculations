package lumon.com.lumoncalculations

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LastCalcsScreen(navController: NavController, appViewModel: AppViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = { navController.popBackStack() }) {
                Text("◀ Back")
            }
        }

        Text("Last Calculations", style = MaterialTheme.typography.titleMedium)

        if (appViewModel.history.isEmpty()) {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Text("No calculations yet.", Modifier.padding(16.dp))
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(appViewModel.history, key = { it.timestamp }) { rec ->
                    val id = rec.timestamp
                    var showConfirm by remember { mutableStateOf(false) }

                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { value ->
                            if (value == SwipeToDismissBoxValue.EndToStart ||
                                value == SwipeToDismissBoxValue.StartToEnd
                            ) {
                                // open dialog; don't auto-dismiss
                                showConfirm = true
                                false
                            } else {
                                false
                            }
                        }
                    )

                    // Confirmation dialog (used by swipe or the Delete button)
                    if (showConfirm) {
                        AlertDialog(
                            onDismissRequest = { showConfirm = false },
                            title = { Text("Delete entry?") },
                            text = { Text("This action cannot be undone.") },
                            confirmButton = {
                                TextButton(onClick = {
                                    appViewModel.history.removeAll { it.timestamp == id }
                                    showConfirm = false
                                }) { Text("Delete") }
                            },
                            dismissButton = {
                                TextButton(onClick = { showConfirm = false }) { Text("Cancel") }
                            }
                        )
                    }

                    SwipeToDismissBox(
                        state = dismissState,
                        enableDismissFromStartToEnd = true,
                        enableDismissFromEndToStart = true,
                        backgroundContent = {
                            val deleting =
                                dismissState.currentValue == SwipeToDismissBoxValue.StartToEnd ||
                                        dismissState.currentValue == SwipeToDismissBoxValue.EndToStart

                            val bgColor =
                                if (deleting) MaterialTheme.colorScheme.errorContainer
                                else MaterialTheme.colorScheme.surfaceVariant

                            val textColor =
                                if (deleting) MaterialTheme.colorScheme.onErrorContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .background(bgColor)
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Delete", color = textColor)
                            }
                        },
                        content = {
                            ElevatedCard(Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(rec.type, style = MaterialTheme.typography.bodyMedium)
                                        // Optional button to open the same confirmation dialog
                                        TextButton(onClick = { showConfirm = true }) {
                                            Text("Delete")
                                        }
                                    }
                                    Text("Inputs: ${rec.inputs.joinToString { "%.2f".format(it) }}")
                                    Text("Result: ${"%.2f".format(rec.result)}")
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
