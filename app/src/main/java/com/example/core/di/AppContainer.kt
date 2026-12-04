package com.example.core.di

import android.content.Context
import com.example.data.local.GarageOSDatabase
import com.example.data.preferences.AppPreferencesRepository
import com.example.data.repository.GarageRepository

class AppContainer(context: Context) {
    val database: GarageOSDatabase = GarageOSDatabase.create(context)
    val repository: GarageRepository = GarageRepository(database)
    val preferences: AppPreferencesRepository = AppPreferencesRepository(context)
}
