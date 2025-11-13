package com.example.benjamin_co_op_demo_2.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.benjamin_co_op_demo_2.data.ParkAsset

@Composable
fun ParksSearchScreen(vm: ParksViewModel) {
    val state = vm.uiState

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Winnipeg Parks Search", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        // Search row
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = state.query,
                onValueChange = vm::onQueryChange,
                label = { Text("Park name contains…") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { vm.search() })
            )
            Button(onClick = { vm.search() }) { Text("Search") }
        }
        Spacer(Modifier.height(12.dp))

        // Show a spinner while loading.
        if (state.loading) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        // Show any error message.
        state.error?.let { err ->
            Text("Error: $err", color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
        }

        // Show the table of results below.
        ParksTable(state.results)
    }
}

// Horizontal and vertical scrolling let the user view all columns and rows.
@Composable
private fun ParksTable(items: List<ParkAsset>) {
    val hScroll = rememberScrollState()
    val vScroll = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .horizontalScroll(hScroll)
            .verticalScroll(vScroll)
    ) {
        // Header row.
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            HeaderCell("Park Name", 240)
            HeaderCell("Asset Class", 160)
        }
        HorizontalDivider()

        // Data rows.
        items.forEach { asset ->
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                BodyCell(asset.parkName ?: "—", 240)
                BodyCell(asset.assetClass ?: "—", 160)
            }
            HorizontalDivider()
        }

        // Friendly hint before the first search.
        if (items.isEmpty()) {
            Text(
                "No results yet. Try searching for: 'St Vital', 'Kildonan', 'Assiniboine'…",
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

// Header cell: bold text with a fixed width to line up columns.
@Composable
private fun HeaderCell(text: String, widthDp: Int) {
    Text(
        text = text,
        modifier = Modifier.padding(end = 12.dp).width(widthDp.dp),
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
    )
}

// Regular cell: normal text with a fixed width.
@Composable
private fun BodyCell(text: String, widthDp: Int) {
    Text(
        text = text,
        modifier = Modifier.padding(end = 12.dp).width(widthDp.dp),
        style = MaterialTheme.typography.bodyMedium
    )
}
