package com.rastreamento

import android.app.Application
import com.rastreamento.data.AppDatabase
import com.rastreamento.data.PackageRepository
import com.rastreamento.ml.MercadoLivreService

class RastreamentoApp : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(applicationContext)
    }

    val repository: PackageRepository by lazy {
        PackageRepository(database.packageDao())
    }

    val mercadoLivreService: MercadoLivreService by lazy {
        MercadoLivreService(applicationContext)
    }
}
