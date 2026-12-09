import android.databinding.tool.ext.capitalizeUS
import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.nio.file.Paths

plugins {
    id("com.android.application")
    id("dev.flutter.flutter-gradle-plugin")
    id("idea")
}

/**
 * First flavor dimension `project`: The whitelabel project, which is also the name of the build config in
 * `/build-configs`.
 */
private val projects = listOf(
    "bayern",
    "nuernberg",
    "koblenz",
)

/**
 * Second flavor dimension `environment`: The deployment environment the app is built for.
 * Maps the environment name to its application ID suffix. Production keeps the store application IDs.
 * Keep in sync with `lib/configuration/flavors.dart` and the iOS build configurations/schemes.
 */
private val environments = mapOf(
    "dev" to ".dev",
    "staging" to ".staging",
    "production" to "",
)

idea {
    module {
        isDownloadJavadoc = true
        isDownloadSources = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

android {
    val localProperties = gradleLocalProperties(projectDir, providers)

    namespace = "app.entitlementcard"
    compileSdk = 37
    ndkVersion = "28.2.13676358"

    buildFeatures {
        resValues = true
    }

    defaultConfig {
        // Required for sentry v10
        minSdk = 26
        targetSdk = 37
        multiDexEnabled = true
        versionCode = flutter.versionCode
        versionName = flutter.versionName

        if (project.hasProperty("VERSION_CODE")) {
            versionCode = (project.property("VERSION_CODE") as String).toInt()
            versionName = project.property("VERSION_NAME") as String
        }
    }

    sourceSets {
        named("main") {
            java.srcDirs("src/main/kotlin")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Variants are named <project><Environment><BuildType>, e.g. bayernDevDebug or koblenzProductionRelease.
    flavorDimensions.addAll(listOf("project", "environment"))

    productFlavors {
        projects.forEach { buildConfigName ->
            create(buildConfigName) {
                dimension = "project"
                val buildConfig = readBuildConfig(buildConfigName)

                applicationId = buildConfig.applicationId
                manifestPlaceholders["icon"] = buildConfig.appIcon
                manifestPlaceholders["appName"] = buildConfig.appName
                // noinspection WrongGradleMethod
                readResValues(buildConfigName).forEach {
                    resValue(it.type, it.name, it.value)
                }
            }
        }
        environments.forEach { (environmentName, applicationIdSuffix) ->
            create(environmentName) {
                dimension = "environment"
                if (applicationIdSuffix.isNotEmpty()) {
                    this.applicationIdSuffix = applicationIdSuffix
                }
            }
        }
    }

    lint {
        disable.add("InvalidPackage")
    }

    signingConfigs {
        when {
            System.getenv()["KEYSTORE_PATH"] != null -> { // Signing with env variables (CI)
                println("Selected keystore using env variables")
                create("release") {
                    storeFile = file("file://" + System.getProperty("user.home") + project.property("KEYSTORE_PATH"))
                    storePassword = project.property("KEYSTORE_PASSWORD") as String
                    keyAlias = project.property("KEYSTORE_KEY_ALIAS") as String
                    keyPassword = project.property("KEYSTORE_KEY_PASSWORD") as String
                }
            }

            localProperties.containsKey("signing.keyAlias") -> { // Signing with local.properties file (locally)
                println("Selected keystore using localProps")
                create("localProps") {
                    keyAlias = localProperties.getProperty("signing.keyAlias")
                    keyPassword = localProperties.getProperty("signing.keyPassword")
                    storeFile = file(localProperties.getProperty("signing.storeFile"))
                    storePassword = localProperties.getProperty("signing.storePassword")
                }
            }

            else -> {
                println("Selecting debug keystore")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".development"
            manifestPlaceholders["appNameSuffix"] = " DEV"
        }
        release {
            manifestPlaceholders["appNameSuffix"] = ""
            ndk {
                // Flutter does not support x86, so we exclude it in the following list: https://github.com/flutter/flutter/issues/9253
                abiFilters.addAll(listOf("armeabi-v7a", "arm64-v8a", "x86_64"))
            }

            signingConfig = signingConfigs.getByName(
                when {
                    project.hasProperty("KEYSTORE_PATH") -> "release"
                    localProperties.containsKey("signing.keyAlias") -> "localProps"
                    else -> "debug"
                },
            )

            // We need to configure proguard here because of some bug which occurred when adding flutter dependencies,
            // probably involving image-picker.
            // The workaround is from https://github.com/flutter/flutter/issues/58479.
            // Also have a look at https://github.com/ehrenamtskarte/ehrenamtskarte/issues/340
            // As of flutter_plugin_android_lifecycle 2.0.1, this should no longer be necessary.
            // Once upgrading to that version, we can remove the next line together with proguard-rules.pro.
            proguardFiles.add(getDefaultProguardFile("proguard-android-optimize.txt"))
            proguardFiles.add(file("proguard-rules.pro"))
        }
    }

    androidComponents {
        projects.forEach { buildConfigName ->
            onVariants(selector().withFlavor("project", buildConfigName)) { variant ->
                val buildConfig = readBuildConfig(buildConfigName)
                if (buildConfig.buildFeatures.excludeX86) {
                    // Verify this using:
                    // unzip -l frontend/build/app/outputs/apk/bayernDev/debug/app-bayern-dev-debug.apk | grep x86
                    // unzip -l frontend/build/app/outputs/apk/nuernbergDev/debug/app-nuernberg-dev-debug.apk | grep x86
                    variant.packaging.jniLibs.excludes.add("**/lib/x86**")
                }
                if (buildConfig.buildFeatures.excludeLocationPlayServices) {
                    // Verify this by opening the APKs in Android Studio/IntelliJ. Then select all the .dex files.
                    // Then see if there are files located at com.android.gms (Cursive files are not present, only referenced)
                    variant.compileConfiguration.exclude(
                        group = "com.google.android.gms",
                        module = "play-services-location",
                    )
                    variant.runtimeConfiguration.exclude(
                        group = "com.google.android.gms",
                        module = "play-services-location",
                    )
                }
            }
        }
    }
}

flutter {
    source = "../.."
}

dependencies {
    api("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
}

/** Add checks verifying that the correct build config is used for the project of the specified flavor. */
fun setupChecksForBuildConfig() {
    tasks.register("checkBuildConfig") {
        doFirst { throw GradleException("No project flavor specified!") }
    }
    projects.forEach { buildConfigName ->
        tasks.register("checkBuildConfig" + buildConfigName.capitalizeUS()) {
            doFirst { assertBuildRunnerWasRunCorrectly(buildConfigName) }
            mustRunAfter("checkBuildConfig")
        }
    }
    val suffixRegex = Regex("(Release|Debug|Profile|Test|Unit|Android)$")

    tailrec fun removeSuffixes(name: String): String {
        val match = suffixRegex.find(name) ?: return name
        return removeSuffixes(name.substring(0, name.length - match.value.length))
    }
    tasks.whenTaskAdded {
        if (name.startsWith("assemble")) {
            // e.g. assembleBayernDevDebug -> BayernDev -> Bayern
            val flavorName = removeSuffixes(name.substring("assemble".length))
            val buildConfigName = projects.map { it.capitalizeUS() }.find { flavorName.startsWith(it) }
            dependsOn("checkBuildConfig" + (buildConfigName ?: ""))
        }
    }
}

fun assertBuildRunnerWasRunCorrectly(buildConfigName: String) {
    val buildRunnerCmd = ".bin/fvm.sh dart run build_runner build --define \"df_build_config=name=${buildConfigName}\""
    val generatedDartFile = Paths.get(rootDir.path, "../lib/build_config/build_config.dart").toFile()
    if (!generatedDartFile.exists()) {
        val msg = "The dart build runner was not executed. Run `$buildRunnerCmd`!"
        throw GradleException(msg)
    }
    val generatedDartText = generatedDartFile.readText()
    if (!generatedDartText.contains("String buildConfigName = \"${buildConfigName}\";")) {
        val msg = "The dart build runner was not run with the correct build config. Run `$buildRunnerCmd`!"
        throw GradleException(msg)
    }
}

setupChecksForBuildConfig()
