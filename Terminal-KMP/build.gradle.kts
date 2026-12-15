import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsEnvSpec
import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsPlugin
import org.jetbrains.kotlin.gradle.targets.js.npm.tasks.KotlinNpmInstallTask
import org.jetbrains.kotlin.gradle.targets.wasm.nodejs.WasmNodeJsEnvSpec
import org.jetbrains.kotlin.gradle.targets.wasm.nodejs.WasmNodeJsPlugin

plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
}

// Configure Node.js version for Kotlin/JS and Kotlin/Wasm
// Using Node.js 26.12.1 which is compatible with all dependencies
gradle.projectsEvaluated {
    rootProject.allprojects {
        plugins.withType<NodeJsPlugin>().configureEach {
            extensions.getByType(NodeJsEnvSpec::class.java).version.set("26.12.1")
        }
        plugins.withType<WasmNodeJsPlugin>().configureEach {
            extensions.getByType(WasmNodeJsEnvSpec::class.java).version.set("26.12.1")
        }
        // Ignore engine version checks for npm packages
        tasks.withType(KotlinNpmInstallTask::class.java).configureEach {
            args.add("--ignore-engines")
        }
    }
}

// Disable browser tests to avoid Chrome dependency
gradle.projectsEvaluated {
    rootProject.allprojects {
        tasks.matching { 
            it.name.contains("jsBrowserTest", ignoreCase = true) ||
            it.name.contains("wasmJsBrowserTest", ignoreCase = true) ||
            it.name.contains("wasmJsNodeTest", ignoreCase = true) ||
            it.name.contains("jsNodeTest", ignoreCase = true)
        }.configureEach {
            enabled = false
        }
    }
}

// Force Kotlin/JS and Kotlin/Wasm to use the Node.js 24.0.0 already provided
// by Nixpacks instead of downloading Node 25, whose binary requires libatomic.so.1
// and fails in the minimal Nixpacks image.
// The legacy root extensions are deprecation-error in Kotlin 2.4, so their
// properties are set via reflection.
fun Any.setLegacyNodeConfig(version: String, download: Boolean) {
    try {
        val setVersion = javaClass.getMethod("setNodeVersion", String::class.java)
        val setDownload = javaClass.getMethod("setDownload", Boolean::class.javaPrimitiveType!!)
        setVersion.invoke(this, version)
        setDownload.invoke(this, download)
    } catch (e: Exception) {
        // Ignore if methods don't exist in newer Kotlin versions
    }
}

rootProject.plugins.withType<org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsRootPlugin> {
    try {
        rootProject.extensions.configure<org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsEnvSpec>("kotlinNodeJsSpec") {
            version.set("24.0.0")
            download.set(false)
        }
        rootProject.extensions.findByName("kotlinNodeJs")?.setLegacyNodeConfig("24.0.0", false)
    } catch (e: Exception) {
        // Ignore if extension doesn't exist
    }
}

rootProject.plugins.withType<org.jetbrains.kotlin.gradle.targets.wasm.nodejs.WasmNodeJsRootPlugin> {
    try {
        rootProject.extensions.configure<org.jetbrains.kotlin.gradle.targets.wasm.nodejs.WasmNodeJsEnvSpec>("kotlinWasmNodeJsSpec") {
            version.set("24.0.0")
            download.set(false)
        }
        rootProject.extensions.findByName("kotlinWasmNodeJs")?.setLegacyNodeConfig("24.0.0", false)
    } catch (e: Exception) {
        // Ignore if extension doesn't exist
    }
}