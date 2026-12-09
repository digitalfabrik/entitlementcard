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
            -- Only one NULL value for language allowed
            create unique index "projectversionedtexts__uidx" 
                on "projectversionedtexts" ("projectId", "label", "version", "language")
                nulls not distinct;

            alter table "projects"
                add column "type" varchar,
                add column "state" character varying,
                add column "adminUiBaseUrl" text,
                add column "adminTimeZoneDefault" character varying(32),
                add column "appDownloadLink" text,
                add column "appMapConfig" jsonb,
                add column "appTheme" jsonb,
                add column "sharedAppLocales" jsonb,
                add column "uiProjectIconSet" jsonb,
                add column "sharedStoreCategories" jsonb;
                
            update "projects" set "type" = 'individual';
            alter table "projects" alter column "type" set not null;
            
            update "projects" set "state" = 'active';
            alter table "projects" alter column "state" set not null;

            """.trimIndent(),
        )
    }
}
