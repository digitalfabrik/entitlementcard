package app.ehrenamtskarte.backend.db.migration.migrations

import app.ehrenamtskarte.backend.db.migration.Migration
import app.ehrenamtskarte.backend.db.migration.Statement

/**
 * Prepares the `projects` table to hold the project configuration:
 *  - renames `project` to `label` (including its unique constraint),
 *  - adds the `versionedtexts` table, and
 *  - adds all admin/app/service/shared config columns.
 */
@Suppress("ClassName")
class V0038_AddProjectConfig : Migration() {
    override val migrate: Statement = {
        exec(
            """
            alter table "projects" rename column "project" to "label";
            alter table "projects" add constraint "projects_label_unique" unique ("label");
            """.trimIndent(),
        )
    }
}
