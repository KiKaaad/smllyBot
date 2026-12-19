package com.kika.database.sql

import com.kika.Config
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.TransactionManager
import org.slf4j.LoggerFactory
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.datasource.DataSourceTransactionManager
import org.springframework.transaction.support.TransactionTemplate
import java.sql.Connection
import java.sql.SQLException


object DatabaseManager {

    private val log = LoggerFactory.getLogger(DatabaseManager::class.java)

    @Volatile
    private var dataSource: HikariDataSource? = null

    @JvmStatic
    lateinit var query: JdbcTemplate
        private set

    @JvmStatic
    fun init() {
        if (dataSource != null) return

        val host = Config.getInstance().getString("com.kika.database.host")
        val port = Config.getInstance().getInt("com.kika.database.port")
        val name = Config.getInstance().getString("com.kika.database.name")
        val user = Config.getInstance().getString("com.kika.database.user")
        val password = Config.getInstance().getString("com.kika.database.password")

        val url = "jdbc:postgresql://$host:$port/$name"

        val config = HikariConfig().apply {
            jdbcUrl = url
            username = user
            this.password = password

            maximumPoolSize = 20
            minimumIdle = 2
            idleTimeout = 30000
            connectionTimeout = 10000

            addDataSourceProperty("cachePrepStmts", "true")
            addDataSourceProperty("prepStmtCacheSize", "250")
        }

        val ds = HikariDataSource(config)
        dataSource = ds

        query = JdbcTemplate(ds)

        val flyway = Flyway.configure().dataSource(url, user, password)
            .baselineOnMigrate(true)
            .validateMigrationNaming(true)
            .load()
        flyway.migrate()

        TransactionManager.defaultDatabase = Database.connect(ds)
        log.info("✅ База данных инициализирована")
    }

    @JvmStatic
    @Throws(SQLException::class)
    fun getConnection(): Connection {
        val ds = dataSource ?: throw IllegalStateException("❌ Менеджер не инициализирован")
        return ds.connection
    }

    @JvmStatic
    fun getTransaction(): TransactionTemplate {
        val tx = TransactionTemplate(DataSourceTransactionManager(dataSource!!))
        return tx
    }

    @JvmStatic
    fun close() {
        dataSource?.close()
        dataSource = null
        log.info("🔌 Пул соединений с БД закрыт")
    }
}