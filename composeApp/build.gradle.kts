import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework

// Replacement for the deprecated project.exec { }
fun runCommand(vararg command: String, workDir: File? = null, ignoreExitValue: Boolean = false) {
    val process = ProcessBuilder(*command)
        .apply { workDir?.let { directory(it) }; inheritIO() }
        .start()
    val code = process.waitFor()
    if (code != 0 && !ignoreExitValue) {
        throw GradleException("Command failed with exit code $code: ${command.joinToString(" ")}")
    }
}

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.googleServices)
    alias(libs.plugins.firebaseCrashlytics)
    alias(libs.plugins.sqldelight)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    applyDefaultHierarchyTemplate {
        common {
            group("device") {
                withAndroidTarget()
                group("ios") {
                    withIos()
                }
            }
        }
    }

    jvm("desktop")

    js {
        browser {
            commonWebpackConfig {
                sourceMaps = false
                // Different name from the wasmJs bundle (composeApp.js) so both fit in one folder
                outputFileName = "composeApp-js.js"
            }

            runTask {
                devtool = "eval"
            }

            webpackTask {
                devtool = "none"
            }
        }
        binaries.executable()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            commonWebpackConfig {
                devServer?.open = false
            }
        }
        binaries.executable()
    }

    val xcf = XCFramework()

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
            xcf.add(this)
            linkerOpts("-undefined", "dynamic_lookup")
        }
    }

    // Default template + custom groups: "device" (android + ios) -> deviceMain,
    // "nonWeb" (android + ios + desktop) -> nonWebMain, the targets with offline storage.
    // Replaces manual dependsOn() calls, which disabled the default template.
    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    applyDefaultHierarchyTemplate {
        common {
            group("device") {
                withAndroidTarget()
                withIos()
            }
            group("nonWeb") {
                withAndroidTarget()
                withJvm()
                // Nested as a group, so that iosMain itself depends on nonWebMain, not only its targets
                group("ios") {
                    withIos()
                }
            }
        }
    }

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.animation)
                implementation(compose.material3)
                implementation(compose.materialIconsExtended)
                implementation(compose.ui)
                implementation(compose.components.resources)
                implementation(compose.components.uiToolingPreview)
                implementation(libs.androidx.lifecycle.viewmodelCompose)
                implementation(libs.androidx.lifecycle.runtimeCompose)
                implementation(libs.androidx.navigation.compose)
                implementation(libs.kotlinx.serialization.json)
                implementation(libs.kotlinx.datetime)
                implementation(libs.multiplatform.settings)
                implementation("org.kodein.di:kodein-di:7.21.0")
                implementation(libs.ktor.client.core)
                implementation(libs.ktor.client.content.negotiation)
                implementation(libs.ktor.serialization.kotlinx.json)
                implementation(libs.ktor.client.logging)
                implementation(projects.shared)

                implementation("io.github.vinceglb:filekit-core:0.12.0")
                implementation("io.github.vinceglb:filekit-dialogs:0.12.0")
                implementation("io.github.vinceglb:filekit-dialogs-compose:0.12.0")
                implementation("io.github.vinceglb:filekit-coil:0.12.0")

                implementation(libs.connectivity.core)
                implementation(libs.connectivity.compose)
                implementation("io.github.koalaplot:koalaplot-core:0.5.3")
            }
        }

        val nonWebMain by getting {
            dependencies {
                implementation(libs.okio)
            }
        }

        val androidMain by getting {
            dependencies {
                implementation(libs.sqldelight.android.driver)
                implementation("androidx.activity:activity-compose:1.10.1")
                implementation("androidx.core:core-ktx:1.16.0")
                implementation(libs.ktor.client.okhttp)
                implementation(libs.ktor.client.android)
                implementation("androidx.security:security-crypto:1.1.0")

                implementation(libs.androidx.credentials)
                implementation(libs.androidx.credentials.play.services)
                implementation(libs.googleid)

                implementation(libs.firebase.crashlytics.ktx)
            }
        }

        val desktopMain by getting {
            dependencies {
                implementation(libs.sqldelight.sqlite.driver)
                implementation(compose.desktop.currentOs)
                implementation(libs.kotlinx.coroutinesSwing)
                implementation(libs.ktor.client.okhttp)
                implementation(libs.mp3spi)
                implementation(libs.tritonus.share)

                implementation(libs.connectivity.http)
                implementation(libs.connectivity.compose.http)
            }
        }

        val jsMain by getting {
            dependencies {
                implementation(libs.ktor.client.js)
                implementation(npm("pdfjs-dist", "4.7.76"))
                implementation(compose.html.core)

                implementation(libs.connectivity.http)
                implementation(libs.connectivity.compose.http)
            }
        }

        val wasmJsMain by getting {
            dependencies {
                implementation(libs.ktor.client.js)

                implementation(libs.connectivity.http)
                implementation(libs.connectivity.compose.http)

                implementation(npm("compression-webpack-plugin", "11.1.0"))
            }
        }

        val iosArm64Main by getting {
            dependencies {
                implementation(libs.ktor.client.darwin)
            }
        }

        val iosSimulatorArm64Main by getting {
            dependencies {
                implementation(libs.ktor.client.darwin)
            }
        }

        val commonTest by getting {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.kotlinx.coroutines.test)
            }
        }

        val deviceMain by getting {
            dependencies {
                implementation(libs.connectivity.device)
                implementation(libs.connectivity.compose.device)

                implementation(libs.firebase.analytics)
                implementation(libs.firebase.common)
                implementation(libs.firebase.auth)
            }
        }

        val iosMain by getting {
            dependencies {
                implementation(libs.sqldelight.native.driver)
                implementation(libs.firebase.analytics)

                implementation(libs.connectivity.http)
                implementation(libs.connectivity.compose.http)
            }
        }
    }
}

android {
    namespace = "vm.words.ua"
    compileSdk = 36

    defaultConfig {
        applicationId = "vm.words.ua"
        minSdk = 24
        targetSdk = 36
        versionCode = 10
        versionName = "1.1.7.2"

        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
        }
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            ndk {
                debugSymbolLevel = "FULL"
            }
        }

        getByName("debug") {
            ndk {
                debugSymbolLevel = "FULL"
            }
        }
    }
}

sqldelight {
    databases {
        create("AppDatabase") {
            packageName.set("vm.words.ua.database")
        }
    }
}

compose.desktop {
    application {
        mainClass = "vm.words.ua.MainKt"

        jvmArgs += listOf(
            "-Xmx512m",
            "-Dfile.encoding=UTF-8"
        )

        buildTypes.release.proguard {
            isEnabled.set(false)
        }

        nativeDistributions {
            includeAllModules = true
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)

            packageName = "Words"
            packageVersion = "1.1.7"
            description = "Words App"
            vendor = "Vladyslav Mormul"

            windows {
                iconFile.set(project.file("icon.ico"))
                shortcut = true
                menuGroup = "Words"
                dirChooser = true
            }

            macOS {
                iconFile.set(project.file("icon.icns"))
            }

            linux {
                iconFile.set(project.file("icon.png"))
            }
        }
    }
}

tasks.withType<Copy> {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

// One web build: Wasm for modern browsers, JS fallback for old ones.
// index.html (from wasmJsMain) picks the bundle at runtime. Output: build/dist/web
tasks.register<Copy>("webDistribution") {
    group = "build"
    description = "Assemble wasmJs + js production builds into build/dist/web"
    dependsOn("wasmJsBrowserDistribution", "jsBrowserDistribution")

    val dist = layout.buildDirectory.dir("dist")
    into(dist.map { it.dir("web") })

    // JS first, but without its own index.html: the wasmJs one does the switching
    from(dist.map { it.dir("js/productionExecutable") }) {
        exclude("index.html", "composeApp.js.LICENSE.txt")
    }
    from(dist.map { it.dir("wasmJs/productionExecutable") })
}

tasks.register("installAndRunDebug") {
    group = "android"
    description = "Install and run the debug APK on connected device"
    dependsOn("installDebug")

    doLast {
        try {
            val adbPath = android.adbExecutable.absolutePath
            println("Using ADB: $adbPath")

            runCommand(adbPath, "shell", "am", "start", "-n", "vm.words.ua/.MainActivity")

            println("✓ Application launched successfully!")
        } catch (e: Exception) {
            println("Failed to launch application: ${e.message}")
            println("You can manually launch the app from your device.")
        }
    }
}

tasks.register("iosSimulatorArm64Run") {
    group = "ios"
    description = "Build and run the iOS app on ARM64 simulator (M1/M2 Mac)"
    dependsOn("linkDebugFrameworkIosSimulatorArm64")

    doLast {
        println("📱 Building iOS app for simulator...")

        val xcodebuildPath = "/usr/bin/xcodebuild"

        println("🔨 Building with xcodebuild...")
        runCommand(
            xcodebuildPath,
            "-project", "iosApp.xcodeproj",
            "-scheme", "iosApp",
            "-configuration", "Debug",
            "-sdk", "iphonesimulator",
            "-destination", "platform=iOS Simulator,name=iPhone 17 Pro",
            "build",
            workDir = file("${rootProject.projectDir}/iosApp")
        )

        println("🚀 Launching iOS Simulator...")
        val homeDir = System.getProperty("user.home")
        val appPath = "$homeDir/Library/Developer/Xcode/DerivedData/iosApp-bxpfibllityukmdutqwcfggofsxj/Build/Products/Debug-iphonesimulator/WordsMultiPlatform.app"

        try {
            runCommand("xcrun", "simctl", "boot", "iPhone 17 Pro", ignoreExitValue = true)
            runCommand("xcrun", "simctl", "install", "booted", appPath)
            runCommand("xcrun", "simctl", "launch", "booted", "vm.words.ua.WordsMultiPlatform")

            println("✅ iOS app launched successfully on simulator!")
        } catch (e: Exception) {
            println("❌ Failed to launch: ${e.message}")
            println("You can open Xcode and run manually")
        }
    }
}

tasks.register("iosRun") {
    group = "ios"
    description = "Build and run iOS app (shortcut)"
    dependsOn("iosSimulatorArm64Run")
}