package app.ehrenamtskarte.backend.db.migration.migrations

import app.ehrenamtskarte.backend.db.migration.Migration
import app.ehrenamtskarte.backend.db.migration.Statement

/**
 * Drops the unused column `language` from `projectversionedtexts`, because project texts are not translated.
 */
@Suppress("ClassName")
internal class V0039_DropLanguageFromProjectVersionedTexts : Migration() {
    override val migrate: Statement = {
        exec(
            """
            drop index "projectversionedtexts__uidx";
            alter table "projectversionedtexts" drop column "language";
            create unique index "projectversionedtexts__uidx"
                on "projectversionedtexts" ("projectId", "label", "version");
            """.trimIndent(),
        )
    }
}
