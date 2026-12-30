plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Car screen mockups for the README (tools/mockups.sh): Paparazzi draws them on the JVM. Only with
// -Pmockups, so ordinary builds and CI don't carry it; it doesn't support the configuration cache here.
val mockups = providers.gradleProperty("mockups").isPresent

// Bạch Hổ Auto Lite's version (see productFlavors below for why it lives up here).
val liteVersionName = "1.0.1"
if (mockups) apply(plugin = libs.plugins.paparazzi.get().pluginId)

android {
    namespace = "net.prototux.aare"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "net.prototux.aare"
        // Android 7. Newer features need newer Android: notification channels and foreground-
        // service start (8), car audio by screen capture and the modern Wi-Fi join (10), Shizuku
        // capture (12); older phones fall back or go without. A one-time notice on Android 7
        // (MainActivity) lists what's limited there.
        minSdk = 24
        targetSdk = 37
        // The released version, raised in the release commit (the release workflow checks that the
        // tag matches): F-Droid builds the tag and reads it from here. versionCode is
        // major * 10000 + minor * 100 + patch. -PversionName / -PversionCode still override it.
        versionCode = 20001
        versionName = "2.0.1"
        providers.gradleProperty("versionCode").orNull?.let { versionCode = it.toInt() }
        providers.gradleProperty("versionName").orNull?.let { versionName = it }
        // The check for a newer release on GitHub (UpdateChecker): off with -Paare.updateCheck=false,
        // for stores that update the app themselves (F-Droid).
        buildConfigField("boolean", "UPDATE_CHECK", (providers.gradleProperty("aare.updateCheck").orNull != "false").toString())
        // Bạch Hổ Auto Lite (the "lite" flavor below) sets this true: no Shizuku, no developer
        // options, no launching phone apps — only AARE's own car UI (map + YouTube web, split).
        buildConfigField("boolean", "LITE", "false")
    }

    // Two editions of Bạch Hổ Auto from one codebase:
    //  - full: the original app (applicationId net.prototux.aare, version above). Phone apps run
    //    on the car screen through Shizuku/root, which needs developer options + wireless debugging.
    //  - lite: Bạch Hổ Auto Lite. Separate applicationId (.lite suffix) so it installs beside the
    //    full app, its own version line (1.0.1 = versionCode 10001, same major*10000 scheme), and
    //    it never asks for Shizuku, developer options or debugging — safe for a banking phone.
    // The release workflow reads the FULL version from the first versionName line above with sed,
    // so the lite versionName below is written without quotes on purpose: do not "fix" it into a
    // quoted literal on its own line, or the workflow would read two versions at once.
    flavorDimensions += "edition"
    productFlavors {
        create("full") {
            dimension = "edition"
            isDefault = true
        }
        create("lite") {
            dimension = "edition"
            applicationIdSuffix = ".lite"
            versionCode = 10001
            versionName = liteVersionName
            buildConfigField("boolean", "LITE", "true")
            // The update check compares against the full app's release line; Lite has its own.
            buildConfigField("boolean", "UPDATE_CHECK", "false")
        }
    }

    signingConfigs {
        // Release key from the environment (the release workflow's secrets). Without it the
        // release APK is unsigned: use the debug one locally.
        val keystore = providers.environmentVariable("AARE_KEYSTORE").orNull
        if (keystore != null) {
            create("release") {
                storeFile = file(keystore)
                storePassword = providers.environmentVariable("AARE_KEYSTORE_PASSWORD").orNull
                keyAlias = providers.environmentVariable("AARE_KEY_ALIAS").orNull
                keyPassword = providers.environmentVariable("AARE_KEY_PASSWORD").orNull
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
        aidl = true
    }
    if (mockups) sourceSets["test"].kotlin.srcDir("src/mockups/java")
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
    packaging {
        resources.excludes += setOf("META-INF/*.kotlin_module", "META-INF/versions/**")
    }
    lint {
        // a sideloaded app: no Play Store policy checks
        disable += setOf("ProtectedPermissions", "QueryAllPackagesPermission")
        disable += setOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion")
        // CI's check on every pull request (-Paare.apiCheck): only calls the oldest supported
        // Android doesn't have, which crash there and nowhere else. Everything else lint finds,
        // missing translations included, waits for the release's own lint.
        if (providers.gradleProperty("aare.apiCheck").isPresent) checkOnly += "NewApi"
    }
}

dependencies {
    implementation(project(":aap"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.service)
    implementation(libs.androidx.car.app)
    implementation(libs.androidx.car.app.projected)
    implementation(libs.media3.session)
    // The car screen's own video player (local videos, Jellyfin).
    implementation(libs.media3.exoplayer)
    // Jellyfin re-encodes heavy files for the car as HLS.
    implementation(libs.media3.exoplayer.hls)
    implementation(libs.kotlinx.coroutines.android)
    // Car audio without the screen-capture consent: through Shizuku (adb rights), or Android's
    // audio-policy interface when installed as a privileged app (tools/magisk).
    implementation(libs.shizuku.api)
    implementation(libs.shizuku.provider)
    implementation(libs.hiddenapibypass)
    testImplementation(libs.junit)
    // vehicles.json and Jellyfin answers are parsed with the platform's org.json, which unit tests only see as a stub.
    testImplementation(libs.org.json)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// The GitHub workflows in this repository predate the flavors: CI and Release both run
// :app:assembleDebug, and Release then copies app/build/outputs/apk/debug/app-debug.apk to
// out/bach-ho-auto-<version>.apk and publishes everything in out/ as the release assets.
// With flavors, assembleDebug builds both editions into per-flavor folders instead, so this
// task restores the old full-APK path and drops the Lite APK into out/ next to it. That keeps
// the live workflows working unchanged; docs/github-workflows/ holds the cleaner workflow
// versions to paste in when someone next edits them on the GitHub website.
// Two narrow Copy tasks, not one copy into the project root: a destination of the root
// directory makes Gradle treat every other task's outputs under it as implicit inputs of the
// copy (test results, bundle/compress outputs, APK listing redirects), which fails validation,
// and rename closures capturing script variables break the configuration cache. Each task
// below copies one APK into one specific folder, depends explicitly on the assemble task that
// produces it, and uses only literal names and layout providers, so both validation and the
// configuration cache accept it. The Lite file name is a literal on purpose; keep it in step
// with liteVersionName above.
val collectFullApk by tasks.registering(Copy::class) {
    description = "Copies the full debug APK to the pre-flavor path the workflows publish."
    dependsOn("assembleFullDebug")
    from(layout.buildDirectory.file("outputs/apk/full/debug/app-full-debug.apk"))
    into(layout.buildDirectory.dir("outputs/apk/debug"))
    rename("app-full-debug.apk", "app-debug.apk")
}
val collectLiteApk by tasks.registering(Copy::class) {
    description = "Copies the Lite debug APK into out/ for the release workflow to publish."
    dependsOn("assembleLiteDebug")
    from(layout.buildDirectory.file("outputs/apk/lite/debug/app-lite-debug.apk"))
    into(rootProject.layout.projectDirectory.dir("out"))
    rename("app-lite-debug.apk", "bach-ho-auto-lite-1.0.1.apk")
}
tasks.matching { it.name == "assembleDebug" }.configureEach {
    finalizedBy(collectFullApk, collectLiteApk)
}

// Same insurance for the workflows' test task name, in case this AGP version only creates the
// per-variant unit-test tasks: testDebugUnitTest then runs both editions' tests.
afterEvaluate {
    if (tasks.findByName("testDebugUnitTest") == null) {
        tasks.register("testDebugUnitTest") {
            dependsOn("testFullDebugUnitTest", "testLiteDebugUnitTest")
        }
    }
    if (tasks.findByName("assembleDebug") == null) {
        tasks.register("assembleDebug") {
            dependsOn("assembleFullDebug", "assembleLiteDebug")
            finalizedBy(collectFullApk, collectLiteApk)
        }
    }
}
