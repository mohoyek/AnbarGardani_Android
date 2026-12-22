package com.mohoyek.anbargardani.data.remote

import javax.inject.Inject
import javax.inject.Singleton

data class SqlCredentials(
    val server: String,
    val database: String,
    val username: String,
    val password: String
)

/**
 * Keeps the SQL Server credentials for the current app process only.
 * The password is never written to disk.
 */
@Singleton
class SqlSession @Inject constructor() {

    @Volatile
    var credentials: SqlCredentials? = null
        private set

    fun save(credentials: SqlCredentials) {
        this.credentials = credentials
    }

    fun require(): SqlCredentials =
        credentials ?: throw IllegalStateException("نشست پایگاه داده فعال نیست؛ دوباره وارد شوید")

    fun clear() {
        credentials = null
    }
}
