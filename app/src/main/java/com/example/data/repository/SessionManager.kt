package com.example.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "ff_arena_session")

class SessionManager(private val context: Context) {
    private val keyUserId = longPreferencesKey("logged_in_user_id")

    val loggedInUserId: Flow<Long?> = context.sessionDataStore.data.map { prefs ->
        val id = prefs[keyUserId]
        if (id != null && id > 0L) id else null
    }

    suspend fun setLoggedInUserId(userId: Long) {
        context.sessionDataStore.edit { prefs ->
            prefs[keyUserId] = userId
        }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { prefs ->
            prefs.remove(keyUserId)
        }
    }
}
