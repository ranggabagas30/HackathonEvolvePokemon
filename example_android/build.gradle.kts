import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties
import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFrameworkConfig

plugins {
    alias(libs.plugins.kotlin.multiplatform)
//    alias(libs.plugins.kotlin.cocoapods)
    alias(libs.plugins.android.application)
    alias(libs.plugins.gms)
    alias(libs.plugins.crashlytics)
    `maven-publish`
}

val appId = "example.pokemon.evolve.example"
val appName: String by project
val appVersionName: String by project
val appVersionCode: String by project
val androidCompileSdkVersion: String by project
val androidTargetSdkVersion: String by project
val androidMinSdkVersion: String by project
val iosDeploymentTarget: String by project
val localProperties = gradleLocalProperties(rootDir)
val isMacOs = org.gradle.internal.os.OperatingSystem.current().isMacOsX

group = appId
version = appVersionName

android {
    namespace = appId
    compileSdk = androidCompileSdkVersion.toInt()

    defaultConfig {
        applicationId = appId
        minSdk = androidMinSdkVersion.toInt()
        targetSdk = androidTargetSdkVersion.toInt()
        versionCode = appVersionCode.toInt()
        versionName = appVersionName

        vectorDrawables.useSupportLibrary = true
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        renderscriptTargetApi = 21
        renderscriptSupportModeEnabled = true
        multiDexEnabled = true

        //routes
        val deeplink = "android-app://${localProperties.getProperty("host_store")}"
        resValue("string", "route_main", String.format("%s%s", deeplink, "/main"))
    }

    buildTypes {
        getByName("release").apply {
            isMinifyEnabled = true
            isShrinkResources = true
            setProguardFiles(mutableListOf("proguard-rules.pro"))
        }
        getByName("debug").apply {
            isMinifyEnabled = false
            enableUnitTestCoverage = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
        isCoreLibraryDesugaringEnabled = true
    }

    buildFeatures {
        dataBinding = true
        buildConfig = true
    }

    lint {
        disable += "NullSafeMutableLiveData"
    }

    flavorDimensions += "api"
    productFlavors {
        val mainFlavour = localProperties.getProperty("mainFlavor")
        val flavours = localProperties.getProperty("flavors").split(",")
        flavours.forEach { flavor ->
            create(flavor) {
                dimension = "api"
                applicationIdSuffix = if (flavor != mainFlavour) ".${flavor}" else ""
                versionNameSuffix = if (flavor != mainFlavour) "-${flavor}" else ""
                manifestPlaceholders["host"] = "\"${localProperties.getProperty("host_$flavor")}\""
                buildConfigField(
                    "String",
                    "APP_HOST",
                    "\"${localProperties.getProperty("host_$flavor")}\""
                )
                buildConfigField(
                    "String",
                    "API_URL",
                    "\"${localProperties.getProperty("api_$flavor")}\""
                )
                resValue(
                    "string",
                    "app_version",
                    String.format("%s%s", "${defaultConfig.versionName}", "${versionNameSuffix}")
                )
            }
        }
    }

    applicationVariants.all {
        val flavor = this.productFlavors.firstOrNull()?.name ?: "unknown"
        val buildType = this.buildType.name
        val mainFlavour = localProperties.getProperty("mainFlavor")
        var appNameSuffix = if (flavor != mainFlavour) " ${flavor.replaceFirstChar { it.uppercase() }}" else ""
        appNameSuffix += if (buildType != "release") " ${buildType.replaceFirstChar { it.uppercase() }}" else ""
        resValue(
            "string",
            "app_name",
            "${appName}${appNameSuffix}"
        )
    }
}

kotlin {
    androidTarget {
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
//            name = "RunnerCompose"
//            summary = "Runner"
//            homepage = "https://gitlab.com/kotlin-multiplatform-mobile"
//            version = appVersionName
//            ios.deploymentTarget = iosDeploymentTarget
//            framework {
//                baseName = "RunnerCompose"
//                isStatic = false
//                xcf.add(this)
//            }
//            podfile = project.file("../example_ios/Podfile")
//        }
//    }

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(project(":evolve_shared"))
            }
        }

        val androidMain by getting {
            dependencies {
                implementation(project.dependencies.platform(libs.firebase.bom))
                implementation(libs.firebase.analytics)
                implementation(libs.firebase.messaging)
                implementation(libs.firebase.crashlytics)
                implementation(libs.workmanager)
                implementation(libs.material)
            }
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
//                dependencies {}
//            }
//            val iosX64Test by getting
//            val iosArm64Test by getting
//            val iosSimulatorArm64Test by getting
//        }
    }
}

tasks.matching {
    it.name in listOf(
        "compileTestKotlinIosArm64",
        "compileTestKotlinIosSimulatorArm64",
        "compileTestKotlinIosX64",
        "compileTestKotlinJs"
    )
}.configureEach {
    enabled = false
}

dependencies {
    coreLibraryDesugaring(libs.desugar)
}