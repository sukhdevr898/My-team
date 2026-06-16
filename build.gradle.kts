// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.roborazzi) apply false
  alias(libs.plugins.secrets) apply false
}

tasks.register("downloadIcon") {
    doLast {
        val url = java.net.URL("https://cdn-icons-png.flaticon.com/512/906/906349.png")
        // We'll write it to res/mipmap-xxxhdpi as well as other places, or just to drawable and let android handle it.
        // Or better yet, we just download it as a raw png and use it as ic_launcher_foreground.
        val file = File(projectDir, "app/src/main/res/drawable/ic_custom_launcher_foreground.png")
        file.parentFile.mkdirs()
        url.openStream().use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }
    }
}
