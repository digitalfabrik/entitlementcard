package app.ehrenamtskarte.backend.db.migration

import app.ehrenamtskarte.backend.db.entities.Migrations
import app.ehrenamtskarte.backend.db.migration.migrations.MigrationsRegistry
import org.jetbrains.exposed.v1.jdbc.vendors.currentDialectMetadata
import org.jetbrains.exposed.v1.migration.jdbc.MigrationUtils as ExposedMigrationUtils

class DatabaseOutOfSyncException(suggestedMigrationStatements: List<String>? = null, comment: String? = null) :
    Exception(
        run {
            var message = ""
            if (comment != null) {
                message += "\n$comment"
            }
            if (suggestedMigrationStatements != null) {
                message += "\nThe following migrations are suggested:\n--- START OF SUGGESTED MIGRATIONS\n" +
                    suggestedMigrationStatements.joinToString("\n") { "$it;" } +
                    "\n--- END OF SUGGESTED MIGRATIONS"
            }
            message
        },
    )

fun assertDatabaseIsInSync() {
    val allTables = TablesRegistry.getAllTables()
    val allMigrations = MigrationsRegistry.getAllMigrations()
    val versionDb = Migrations.getCurrentVersionOrNull()
    val versionCode = allMigrations.maxOfOrNull { it.version }

    if (versionCode != versionDb) {
        throw DatabaseOutOfSyncException(
            comment = "Latest migration versions do not match: Version on DB $versionDb - Code Version $versionCode",
        )
    }

    var outOfSyncComment: String? = null

    // Check if all tables in the DB appear in `allTables` and vice versa. We ignore spatial_ref_sys.
    val tablesInDb = currentDialectMetadata
        .allTablesNames().map { it.substringAfter(".") }
        .filter { it != "spatial_ref_sys" }
        .toSet()
    val tablesInCode = allTables.map { it.nameInDatabaseCase() }.toSet()

    if (tablesInDb != tablesInCode) {
        val tablesNotInCode = tablesInDb - tablesInCode
        val tablesNotInDb = tablesInCode - tablesInDb

        outOfSyncComment = "List of tables is out sync with database:"

        if (tablesNotInCode.isNotEmpty()) {
            outOfSyncComment += "\nUnknown tables found in DB: $tablesNotInCode"
        }
        if (tablesNotInDb.isNotEmpty()) {
            outOfSyncComment += "\nTables missing in DB: $tablesNotInDb"
        }
    }

    // Also includes statements to drop columns that exist in the database but not in code
    val statements = ExposedMigrationUtils.statementsRequiredForDatabaseMigration(*allTables)
    if (statements.isNotEmpty() || outOfSyncComment != null) {
        throw DatabaseOutOfSyncException(statements, comment = outOfSyncComment)
    }
}
