package com.mohoyek.anbargardani.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "settings")

data class LoginPrefs(
    val server: String,
    val database: String?,
    val username: String?
)

data class Selection(
    val companyId: Int?,
    val fiscalYear: Int?,
    val warehouseId: Int?
)

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val serverKey = stringPreferencesKey("server")
    private val databaseKey = stringPreferencesKey("database")
    private val usernameKey = stringPreferencesKey("username")
    private val twoUnitKey = booleanPreferencesKey("twoUnitMode")
    private val lastCounterNameKey = stringPreferencesKey("lastCounterName")
    private val companyIdKey = intPreferencesKey("companyId")
    private val fiscalYearKey = intPreferencesKey("fiscalYear")
    private val warehouseIdKey = intPreferencesKey("warehouseId")
    private val clientSessionIdKey = stringPreferencesKey("clientSessionId")

    val server: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[serverKey] ?: DEFAULT_SERVER }

    val twoUnitMode: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[twoUnitKey] ?: false }

    val lastCounterName: Flow<String?> = context.dataStore.data
        .map { prefs -> prefs[lastCounterNameKey] }

    val selection: Flow<Selection> = context.dataStore.data
        .map { prefs ->
            Selection(
                companyId = prefs[companyIdKey],
                fiscalYear = prefs[fiscalYearKey],
                warehouseId = prefs[warehouseIdKey]
            )
        }

    suspend fun getLoginPrefs(): LoginPrefs {
        val prefs = context.dataStore.data.first()
        return LoginPrefs(
            server = prefs[serverKey] ?: DEFAULT_SERVER,
            database = prefs[databaseKey],
            username = prefs[usernameKey]
        )
    }

    suspend fun saveLogin(server: String, database: String, username: String) {
        context.dataStore.edit { prefs ->
            prefs[serverKey] = server
            prefs[databaseKey] = database
            prefs[usernameKey] = username
        }
    }

    suspend fun setServer(server: String) {
        context.dataStore.edit { prefs -> prefs[serverKey] = server }
    }

    suspend fun setTwoUnitMode(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[twoUnitKey] = enabled }
    }

    suspend fun setLastCounterName(name: String) {
        context.dataStore.edit { prefs -> prefs[lastCounterNameKey] = name }
    }

    suspend fun saveSelection(companyId: Int, fiscalYear: Int, warehouseId: Int) {
        context.dataStore.edit { prefs ->
            prefs[companyIdKey] = companyId
            prefs[fiscalYearKey] = fiscalYear
            prefs[warehouseIdKey] = warehouseId
        }
    }

    /**
     * Returns the client session id. The id is created once and kept in
     * DataStore so it survives app restarts until local data is cleared.
     */
    suspend fun getOrCreateClientSessionId(): String {
        var id: String? = null
        context.dataStore.edit { prefs ->
            val existing = prefs[clientSessionIdKey]
            if (existing != null) {
                id = existing
            } else {
                val created = UUID.randomUUID().toString()
                prefs[clientSessionIdKey] = created
                id = created
            }
        }
        return id ?: UUID.randomUUID().toString()
    }

    suspend fun clearAll() {
        context.dataStore.edit { prefs -> prefs.clear() }
    }

    companion object {
        const val DEFAULT_SERVER = "192.168.1.90:1435"
    }
}
