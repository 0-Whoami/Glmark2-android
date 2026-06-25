// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.android.library) apply false
}

fun getGitVersion(): String {
    return try {
        val process = Runtime.getRuntime().exec("git describe --tags --always --dirty")
        process.waitFor()
        process.inputStream.bufferedReader().readText().trim()
    } catch (e: Exception) {
        "unknown"
    }
}

extra.set("gitVersion", getGitVersion())
