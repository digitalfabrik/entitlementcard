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
            alter table "projects" rename constraint "projects_project_unique" to "projects_label_unique";

            create table "projectversionedtexts" (
                "id" bigint generated always as identity primary key,
                "projectId" integer not null,
                "label" character varying(255) not null,
                "version" bigint not null,
                "modifiedAt" timestamp without time zone not null,
                "modifiedByAdministratorId" integer not null,
                "language" character varying(2),
                "content" text not null
            );
            alter table "projectversionedtexts" 
                add constraint "fk_versionedtexts_projectid__id" 
                foreign key ("projectId") references "projects"("id") 
                on update restrict 
                on delete restrict;
            alter table "projectversionedtexts" 
                add constraint "fk_versionedtexts_modifiedbyadministratorid__id" 
                foreign key ("modifiedByAdministratorId") references "administrators"("id") 
                on update restrict 
                on delete restrict;

            alter table "projects"
                add column "type" varchar not null,
                add column "adminActivityLogConfig" jsonb,
                add column "adminFeatureFlags" jsonb,
                add column "adminUiBaseUrl" text,
                add column "adminCardConfig" jsonb,
                add column "adminCardExtensionsConfig" jsonb,
                add column "adminCardCsvImportConfig" jsonb,
                add column "adminCardCsvExportConfig" jsonb,
                add column "adminFreinetConfig" jsonb,
                add column "adminTimeZoneDefault" character varying(32),
                add column "appCardBranding" jsonb,
                add column "appDownloadLink" text,
                add column "appFeatureFlags" jsonb,
                add column "appMapConfig" jsonb,
                add column "serviceStoresImporterConfig" jsonb,
                add column "sharedAppLocales" jsonb,
                add column "uiProjectIconSet" jsonb,
                add column "sharedStoreCategories" jsonb;

            """.trimIndent(),
        )
    }
}
