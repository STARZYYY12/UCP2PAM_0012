package com.example.ternakku.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ternakku.domain.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_session")

class AuthDataStore(context: Context) {
    private val preferences = context.applicationContext.authDataStore

    private val tokenKey = stringPreferencesKey("token")
    private val userIdKey = stringPreferencesKey("user_id")
    private val usernameKey = stringPreferencesKey("username")
    private val emailKey = stringPreferencesKey("email")

    val token: Flow<String?> = preferences.data.map { it[tokenKey] }

    val session: Flow<UserSession?> = preferences.data.map { prefs ->
        val token = prefs[tokenKey] ?: return@map null
        UserSession(
            token = token,
            id = prefs[userIdKey].orEmpty(),
            username = prefs[usernameKey].orEmpty(),
            email = prefs[emailKey]
        )
    }

    suspend fun saveSession(session: UserSession) {
        preferences.edit { prefs ->
            prefs[tokenKey] = session.token
            prefs[userIdKey] = session.id
            prefs[usernameKey] = session.username
            if (session.email != null) {
                prefs[emailKey] = session.email
            } else {
                prefs.remove(emailKey)
            }
        }
    }

    suspend fun clear() {
        preferences.edit { it.clear() }
    }
}
