package com.rastreamento.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AddPackageDialog(onDismiss: () -> Unit, onConfirm: (String, String, String) -> Unit) {
    var code by remember { mutableStateOf("") }
    var carrier by remember { mutableStateOf("Mercado Livre") }
    var desc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Novo pacote") },
        text = {
            Column {
                OutlinedTextField(code, { code = it }, label = { Text("Código de rastreio") })
                OutlinedTextField(carrier, { carrier = it }, label = { Text("Transportadora") })
                OutlinedTextField(desc, { desc = it }, label = { Text("Descrição") })
            }
        },
        confirmButton = {
            TextButton(onClick = { if (code.isNotBlank()) onConfirm(code, carrier, desc) }) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}