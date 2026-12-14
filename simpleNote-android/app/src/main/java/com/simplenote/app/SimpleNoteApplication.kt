package com.simplenote.app

import android.app.Application
import com.simplenote.app.data.local.AuthPreferences
import com.simplenote.app.data.local.CloudPreferences
import com.simplenote.app.data.local.SimpleNoteDatabase
import com.simplenote.app.data.remote.SupabaseClient
import com.simplenote.app.data.repository.ExpenseRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SimpleNoteApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    val cloudPreferences by lazy { CloudPreferences(this) }
    val authPreferences by lazy { AuthPreferences(this) }
    val supabaseClient by lazy { SupabaseClient(this, authPreferences) }
    val database by lazy { SimpleNoteDatabase.getDatabase(this, applicationScope) }
    val repository by lazy {
        ExpenseRepository(
            expenseDao = database.expenseDao(),
            categoryDao = database.categoryDao(),
            cloudPreferences = cloudPreferences,
            authPreferences = authPreferences,
            supabaseClient = supabaseClient
        )
    }

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch(Dispatchers.IO) {
            repository.ensureDefaultCategories()
        }
    }
}
