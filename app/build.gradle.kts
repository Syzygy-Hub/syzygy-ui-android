plugins {
    id("com.android.library")
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint.gradle)
    id("maven-publish")
}

// Single canonical version source — bump only this value on each release.
val syzygyVersion = "3.5.7"

android {
    namespace = "com.syzygyhub.ui.android"
    compileSdk {
        version =
            release(37) {
                minorApiLevel = 1
            }
    }

    defaultConfig {
        minSdk = 29
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    testOptions {
        unitTests {
            // Robolectric needs merged resources to run the Compose tests on the JVM.
            isIncludeAndroidResources = true
            all {
                // Snapshot tests compare against src/test/snapshots; record with -Proborazzi.record.
                val record = providers.gradleProperty("roborazzi.record").isPresent
                it.systemProperty("roborazzi.test.record", record.toString())
                it.systemProperty("roborazzi.test.verify", (!record).toString())
                it.maxHeapSize = "2g"
                // The version test reads these files, so a change to them must re-run tests.
                it.inputs.files("../syzygy.yml", "build.gradle.kts")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }

    publishing {
        singleVariant("release")
    }
}

kotlin {
    coreLibrariesVersion = "2.2.10"
    compilerOptions {
        languageVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_2)
        apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_2)
    }
}

dependencies {
    // api(): Foundation types appear in the public API.
    api(libs.syzygy.foundation)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                pom {
                    developers {
                        developer {
                            id.set("aks5686")
                            name.set("Ayush Kumar Sethi")
                            url.set("https://github.com/aks5686")
                        }
                    }
                }
                from(components["release"])
                groupId = "com.github.Syzygy-Hub"
                artifactId = "syzygy-ui-android"
                version = syzygyVersion
            }
        }
    }
}

// The `org.jlleitschuh.gradle.ktlint` plugin normally generates one check
// task per Kotlin source set, discovered via the classic Kotlin Gradle
// Plugin's `KotlinSourceSet` API. This module intentionally does not apply
// `org.jetbrains.kotlin.android` (applying it conflicts with this AGP
// version's own built-in Kotlin support — "Cannot add extension with name
// 'kotlin', as there is an extension already registered with that name" —
// AGP 9.x registers its own `kotlin` extension and compiles Kotlin sources
// itself). Without classic KGP present, ktlint-gradle finds zero
// `KotlinSourceSet`s, so `ktlintCheck` silently only lints `.kts` build
// scripts and never touches `app/src/**/*.kt`.
//
// Fix: depend on the real `ktlint-cli` artifact directly (the same one
// ktlint-gradle itself uses internally, confirmed via
// `./gradlew :app:dependencies --configuration ktlint`) and drive it
// against the actual Kotlin source directories via a plain `JavaExec` task,
// bypassing the broken source-set auto-discovery entirely. This is still
// "the ktlint tool" — just invoked directly instead of through the plugin's
// non-functional auto-wiring — so it doesn't violate the library's
// zero-third-party-runtime-dependency goal (this is a build-time-only,
// verification-scoped dependency, same category as `flutter_lints`/eslint
// configs used elsewhere in the Syzygy ecosystem).
val ktlintCli = configurations.register("ktlintCli") { }

dependencies {
    add(ktlintCli.name, libs.ktlint.cli)
}

val ktlintCheckSources =
    tasks.register<JavaExec>("ktlintCheckSources") {
        group = "verification"
        description = "Runs ktlint directly against app/src/**/*.kt (ktlint-gradle's own source-set " +
            "discovery finds nothing in this AGP-embedded-Kotlin setup, see comment above)."
        classpath = ktlintCli.get()
        mainClass.set("com.pinterest.ktlint.Main")
        // No explicit --editorconfig: ktlint walks up from each linted file's
        // directory to find the nearest .editorconfig (standard EditorConfig
        // resolution), so the repo-root .editorconfig (shared source:
        // Syzygy-Hub/.github/engineering/tooling/android) is picked up automatically.
        args = listOf("src/**/*.kt")
        workingDir = project.projectDir
    }

tasks.named("ktlintCheck") {
    dependsOn(ktlintCheckSources)
}

val ktlintFormatSources =
    tasks.register<JavaExec>("ktlintFormatSources") {
        group = "formatting"
        description = "Auto-fixes ktlint violations in app/src/**/*.kt (see ktlintCheckSources)."
        classpath = ktlintCli.get()
        mainClass.set("com.pinterest.ktlint.Main")
        args = listOf("-F", "src/**/*.kt")
        workingDir = project.projectDir
    }

tasks.named("ktlintFormat") {
    dependsOn(ktlintFormatSources)
}
