package com.rastreamento

import android.app.Application
import com.rastreamento.data.AppDatabase
import com.rastreamento.data.PackageRepository

class RastreamentoApp : Application() {
    val database by lazy { AppDatabase.get(this) }
    val repository by lazy { PackageRepository(database.packageDao()) }
}