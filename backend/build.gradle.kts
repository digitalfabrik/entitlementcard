plugins {
    alias(libs.plugins.expediagroup.graphql)
    alias(libs.plugins.gmazzo.buildconfig)
    alias(libs.plugins.google.protobuf)
    alias(libs.plugins.jetbrains.kotlin.jvm)
    alias(libs.plugins.jetbrains.kotlin.plugin.serialization)
    alias(libs.plugins.jetbrains.kotlinx.kover)
    alias(libs.plugins.jetbrains.kotlin.spring)
    alias(libs.plugins.jlleitschuh.gradle.ktlint)
    alias(libs.plugins.sentry.jvm.gradle)
    alias(libs.plugins.springframework.boot)
    alias(libs.plugins.spring.dependencymanagement)
    // Apply the application plugin to add support for building a CLI application.
    application
}

group = "app.ehrenamtskarte.backend"
version = "0.0.1-SNAPSHOT"
description = "Backend for the Ehrenamtskarte system"

// Spring Boot's BOM pins kotlinx-coroutines to an older version (1.8.1) than Ktor 3.5.x is compiled
// against, which causes a runtime NoSuchMethodError (Job.invokeOnCompletion). Override the managed
// version so it matches the version declared in the version catalog.
extra["kotlin-coroutines.version"] = libs.versions.kotlinx.coroutines.get()

// Spring Boot's BOM pins protobuf-java older than the protoc we generate code with, which makes the
// generated code's RuntimeVersion gate throw at runtime. Keep the runtime aligned with the catalog.
dependencyManagement {
    dependencies {
        dependency("com.google.protobuf:protobuf-java:${libs.versions.protobuf.get()}")
    }
}

/**
 * These environment variables are set by the CI pipeline.
 * See: https://app.circleci.com/settings/organization/github/digitalfabrik/contexts/0d0d3d24-cd54-4c43-85a5-273e3a9e2152
 */
object BuildConfig {
    /** Set by the CircleCI `build_backend` job in delivery workflows */
    val isReleaseBuild = System.getenv("RELEASE_BUILD") == "true"
    val circleCiCommitHash = System.getenv("CIRCLE_SHA1")
    val sentryAuthToken = System.getenv("SENTRY_BACKEND_AUTH_TOKEN")

    /**
     * Set by the CircleCI `bump_version` job.
     * Release builds must fail without a version, other builds use an immediately recognizable dummy version.
     */
    val versionName = System.getenv("NEW_VERSION_NAME")?.takeIf { it.isNotBlank() }
        ?: if (isReleaseBuild) error("NEW_VERSION_NAME must be set for release builds") else "0.0.0-dev"
}

val packageRoot = "app.ehrenamtskarte.backend"

application {
    mainClass.set("$packageRoot.EntryPointKt")
}

sourceSets {
    main {
        proto {
            srcDir("../specs")
        }
    }
    test {
        kotlin {
            srcDir("${layout.buildDirectory.get()}/generated/source/graphql")
        }
    }
}

kotlin {
    // Sets the Java version as well:
    // https://kotlinlang.org/docs/gradle-configure-project.html#gradle-java-toolchains-support
    jvmToolchain(25)
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}

buildConfig {
    packageName(project.group.toString())
    buildConfigField("VERSION_NAME", BuildConfig.versionName)
    buildConfigField("COMMIT_HASH", BuildConfig.circleCiCommitHash)
}

repositories {
    mavenCentral()
}

dependencies {
    annotationProcessor(libs.springframework.boot.configurationprocessor)

    // TODO This prevents webserver to be run from CliktCommand; fix or remove
    // developmentOnly(libs.springframework.boot.devtools)

    implementation(libs.ajalt.clikt)
    implementation(libs.apache.commons.text)
    implementation(libs.apache.commons.csv)
    implementation(libs.auth0.java.jwt)
    implementation(libs.bouncycastle.bcpkix.jdk18on)
    implementation(libs.eatthepath.java.otp)
    implementation(libs.expediagroup.graphql.kotlin.schema.generator)
    implementation(libs.favre.lib.bcrypt)
    implementation(libs.jackson.dataformat.xml)
    implementation(libs.jackson.dataformat.yaml)
    implementation(libs.jackson.module.kotlin)
    implementation(libs.google.zxing.core)
    implementation(libs.google.protobuf.kotlin)
    implementation(libs.graphql.extended.scalars)
    implementation(libs.grundig.geojson.jackson)
    implementation(libs.jetbrains.exposed.core)
    implementation(libs.jetbrains.exposed.dao)
    implementation(libs.jetbrains.exposed.jdbc)
    implementation(libs.jetbrains.exposed.java.time)
    implementation(libs.jetbrains.exposed.json)
    implementation(libs.jetbrains.exposed.migration.jdbc)
    implementation(libs.jetbrains.exposed.kotlin.datetime)
    implementation(libs.jetbrains.kotlin.reflect)
    implementation(libs.jetbrains.kotlinx.coroutines.reactor)
    implementation(libs.jetbrains.kotlinx.datetime)
    implementation(libs.jetbrains.kotlinx.html.jvm)
    implementation(libs.jetbrains.kotlinx.serialization.json)
    implementation(libs.kohlschutter.junixsocket.common) { because("PostgreSQL Unix domain socket support") }
    implementation(libs.kohlschutter.junixsocket.core)
    implementation(libs.ktor.client.core.jvm)
    implementation(libs.ktor.client.cio.jvm)
    implementation(libs.piwik.matomo.java.tracker)
    implementation(libs.postgis.jdbc)
    implementation(libs.simplejavamail)
    implementation(libs.springdoc.openapi.starter)
    implementation(libs.springframework.boot.starter.mail)
    implementation(libs.springframework.boot.starter.webmvc)
    implementation(libs.springframework.boot.starter.graphql)
    implementation(libs.zaxxer.hickaricp)

    runtimeOnly(libs.postgresql.postgresql)

    testImplementation(libs.expediagroup.graphql.kotlin.client)
    testImplementation(libs.jetbrains.kotlin.test)
    testImplementation(libs.jetbrains.kotlin.test.junit5)
    testImplementation(libs.jetbrains.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
    testImplementation(libs.springframework.boot.starter.test)
    testImplementation(libs.springframework.boot.resttestclient)
    testImplementation(libs.springframework.boot.restclient)
    testImplementation(libs.springframework.boot.testcontainers)
    testImplementation(libs.testcontainers)
    testImplementation(libs.testcontainers.junit.jupiter)
    testImplementation(libs.testcontainers.postgresql)
    constraints {
        testImplementation(libs.apache.commons.compress) {
            because(
                "Replace transitive dependency in testcontainers to mitigate vulnerability: testcontainers/testcontainers-java#8338",
            )
        }
    }
}

// protobuf-gradle-plugin registers a gRPC code-generator locator whose `io.grpc:protoc-gen-grpc-java`
// dependency has no version (resolves to `:null` and fails :generateProto). This project defines no
// gRPC services (card.proto is message-only) so nothing is actually generated; pin the locator's
// version so the configuration resolves.
configurations.matching { it.name == "protobufToolsLocator_grpc" }.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "io.grpc" && requested.name == "protoc-gen-grpc-java") {
            useVersion("1.82.1")
        }
    }
}

protobuf {
    protoc {
        artifact = "com.google.protobuf:protoc:${libs.versions.protobuf.get()}"
    }
    generateProtoTasks {
        all().configureEach {
            builtins {
                create("kotlin")
            }
        }
    }
}

if (BuildConfig.isReleaseBuild) {
    sentry {
        // Generates a JVM (Java, Kotlin, etc.) source bundle and uploads your source code to Sentry.
        // This enables source context, allowing you to see your source
        // code as part of your stack traces in Sentry.
        includeSourceContext = true
        org = "digitalfabrik"
        projectName = "entitlementcard-backend"
        authToken = BuildConfig.sentryAuthToken
    }
}

ktlint {
    version.set("1.5.0")
    filter {
        exclude { it.file.path.contains("${layout.buildDirectory.get()}/generated/") }
    }
}

// ktlint ships its own Kotlin compiler, so the project's Kotlin version must not be forced onto it
configurations.matching { it.name.startsWith("ktlint") }.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.jetbrains.kotlin") {
            useVersion(requested.version!!)
        }
    }
}

kover {
    reports {
        filters {
            includes {
                classes("$packageRoot.*")
            }
        }
    }
}

tasks.bootDistTar {
    enabled = false
}

// Do not append version to tar file name, since the pack_backend job expects a defined name
tasks.withType<Tar>().configureEach {
    archiveVersion.set("")
}

tasks.processResources {
    // required to load graphql schema by spring-boot
    from("../specs") {
        include("*.graphql")
        into("specs")
    }
}

tasks.test {
    dependsOn("graphqlGenerateTestClient")
    useJUnitPlatform()
    environment("JWT_SECRET", "HelloWorld")
    environment("KOBLENZ_PEPPER", "123456789ABC")
}

val copyStyleTask = tasks.register<Copy>("copyStyle") {
    from(layout.projectDirectory.file("ehrenamtskarte-maplibre-style/style.json"))
    into(layout.buildDirectory.dir("resources/main/styles"))
}
tasks.named("classes") { dependsOn(copyStyleTask) }

// The Sentry plugin collects the sources of all source sets, but only main sources are relevant for stack traces
val sentrySourceDirs = sourceSets.main.map { it.java.srcDirs + it.kotlin.srcDirs }

tasks.generateProto {
    dependsOn(tasks.generateSentryBundleIdJava)
}

tasks.sentryCollectSourcesJava {
    dependsOn(tasks.generateProto, tasks.generateBuildConfigClasses)
    sourceDirs.setFrom(sentrySourceDirs)
}

// The Sentry plugin only hooks the upload into `assemble`, but CI builds the release artifact via `distTar`
if (BuildConfig.isReleaseBuild) {
    tasks.distTar {
        finalizedBy(tasks.sentryUploadSourceBundleJava)
    }
}

tasks.generateSentryBundleIdJava {
    dependsOn(tasks.generateBuildConfigClasses)
    sourceDirs.setFrom(sentrySourceDirs)
}

tasks.graphqlGenerateTestClient {
    schemaFile.set(rootDir.parentFile.resolve("specs/backend-api.graphql"))
    packageName.set("$packageRoot.generated")
    queryFiles.setFrom(fileTree("src/test/resources/graphql"))
}

tasks.register<JavaExec>("db-clear") {
    group = "application"
    mainClass = application.mainClass.get()
    classpath = sourceSets.main.get().runtimeClasspath
    args("db-clear")
}

tasks.register<JavaExec>("db-migrate") {
    group = "application"
    mainClass = application.mainClass.get()
    classpath = sourceSets.main.get().runtimeClasspath
    args("migrate")
}

tasks.register<JavaExec>("db-import-online") {
    group = "application"
    mainClass = application.mainClass.get()
    classpath = sourceSets.main.get().runtimeClasspath
    args("import")
}

tasks.register<JavaExec>("db-import-dev") {
    group = "application"
    mainClass = application.mainClass.get()
    classpath = sourceSets.main.get().runtimeClasspath
    args("db-import-dev", "src/dev/sql")
}

tasks.register("db-recreate") {
    group = "application"
    val dbClear = tasks.getByName("db-clear")
    val dbMigrate = tasks.getByName("db-migrate")
    val dbImportOnline = tasks.getByName("db-import-online")
    val dbImportDev = tasks.getByName("db-import-dev")
    dbMigrate.dependsOn(dbClear)
    dbImportOnline.dependsOn(dbMigrate)
    dbImportDev.dependsOn(dbImportOnline)
    this.dependsOn(dbImportDev)
}
