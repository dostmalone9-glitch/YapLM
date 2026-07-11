plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.compose.compiler)
    id("kotlin-kapt")
}

apply(plugin = "io.objectbox")

android {
    namespace = "com.example.yaplm"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.yaplm"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        compose = true
    }
    sourceSets {
        getByName("main") {
            assets.srcDirs("src/main/ml")
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))

    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    // AI & Database
    implementation(libs.objectbox.android)
    implementation(libs.objectbox.kotlin)
    implementation("com.google.mediapipe:tasks-genai:0.10.27")
    implementation("com.google.mediapipe:tasks-text:0.10.14")
    
    // Document Parsing
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}

val gemmaRawDir = file(System.getenv("GEMMA_RAW") ?: "C:/Users/Nick/gemma_raw")

tasks.register("syncMlAssets") {
    doLast {
        val mlDir = file("src/main/ml")
        mlDir.mkdirs()
        listOf("all-MiniLM-L6-v2-quant.tflite", "bert_embedder.tflite").forEach { name ->
            val src = gemmaRawDir.resolve(name)
            if (src.exists()) {
                src.copyTo(mlDir.resolve(src.name), overwrite = true)
                logger.lifecycle("Synced $name from gemma_raw -> src/main/ml")
            } else {
                logger.warn("Missing $name at ${src.absolutePath}")
            }
        }
    }
}

tasks.named("preBuild").configure { dependsOn("syncMlAssets") }