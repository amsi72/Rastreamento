package com.rastreamento.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rastreamento.data.PackageEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackageDetailScreen(
    pkg: PackageEntity,
    vm: PackageListViewModel,
    onBack: () -> Unit
) {
    val events by vm.observeEvents(pkg.id).collectAsState(initial = emptyList())
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(pkg.description.ifBlank { pkg.code }) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Voltar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Código: ${pkg.code}", style = MaterialTheme.typography.bodyLarge)
            if (!pkg.shipmentId.isNullOrBlank()) {
                Text("Shipment ID: ${pkg.shipmentId}", style = MaterialTheme.typography.bodyMedium)
            }
            Text("Transportadora: ${pkg.carrier}", style = MaterialTheme.typography.bodyMedium)
            Text("Status atual: ${pkg.lastStatus}", style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { vm.refreshPackage(pkg) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Atualizar status")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Histórico de eventos", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            if (events.isEmpty()) {
                Text("Nenhum evento registrado.", style = MaterialTheme.typography.bodySmall)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(events, key = { it.id }) { event ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(event.status, style = MaterialTheme.typography.titleSmall)
                                Text(event.description, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    dateFormat.format(Date(event.timestamp)),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
