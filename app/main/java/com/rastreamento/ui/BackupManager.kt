package com.rastreamento.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rastreamento.RastreamentoApp
import com.rastreamento.backup.BackupManager
import com.rastreamento.data.PackageEntity
import com.rastreamento.ml.MercadoLivreService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PackageListViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as RastreamentoApp).repository
    private val backup = BackupManager(app)
    private val ml = MercadoLivreService()

    val packages: StateFlow<List<PackageEntity>> = MutableStateFlow(emptyList())

    init {
        viewModelScope.launch {
            repo.observeAll().collect { list -> (packages as MutableStateFlow).value = list }
        }
    }

    fun add(code: String, carrier: String, description: String, source: String = "manual") {
        viewModelScope.launch { repo.add(PackageEntity(code = code, carrier = carrier, description = description, source = source)) }
    }

    fun remove(pkg: PackageEntity) = viewModelScope.launch { repo.remove(pkg) }

    fun refreshFromMercadoLivre(pkg: PackageEntity) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { ml.trackByShipmentId(pkg.code) }
            if (result != null) {
                repo.update(pkg.copy(status = result.status, lastUpdate = System.currentTimeMillis(), carrier = result.carrier))
            }
        }
    }

    fun exportJson(): String = backup.exportToJson((packages.value))
    fun importJson(json: String) {
        viewModelScope.launch { backup.importFromJson(json).forEach { repo.add(it.copy(id = 0)) } }
    }
}