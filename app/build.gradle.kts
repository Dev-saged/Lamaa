plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.devtools.ksp")
}

val ciRunNumber = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 10
// نسخة المتجر: gradle bundleRelease -Pstore=play
val forPlay = providers.gradleProperty("store").orNull == "play"
val ciRepo = System.getenv("GITHUB_REPOSITORY") ?: "Dev-saged/Lamaa"

android {
    namespace = "com.lamma.app"
    compileSdk = 36

    defaultConfig {
        // المعرّف الأصلي محجوز لتطبيق آخر على المتجر
        applicationId = if (forPlay) "com.devsaged.lamma" else "com.lamma.app"
        minSdk = 26
        targetSdk = 36
        versionCode = ciRunNumber
        versionName = providers.gradleProperty("VERSION_NAME").get()

        buildConfigField("String", "GITHUB_REPO", "\"$ciRepo\"")
        buildConfigField("int", "BUILD_NUMBER", "$ciRunNumber")
        buildConfigField("boolean", "FOR_PLAY", "$forPlay")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    androidResources {
        noCompress += listOf("mp3", "wav", "ogg", "m4a", "zip")
    }

    if (forPlay) {
        // بلا إنترنت ولا تثبيت حزم، والصوت داخل التطبيق
        sourceSets["release"].manifest.srcFile("src/play/AndroidManifest.xml")
        sourceSets["main"].assets.srcDir(layout.buildDirectory.dir("play-assets"))
    }

    bundle {
        // اللغة تُغيَّر من داخل التطبيق، فيجب أن تصل اللغتان معاً
        language { enableSplit = false }
    }

    signingConfigs {
        create("release") {
            val keystorePath = System.getenv("LAMMA_KEYSTORE_PATH")
            if (!keystorePath.isNullOrBlank() && file(keystorePath).exists()) {
                storeFile = file(keystorePath)
                storePassword = System.getenv("LAMMA_KEYSTORE_PASSWORD") ?: ""
                keyAlias = System.getenv("LAMMA_KEY_ALIAS") ?: ""
                keyPassword = System.getenv("LAMMA_KEY_PASSWORD") ?: ""
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            val releaseConfig = signingConfigs.findByName("release")
            if (releaseConfig?.storeFile != null) {
                signingConfig = releaseConfig
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.incremental", "true")
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.03")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.activity:activity-compose:1.9.3")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.navigation:navigation-compose:2.8.3")

    // Room Offline-First Database
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")

    // DataStore Preferences
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // Serialization for Backup/Restore, Rules, and GitHub Releases API
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    // Unit Testing
    testImplementation("junit:junit:4.13.2")
}

if (forPlay) {
    val spec = file("src/main/java/com/lamma/app/audio/VoicePackSpec.kt").readText()
    val packVersion = Regex("VERSION = (\\d+)").find(spec)!!.groupValues[1]
    val bundleVoice = tasks.register<Copy>("bundleVoicePack") {
        from(rootProject.file("voice/dist/lamma-voice-ps-v$packVersion.zip"))
        rename { "voice_pack.zip" }
        into(layout.buildDirectory.dir("play-assets"))
    }
    tasks.named("preBuild") { dependsOn(bundleVoice) }
}
