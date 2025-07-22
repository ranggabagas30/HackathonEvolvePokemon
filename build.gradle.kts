import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties
import com.android.build.gradle.internal.tasks.factory.dependsOn

plugins {
    alias(libs.plugins.kotlin.jvm).apply(false)
    alias(libs.plugins.kotlin.android).apply(false)
    alias(libs.plugins.kotlin.multiplatform).apply(false)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.android.application).apply(false)
    alias(libs.plugins.android.library).apply(false)
    alias(libs.plugins.navigation).apply(false)
    alias(libs.plugins.gms).apply(false)
    alias(libs.plugins.crashlytics).apply(false)
    alias(libs.plugins.kover)
    alias(libs.plugins.realm).apply(false)
}
dependencies {
    "kover"(project(":evolve_shared"))
}

tasks.register("buildVersionName") {
    description = "Generate version name"
    group = LifecycleBasePlugin.BUILD_TASK_NAME
    val appVersionName: String by project
    println(appVersionName)
}