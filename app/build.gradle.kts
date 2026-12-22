plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// Room schreibt das Datenbankschema bei jeder Änderung als JSON ins Repo.
// Damit lassen sich ab der ersten Migration alte Fassungen prüfen (docs/TECHNICAL_SPECIFICATION.md).
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

android {
    namespace = "app.mydart.training"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "app.mydart.training"
        minSdk = 34
        targetSdk = 37
        versionCode = 12
        versionName = "0.4.5"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Signaturdaten kommen nur aus Umgebungsvariablen (GitHub Secrets im Release-Workflow).
    // Lokal und in der normalen CI fehlen sie, dann entsteht eine unsignierte Release-APK
    // und es gibt keinen Fehler. Der Keystore selbst liegt nie im Repository.
    val releaseKeystorePath = System.getenv("RELEASE_KEYSTORE_PATH")
    signingConfigs {
        if (releaseKeystorePath != null) {
            create("release") {
                storeFile = file(releaseKeystorePath)
                storePassword = System.getenv("RELEASE_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("RELEASE_KEY_ALIAS")
                keyPassword = System.getenv("RELEASE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            signingConfigs.findByName("release")?.let { signingConfig = it }
            // Code-Optimierung (R8) ist bewusst aus. Mit eingeschaltetem Paketbereich
            // "kotlin.**" hat R8 eine Kotlin-Klasse aus ihrem Paket herausgezogen, während
            // die Elternklasse dort blieb. Die App stürzte dann nur im Release beim Start ab
            // (IllegalAccessError in androidx.startup.InitializationProvider, Version 0.3.0).
            // Die App ist privat und rund 2,5 MB groß, Verkleinern und Verschleiern bringen
            // hier nichts, kosten aber Fehler, die nur auf echten Geräten auftreten.
            // Begründung: docs/architecture.md, Abschnitt "Release-Build".
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
