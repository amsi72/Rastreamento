package com.rastreamento.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rastreamento.backup.BackupManager
import com.rastreamento.data.PackageEntity
import com.rastreamento.data.PackageEventEntity
import com.rastreamento.data.PackageRepository
import com.rastreamento.ml.MercadoLivreService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PackageListViewModel(
    private val repository: PackageRepository,
    private val mercadoLivreService: MercadoLivreService
) : ViewModel() {

    private val _packages = MutableStateFlow<List<PackageEntity>>(emptyList())
    val packages: StateFlow<List<PackageEntity>> = _packages.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observePackages().collect { list ->
                _packages.value = list
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun addPackage(code: String, shipmentId: String?, description: String, carrier: String) {
        viewModelScope.launch {
            repository.addPackage(
                PackageEntity(
                    code = code.trim(),
                    shipmentId = shipmentId?.trim()?.takeIf { it.isNotEmpty() },
                    description = description.trim(),
                    carrier = carrier.trim().ifEmpty { "Correios" }
                )
            )
            _statusMessage.value = "Encomenda adicionada."
        }
    }

    fun refreshPackage(entity: PackageEntity) {
        val shipmentId = entity.shipmentId
        if (shipmentId.isNullOrBlank()) {
            _statusMessage.value = "Informe um Shipment ID do Mercado Livre para atualizar."
            return
        }
        viewModelScope.launch {
            val result = mercadoLivreService.trackByShipmentId(shipmentId)
            result.onSuccess { tracking ->
                val updated = entity.copy(
                    lastStatus = tracking.status,
                    updatedAt = tracking.timestamp
                )
                repository.updatePackage(updated)
                repository.replaceEvents(
                    entity.id,
                    listOf(
                        PackageEventEntity(
                            packageId = entity.id,
                            timestamp = tracking.timestamp,
                            status = tracking.status,
                            description = tracking.description
                        )
                    )
                )
                _statusMessage.value = "Atualizado: ${tracking.status}"
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Erro ao atualizar encomenda."
            }
        }
    }

    fun importJson(json: String) {
        viewModelScope.launch {
            BackupManager.fromJson(json)
                .onSuccess { list ->
                    repository.importPackages(list)
                    _statusMessage.value = "${list.size} encomenda(s) importada(s)."
                }
                .onFailure { err ->
                    _statusMessage.value = "JSON inválido: ${err.message}"
                }
        }
    }

    fun exportJsonContent(): String = BackupManager.toJson(_packages.value)

    fun observeEvents(packageId: Long): Flow<List<PackageEventEntity>> =
        repository.observeEvents(packageId)

    fun saveMercadoLivreToken(token: String) {
        mercadoLivreService.saveAccessToken(token)
        _statusMessage.value = "Credencial do Mercado Livre salva."
    }
}
