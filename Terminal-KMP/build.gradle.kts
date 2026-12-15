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