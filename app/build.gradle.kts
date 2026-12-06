plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "fr.proms196.echronoplaks196"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Deux éditions, même code : seules l'identité (app_name, mascotte, icône, avatars)
    // et BuildConfig.ADULT_EDITION diffèrent. Voir CLAUDE.md.
    flavorDimensions += "edition"
    productFlavors {
        create("grandPublic") {
            dimension = "edition"
            applicationId = "fr.onclemarcel.toptoc" // définitif dès la première publication
            buildConfigField("boolean", "ADULT_EDITION", "false")
        }
        create("proms") {
            dimension = "edition"
            applicationId = "fr.proms196.echronoplaks196"
            buildConfigField("boolean", "ADULT_EDITION", "true")
        }
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    // Tests d'interface Compose exécutés sur la JVM avec Robolectric (src/testDebug), donc à chaque build de la CI.
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

// L'édition proms ne doit jamais produire d'AAB (distribution hors Play Store uniquement).
// On fait échouer toute tâche qui fabriquerait ou signerait un bundle proms, avant écriture du fichier.
val promsBundleTask = Regex("^bundleProms[A-Z][a-z]+$|^(package|sign)Proms[A-Z][a-z]+Bundle$")
tasks.configureEach {
    if (promsBundleTask.matches(name)) {
        doFirst {
            throw GradleException(
                "Interdit : pas d'AAB pour l'édition proms. Utiliser ./gradlew assemblePromsRelease (APK)."
            )
        }
    }
}

dependencies {
    implementation(project(":game-core"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    testImplementation(libs.junit)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.junit)
    testImplementation(libs.robolectric)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}