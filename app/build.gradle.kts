plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "io.github.dian_sen.bandspoof"
    // COUI 2.1.0 AAR metadata requires API 37. This is independent of the runtime SDK floor.
    compileSdk = 37

    defaultConfig {
        applicationId = "io.github.dian_sen.bandspoof"
        minSdk = 26
        // Preserve the existing runtime target; framework API 102 is a separate contract.
        targetSdk = 29
        versionCode = 27
        versionName = "0.7.11-export"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

tasks.withType<Test>().configureEach {
    listOf("cleanup80.python", "cleanup80.statScript").forEach { key ->
        System.getProperty(key)?.let { systemProperty(key, it) }
    }
}

dependencies {
    val coui = "2.1.0"
    implementation("io.github.suqi8.coui.kmp:coui-ui-android:$coui")
    implementation("io.github.suqi8.coui.kmp:coui-preference-android:$coui")
    implementation("androidx.activity:activity-compose:1.12.4")
    compileOnly("io.github.libxposed:api:102.0.0")
    implementation("io.github.libxposed:service:102.0.0")
    testImplementation("junit:junit:4.13.2")
}
