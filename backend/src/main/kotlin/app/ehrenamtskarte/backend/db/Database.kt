package app.ehrenamtskarte.backend.db

import app.ehrenamtskarte.backend.config.BackendConfiguration
import app.ehrenamtskarte.backend.config.Environment
import app.ehrenamtskarte.backend.db.migration.assertDatabaseIsInSync
import app.ehrenamtskarte.backend.db.repositories.AdministratorsRepository
import app.ehrenamtskarte.backend.db.repositories.RegionsRepository
import app.ehrenamtskarte.backend.db.setup.createOrReplaceStoreFunctions
import app.ehrenamtskarte.backend.db.setup.insertOrUpdateCategories
import app.ehrenamtskarte.backend.db.setup.insertOrUpdateProjects
import app.ehrenamtskarte.backend.db.setup.insertOrUpdateRegions
import app.ehrenamtskarte.backend.graphql.auth.types.Role
import app.ehrenamtskarte.backend.graphql.freinet.util.FreinetAgenciesLoader
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.v1.core.DatabaseConfig
import org.jetbrains.exposed.v1.core.StdOutSqlLogger
import org.jetbrains.exposed.v1.core.statements.StatementType
import org.jetbrains.exposed.v1.jdbc.Database.Companion.connect
import org.jetbrains.exposed.v1.jdbc.transactions.TransactionManager
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.Properties

object Database {
    fun executeSqlResource(path: String) {
        val resource = Database::class.java.classLoader.getResource(path)
            ?: throw Exception("Failed to find script")

        with(TransactionManager.current()) {
            exec(resource.openStream().use { BufferedReader(InputStreamReader(it)).readText() })
        }
    }

    fun executeSqlFile(file: File) {
        transaction {
            exec(file.bufferedReader().use { it.readText() }, explicitStatementType = StatementType.MULTI)
        }
    }

    fun createAccount(project: String, email: String, password: String, roleDbValue: String) {
        val role = Role.fromDbValue(roleDbValue)
        transaction {
            val testRegionId = if (role in setOf(
                    Role.REGION_MANAGER,
                    Role.REGION_ADMIN,
                )
            ) {
                RegionsRepository.findAllInProject(project).first().id.value
            } else {
                null
            }
            AdministratorsRepository.insert(project, email, password, role, testRegionId)
        }
    }

    fun createProjectCreatorAccount(email: String, password: String) {
        transaction {
            AdministratorsRepository.insert(null, email, password, Role.PROJECT_CREATOR)
        }
    }

    fun setupWithInitialDataAndMigrationChecks(config: BackendConfiguration): org.jetbrains.exposed.v1.jdbc.Database =
        setupWithoutMigrationCheck(config).apply {
            val agencies = FreinetAgenciesLoader().loadAgenciesFromXml(config.projects)
            transaction {
                assertDatabaseIsInSync()
                insertOrUpdateProjects(config)
                insertOrUpdateRegions(agencies, config)
                insertOrUpdateCategories()
                createOrReplaceStoreFunctions()
            }
        }

    fun setupWithoutMigrationCheck(
        config: BackendConfiguration,
        log: Boolean = true,
    ): org.jetbrains.exposed.v1.jdbc.Database =
        connect(
            datasource = HikariDataSource(
                HikariConfig().apply {
                    dataSourceClassName = "org.postgresql.ds.PGSimpleDataSource"
                    username = config.postgres.user
                    password = config.postgres.password
                    maximumPoolSize = 8
                    // Lazily initialize the connection pool
                    initializationFailTimeout = -1
                    isAutoCommit = false
                    maxLifetime = 1000 * 60 * 8 // 8 minutes - default psql idle timeout is 10 minutes.
                    // Set session time zone to UTC, to make timestamps work properly in every configuration.
                    connectionInitSql = "SET TIME ZONE 'UTC'"
                    // Commit connectionInitSql, otherwise fresh connections start with an open transaction.
                    isIsolateInternalQueries = true
                    dataSourceProperties = Properties().apply {
                        setProperty("url", config.postgres.url)
                        setProperty("reWriteBatchedInserts", "true")
                        setProperty("socketTimeout", "30")
                        setProperty("tcpKeepAlive", "true")
                    }
                },
            ),
            databaseConfig = DatabaseConfig.invoke {
                // Nested transactions are helpful for applying migrations in subtransactions.
                useNestedTransactions = true

                if (config.environment != Environment.PRODUCTION && log) {
                    this.sqlLogger = StdOutSqlLogger
                }
            },
        )
}
