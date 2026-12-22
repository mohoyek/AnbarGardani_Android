package com.mohoyek.anbargardani.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohoyek.anbargardani.data.remote.SqlCredentials
import com.mohoyek.anbargardani.data.remote.SqlServerClient
import com.mohoyek.anbargardani.data.remote.SqlSession
import com.mohoyek.anbargardani.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val sqlServerClient: SqlServerClient,
    private val sqlSession: SqlSession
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
            try {
                val found = sqlServerClient.discoverDatabases(server.trim(), username.trim(), password)
                databases = found
                selectedDatabase = null
                if (found.isEmpty()) {
                    error = "دیتابیسی پیدا نشد"
                } else {
                    onFound(found.size)
                }
            } catch (e: Exception) {
                databases = emptyList()
                selectedDatabase = null
                error = "خطا در کشف دیتابیس‌ها: ${describe(e)}"
            } finally {
                discovering = false
            }
        }
    }

    fun login(onSuccess: () -> Unit) {
        val db = selectedDatabase ?: return
        val host = server.trim()
        val user = username.trim()
        if (host.isBlank()) {
            error = "آدرس سرور را وارد کنید"
            return
        }
        if (user.isBlank() || password.isBlank()) {
            error = "نام کاربری و رمز عبور را وارد کنید"
            return
        }
        viewModelScope.launch {
            loggingIn = true
            error = null
            try {
                sqlServerClient.verifyLogin(host, db, user, password)
                settingsRepository.saveLogin(host, db, user)
                sqlSession.save(SqlCredentials(host, db, user, password))
                onSuccess()
            } catch (e: Exception) {
                error = "ورود ناموفق: ${describe(e)}"
            } finally {
                loggingIn = false
            }
        }
    }

    private fun describe(e: Exception): String =
        e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName
}
