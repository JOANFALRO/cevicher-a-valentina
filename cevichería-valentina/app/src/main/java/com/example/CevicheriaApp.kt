package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.repository.CevicheriaRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CevicheriaApp : Application() {
    // Lazily initialize AppDatabase and Repository
    val database by lazy { AppDatabase.getDatabase(this) }
    
    val repository by lazy {
        CevicheriaRepository(
            usuarioDao = database.usuarioDao(),
            platoDao = database.platoDao(),
            reservaDao = database.reservaDao(),
            pedidoDao = database.pedidoDao()
        )
    }

    private val applicationScope = CoroutineScope(SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        // Prefetch and pre-populate our database
        applicationScope.launch {
            repository.prepopulateIfEmpty()
        }
    }
}
