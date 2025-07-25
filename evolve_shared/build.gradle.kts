@file:Suppress("UnstableApiUsage")

import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties
import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFrameworkConfig

plugins {
//    alias(libs.plugins.kotlin.cocoapods)
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.android.library)
    alias(libs.plugins.navigation)
    alias(libs.plugins.kover)
    alias(libs.plugins.realm)
    `maven-publish`
}

val repoId: String by project
val appId: String by project
val appName: String by project
val databaseName: String by project
val appVersionName: String by project
val androidCompileSdkVersion: String by project
val androidMinSdkVersion: String by project
val iosDeploymentTarget: String by project
val osxDeploymentTarget: String by project
val localProperties = gradleLocalProperties(rootDir)
val isMacOs = org.gradle.internal.os.OperatingSystem.current().isMacOsX

group = appId
version = appVersionName

android {
    namespace = "${appId}.shared"
    compileSdk = androidCompileSdkVersion.toInt()
    defaultConfig {
        minSdk = androidMinSdkVersion.toInt()

        vectorDrawables.useSupportLibrary = true
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        multiDexEnabled = true

        //routes
        val deeplink = "android-app://${localProperties.getProperty("host_store")}"
        resValue("string", "route_pokemons", String.format("%s%s", deeplink, "/pokemons"))
        resValue("string", "route_pokemon_detail", String.format("%s%s", deeplink, "/pokemon/{name}"))
        resValue("string", "route_collections", String.format("%s%s", deeplink, "/collections"))
        resValue("string", "route_delete_dialog", String.format("%s%s", deeplink, "/collections/delete/{name}"))
        resValue("string", "route_choose_dialog", String.format("%s%s", deeplink, "/choose"))
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            setProguardFiles(mutableListOf("proguard-rules.pro"))
        }
        getByName("debug") {
            isMinifyEnabled = false
            enableUnitTestCoverage = true
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    buildFeatures {
        dataBinding = true
        buildConfig = true
    }
    lint {
        disable += "NullSafeMutableLiveData"
    }
}

kotlin {
    androidTarget {
        publishAllLibraryVariants()
        publishLibraryVariantsGroupedByFlavor = false
        compilations.all {
            kotlinOptions {
                jvmTarget = JavaVersion.VERSION_1_8.toString()
            }
        }
    }

//    if (isMacOs) {
//        iosX64()
//        iosArm64()
//        iosSimulatorArm64()
//
//        cocoapods {
//            val xcf = XCFrameworkConfig(project)
//            name = "${appName}Shared"
//            homepage = "https://gitlab.com/kotlin-multiplatform-mobile/evolve"
//            summary = "Evolve Shared"
//            version = appVersionName
//            ios.deploymentTarget = iosDeploymentTarget
//            osx.deploymentTarget = osxDeploymentTarget
//            framework {
//                freeCompilerArgs += listOf("-g")
//                isStatic = false
//                xcf.add(this)
//            }
//        }
//    }

    sourceSets {
        val commonMain by getting {
            dependencies {
                api(libs.kmm.core)
                api(libs.serialization)
                api(libs.coroutines.core)
                api(libs.bundles.ktor)
                api(libs.datetime)
                api(libs.realm.base)
            }
        }

        val androidMain by getting {
            dependsOn(commonMain)
            dependencies {
                api(libs.ktor.okhttp)
                api(libs.draganddrop)
            }
            resources.srcDir("./res")
        }

//        if (isMacOs) {
//            val iosX64Main by getting
//            val iosArm64Main by getting
//            val iosSimulatorArm64Main by getting
//            val iosMain by creating {
//                dependsOn(commonMain)
//                iosX64Main.dependsOn(this)
//                iosArm64Main.dependsOn(this)
//                iosSimulatorArm64Main.dependsOn(this)
//                dependencies {
//                    api(libs.ktor.darwin)
//                }
//            }
//            val iosX64Test by getting
//            val iosArm64Test by getting
//            val iosSimulatorArm64Test by getting
//        }
    }

    task("testClasses")
}

publishing {
    publications {
        create<MavenPublication>("release") {
            from(components["kotlin"])
        }
    }
    repositories {
        maven {
            url = uri("https://gitlab.com/api/v4/projects/${repoId}/packages/maven")
            credentials(HttpHeaderCredentials::class) {
                name = "Deploy-Token"
                value = localProperties.getProperty("token")
            }
            authentication {
                create("header", HttpHeaderAuthentication::class)
            }
        }
    }
}

koverReport {
    val excs = mutableListOf(
        //classes
        "**BuildKonfig",
        "**Bundle",
        "**Context",
        "**InternetChecker",
        "**SSLPeerUnverifiedException",
        "**ViewHolder*",
        //packages
        "**compossables**",
        "**external**",
        "**generated**",
        "**runner**",
        "**db**",
        "**preview**",
        //inherited
        "**ApiResult",
        "**DomainResult",
        //other
        "**/*.kts",
        "**/*.android.kt",
        "**/*.desktop.kt",
        "**/*.ios.kt",
        "**/*.js.kt",
        "**/*Android.kt",
        "**/*Desktop.kt",
        "**/*Ios.kt",
        "**/*Js.kt",
        "**/*Module.kt",
        "**/*Service.kt",
        //ui
        "**/*Screen.kt",
        "**/*View.kt",
        "**/*Activity.kt",
        "**/*Fragment.kt",
        "**/*Adapter.kt",
        "**/*Application.kt",
    )
    defaults {
        mergeWith("debug")
        verify {
            rule("Minimal line coverage rate in percents") {
                minBound(0)
            }
        }
    }
    filters {
        excludes {
            classes(*excs.toTypedArray())
        }
    }
    androidReports("release") {
        filters {
            excludes {
                classes(*excs.toTypedArray())
            }
        }
    }
}