package com.mohoyek.anbargardani.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohoyek.anbargardani.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    var server by mutableStateOf(SettingsRepository.DEFAULT_SERVER)
    var username by mutableStateOf("")
    var password by mutableStateOf("")

    var databases by mutableStateOf<List<String>>(emptyList())
        private set
    var selectedDatabase by mutableStateOf<String?>(null)
        private set
    var discovering by mutableStateOf(false)
        private set
    var loggingIn by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var prefilled by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            val prefs = settingsRepository.getLoginPrefs()
            server = prefs.server
            username = prefs.username.orEmpty()
            val db = prefs.database?.takeIf { it.isNotBlank() }
            if (db != null) {
                databases = listOf(db)
                selectedDatabase = db
            }
            prefilled = db != null && username.isNotBlank()
        }
    }

    fun onServerChange(value: String) {
        server = value
        error = null
    }

    fun onUsernameChange(value: String) {
        username = value
        error = null
    }

    fun onPasswordChange(value: String) {
        password = value
        error = null
    }

    fun selectDatabase(database: String) {
        selectedDatabase = database
        error = null
    }

    fun canDiscover(): Boolean =
        server.isNotBlank() && username.isNotBlank() && password.isNotBlank() && !discovering

    fun canLogin(): Boolean = selectedDatabase != null && !loggingIn

    fun discover(onFound: (Int) -> Unit) {
        if (!canDiscover()) return
        viewModelScope.launch {
            discovering = true
            error = null
            delay(300)
            databases = listOf("RAYNO__1", "RAYNO__Test", "master")
            selectedDatabase = null
            discovering = false
            onFound(databases.size)
        }
    }

    fun login(onSuccess: () -> Unit) {
        val db = selectedDatabase ?: return
        if (server.isBlank()) {
            error = "آدرس سرور را وارد کنید"
            return
        }
        if (username.isBlank() || password.isBlank()) {
            error = "نام کاربری و رمز عبور را وارد کنید"
            return
        }
        viewModelScope.launch {
            loggingIn = true
            error = null
            delay(200)
            settingsRepository.saveLogin(server.trim(), db, username.trim())
            loggingIn = false
            onSuccess()
        }
    }
}
