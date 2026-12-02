package app.ehrenamtskarte.backend.db.migration.migrations

import app.ehrenamtskarte.backend.db.migration.Migration
import app.ehrenamtskarte.backend.db.migration.Statement

class V0038_AddProjectConfig : Migration() {
    override val migrate: Statement = {
        exec(
            """
            alter table "projects" rename column "project" to "label";
            """.trimIndent(),
        )
    }
}
