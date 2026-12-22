package com.mohoyek.anbargardani.data.remote

import com.mohoyek.anbargardani.data.local.entity.ProductEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.DriverManager
import java.sql.ResultSet
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Direct SQL Server access over JDBC (jTDS driver). Phase 2B uses read-only queries.
 * All calls run on Dispatchers.IO.
 */
@Singleton
class SqlServerClient @Inject constructor() {

    init {
        runCatching { Class.forName(DRIVER_CLASS) }
    }

    /** Lists the online databases that the login can access. */
    suspend fun discoverDatabases(server: String, username: String, password: String): List<String> =
        withContext(Dispatchers.IO) {
            DriverManager.getConnection(buildUrl(server, null), username, password)
                .useResource { connection ->
                    connection.prepareStatement(DATABASE_QUERY).useResource { statement ->
                        statement.executeQuery().useResource { rs ->
                            val names = mutableListOf<String>()
                            while (rs.next()) {
                                rs.getString(1)?.let { names.add(it) }
                            }
                            names
                        }
                    }
                }
        }

    /** Checks the server, database and user credentials with a simple query. */
    suspend fun verifyLogin(
        server: String,
        database: String,
        username: String,
        password: String
    ) {
        withContext(Dispatchers.IO) {
            DriverManager.getConnection(buildUrl(server, database), username, password)
                .useResource { connection ->
                    connection.prepareStatement("SELECT 1").useResource { statement ->
                        statement.executeQuery().useResource { rs -> rs.next() }
                    }
                }
        }
    }

    /**
     * Loads products of one company, fiscal year and warehouse from dbo.anbar_kala.
     * Products without a warehouse flag column fall back to no warehouse filter.
     */
    suspend fun loadProducts(
        credentials: SqlCredentials,
        companyId: Int,
        fiscalYear: Int,
        warehouseId: Int
    ): List<ProductEntity> = withContext(Dispatchers.IO) {
        val column = warehouseColumn(warehouseId)
        val sql = buildString {
            append("SELECT id_kala, code_speed, name_kala, vahed_kala_main, vahed_kala_sub, ")
            append("vahed_kala, teadad_vahed, fi_miangin FROM dbo.anbar_kala ")
            append("WHERE id_sherkat = ? AND sal_mali = ?")
            if (column != null) {
                append(" AND ").append(column).append(" = 1")
            }
            append(" ORDER BY name_kala")
        }
        DriverManager.getConnection(
            buildUrl(credentials.server, credentials.database),
            credentials.username,
            credentials.password
        ).useResource { connection ->
            connection.prepareStatement(sql).useResource { statement ->
                statement.setInt(1, companyId)
                statement.setInt(2, fiscalYear)
                statement.executeQuery().useResource { rs ->
                    val result = mutableListOf<ProductEntity>()
                    while (rs.next()) {
                        result.add(
                            ProductEntity(
                                idKala = rs.getInt("id_kala"),
                                codeSpeed = rs.getString("code_speed").clean(),
                                nameKala = rs.getString("name_kala").clean(),
                                vahedMain = rs.getString("vahed_kala_main").clean()
                                    ?: rs.getString("vahed_kala").clean(),
                                vahedSub = rs.getString("vahed_kala_sub").clean(),
                                teadadVahed = rs.nullableDouble("teadad_vahed"),
                                fiMiangin = rs.nullableDouble("fi_miangin"),
                                idSherkat = companyId,
                                salMali = fiscalYear
                            )
                        )
                    }
                    result
                }
            }
        }
    }

    private fun buildUrl(server: String, database: String?): String {
        val host = server.trim()
        val db = database?.trim().orEmpty()
        val dbPart = if (db.isEmpty()) "" else "/$db"
        return "jdbc:jtds:sqlserver://$host$dbPart;ssl=off;loginTimeout=$LOGIN_TIMEOUT_SECONDS"
    }

    private fun warehouseColumn(warehouseId: Int): String? =
        if (warehouseId in 1..15) "anbar$warehouseId" else null

    companion object {
        private const val DRIVER_CLASS = "net.sourceforge.jtds.jdbc.Driver"
        private const val LOGIN_TIMEOUT_SECONDS = 10
        private const val DATABASE_QUERY =
            "SELECT name FROM sys.databases WHERE HAS_DBACCESS(name) = 1 AND state = 0 ORDER BY name"
    }
}

private fun String?.clean(): String? = this?.trim()?.takeIf { it.isNotEmpty() }

private fun ResultSet.nullableDouble(column: String): Double? {
    val value = getDouble(column)
    return if (wasNull()) null else value
}

private inline fun <T : AutoCloseable?, R> T.useResource(block: (T) -> R): R {
    try {
        return block(this)
    } finally {
        try {
            this?.close()
        } catch (ignored: Exception) {
        }
    }
}
