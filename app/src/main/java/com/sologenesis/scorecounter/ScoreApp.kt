@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.sologenesis.scorecounter

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow

@Composable
fun ScoreApp(vm: ScoreViewModel) {
    val state by vm.state.collectAsState()

    var name by remember { mutableStateOf(TextFieldValue("")) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Score Counter") },
                actions = {
                    TextButton(onClick = { vm.resetScores() }) { Text("Reset") }
                    TextButton(onClick = { vm.clearAll() }) { Text("Clear") }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Row {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Player name") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        vm.addPlayer(name.text)
                        name = TextFieldValue("")
                    },
                    modifier = Modifier.height(56.dp)
                ) { Text("Add") }
            }

            Spacer(Modifier.height(16.dp))

            if (state.players.isEmpty()) {
                Text("No players yet. Add someone above.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.players, key = { it.id }) { p ->
                        PlayerRow(
                            player = p,
                            onIncBy = { by -> vm.inc(p.id, by) },
                            onDecBy = { by -> vm.dec(p.id, by) },
                            onRemove = { vm.remove(p.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerRow(
    player: Player,
    onIncBy: (Int) -> Unit,
    onDecBy: (Int) -> Unit,
    onRemove: () -> Unit
) {
    var deltaText by remember { mutableStateOf("1") }
    val focus = LocalFocusManager.current

    fun sanitize(input: String) = input.filter(Char::isDigit).take(6)
    fun parseDelta(): Int? = deltaText.toIntOrNull()?.takeIf { it > 0 }

    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    player.name,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(12.dp))
                Text("Score: ${player.score}", style = MaterialTheme.typography.titleMedium)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = deltaText,
                    onValueChange = { deltaText = sanitize(it) },
                    label = { Text("Step") },
                    placeholder = { Text("1") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.width(92.dp)
                )

                Spacer(Modifier.width(8.dp))

                OutlinedButton(
                    onClick = {
                        parseDelta()?.let { v ->
                            onDecBy(v)
                            deltaText = ""
                            focus.clearFocus()
                        }
                    },
                    modifier = Modifier.widthIn(min = 72.dp, max = 120.dp)
                ) {
                    Text("−${deltaText.ifBlank { " " }}", maxLines = 1, softWrap = false)
                }

                Spacer(Modifier.width(8.dp))

                OutlinedButton(
                    onClick = {
                        parseDelta()?.let { v ->
                            onIncBy(v)
                            deltaText = ""
                            focus.clearFocus()
                        }
                    },
                    modifier = Modifier.widthIn(min = 72.dp, max = 120.dp)
                ) {
                    Text("+${deltaText.ifBlank { " " }}", maxLines = 1, softWrap = false)
                }

                Spacer(Modifier.weight(1f))
                TextButton(onClick = onRemove) { Text("Delete") }
            }
        }
    }
}