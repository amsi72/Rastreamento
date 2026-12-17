package com.rastreamento.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rastreamento.data.PackageEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: PackageListViewModel = viewModel()) {
    val packages by vm.packages.collectAsState()
    var showAdd by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Rastreamento") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) { Text("+") }
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize()) {
            items(packages, key = { it.id }) { pkg ->
                PackageRow(pkg, onRefresh = { vm.refreshFromMercadoLivre(pkg) }, onDelete = { vm.remove(pkg) })
            }
        }
    }

    if (showAdd) {
        AddPackageDialog(
            onDismiss = { showAdd = false },
            onConfirm = { code, carrier, desc ->
                vm.add(code, carrier, desc); showAdd = false
            }
        )
    }
}

@Composable
private fun PackageRow(pkg: PackageEntity, onRefresh: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.padding(8.dp).fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(pkg.code, style = MaterialTheme.typography.titleMedium)
            Text("${pkg.carrier} — ${pkg.status}")
            Text(pkg.description, style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onRefresh) { Text("Atualizar ML") }
                TextButton(onClick = onDelete) { Text("Remover") }
            }
        }
    }
}