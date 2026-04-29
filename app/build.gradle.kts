import org.jetbrains.kotlin.gradle.dsl.JvmTarget

val guideGatewayMode = providers.gradleProperty("guideGatewayMode").orElse("prompt_simulated").get()
val guideModelName = providers.gradleProperty("guideModelName").orElse("gpt-5.4-mini").get()
val guideApiBase = providers.gradleProperty("guideApiBase").orElse("https://api.openai.com/v1").get()
val guideApiKeyConfigured = providers.gradleProperty("guideApiKeyConfigured").orElse("false").get()

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.kapt")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.yiyunchi.beadstudio"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.yiyunchi.beadstudio"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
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
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    val roomVersion = "2.8.4"

    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.activity:activity-compose:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("com.google.android.material:material:1.12.0")

    kapt("androidx.room:room-compiler:$roomVersion")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
}

android.defaultConfig {
    buildConfigField("String", "GUIDE_GATEWAY_MODE", "\"$guideGatewayMode\"")
    buildConfigField("String", "GUIDE_MODEL_NAME", "\"$guideModelName\"")
    buildConfigField("String", "GUIDE_API_BASE", "\"$guideApiBase\"")
    buildConfigField("boolean", "GUIDE_API_KEY_CONFIGURED", guideApiKeyConfigured)
}

kapt {
    correctErrorTypes = true
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}
