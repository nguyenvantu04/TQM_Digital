plugins {
    // Plugin Android Application
    alias(libs.plugins.android.application)

    // Plugin Kotlin Android (Đã sửa lỗi Unresolved Plugin)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.tqm_digital"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.tqm_digital"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // Khối kotlinOptions được đặt đúng vị trí (bên trong khối android)
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    // Thư viện Kotlin standard library (Rất khuyến nghị)
    implementation("org.jetbrains.kotlin:kotlin-stdlib:1.9.22")

    // Các dependencies hiện có
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)

    // Thư viện bên ngoài bạn đã thêm
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

    // Test dependencies
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}