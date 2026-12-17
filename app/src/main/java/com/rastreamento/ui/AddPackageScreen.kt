package com.rastreamento.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rastreamento.data.CarrierIds
import com.rastreamento.data.CarrierInfo
import com.rastreamento.data.allCarriers
import com.rastreamento.data.isInternational
import java.text.Normalizer
import java.util.Locale

private val ACCENT_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")
private val CARRIER_GROUPS = listOf("Todas", "Principais", "Web", "SSW", "Carriers")

private fun normalizeSearchText(value: String): String {
    val decomposed = Normalizer.normalize(value, Normalizer.Form.NFD)
    return ACCENT_REGEX.replace(decomposed, "").lowercase(Locale.ROOT)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPackageScreen(
    onSave: (code: String, shipmentId: String?, description: String, carrier: String) -> Unit,
    onBack: () -> Unit
) {
    val carriers = remember { allCarriers() }
    val defaultCarrier = remember(carriers) {
        carriers.firstOrNull { it.id == CarrierIds.CORREIOS }
            ?: CarrierInfo(id = CarrierIds.CORREIOS, nome = "Correios", grupo = "Principais")
    }

    var code by remember { mutableStateOf("") }
    var shipmentId by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCarrier by remember { mutableStateOf(defaultCarrier) }
    var showCarrierDialog by remember { mutableStateOf(false) }
    var codeError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nova encomenda") },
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
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = code,
                onValueChange = {
                    code = it
                    if (codeError && it.isNotBlank()) codeError = false
                },
                label = { Text("Código de rastreio *") },
                isError = codeError,
                supportingText = if (codeError) {
                    { Text("Informe o código de rastreio.") }
                } else {
                    null
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = shipmentId,
                onValueChange = { shipmentId = it },
                label = { Text("Shipment ID (Mercado Livre - opcional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descrição (opcional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showCarrierDialog = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Transportadora",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = selectedCarrier.nome,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedCarrier.grupo,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isInternational(selectedCarrier.id)) {
                                InternationalBadge()
                            }
                        }
                    }
                    TextButton(onClick = { showCarrierDialog = true }) {
                        Text("Alterar")
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val trimmedCode = code.trim()
                    if (trimmedCode.isEmpty()) {
                        codeError = true
                    } else {
                        onSave(
                            trimmedCode,
                            shipmentId.trim().takeIf { it.isNotEmpty() },
                            description.trim(),
                            selectedCarrier.nome
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Salvar")
            }

            Text(
                text = "* Campo obrigatório",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }

    if (showCarrierDialog) {
        CarrierPickerDialog(
            carriers = carriers,
            onSelect = { carrier ->
                selectedCarrier = carrier
                showCarrierDialog = false
            },
            onDismiss = { showCarrierDialog = false }
        )
    }
}

@Composable
private fun InternationalBadge() {
    Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shape = MaterialTheme.shapes.extraSmall
    ) {
        Text(
            text = "Internacional",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun CarrierPickerDialog(
    carriers: List<CarrierInfo>,
    onSelect: (CarrierInfo) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf("Todas") }

    val indexedCarriers = remember(carriers) {
        carriers.map { carrier ->
            Triple(
                carrier,
                normalizeSearchText(carrier.nome),
                normalizeSearchText(carrier.grupo)
            )
        }
    }

    val filteredCarriers = remember(indexedCarriers, searchQuery, selectedGroup) {
        val normalizedQuery = normalizeSearchText(searchQuery.trim())
        indexedCarriers.mapNotNull { (carrier, normalizedName, normalizedGroup) ->
            val matchesGroup = selectedGroup == "Todas" || carrier.grupo == selectedGroup
            val matchesQuery = normalizedQuery.isEmpty() ||
                normalizedName.contains(normalizedQuery) ||
                normalizedGroup.contains(normalizedQuery)
            if (matchesGroup && matchesQuery) carrier else null
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Selecionar transportadora") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Buscar por nome ou grupo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(CARRIER_GROUPS) { group ->
                        FilterChip(
                            selected = selectedGroup == group,
                            onClick = { selectedGroup = group },
                            label = { Text(group) }
                        )
                    }
                }

                Text(
                    text = "${filteredCarriers.size} transportadora(s)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (filteredCarriers.isEmpty()) {
                    Text(
                        text = "Nenhuma transportadora encontrada.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp)
                    ) {
                        itemsIndexed(
                            items = filteredCarriers,
                            key = { index, item -> "${index}_${item.id}_${item.grupo}" }
                        ) { _, carrier ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelect(carrier) }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = carrier.nome,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = carrier.grupo,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (isInternational(carrier.id)) {
                                        InternationalBadge()
                                    }
                                }
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
            }
        }
    )
}
