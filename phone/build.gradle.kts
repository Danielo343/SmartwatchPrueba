plugins { id("com.android.application") }
android {
    namespace = "com.example.smartwatchlab"
    compileSdk { version = release(37) { minorApiLevel = 0 } }
    buildToolsVersion = "36.0.0"
    defaultConfig {
        applicationId = "com.example.smartwatchlab"
        minSdk = 30
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
    sourceSets["main"].res.directories.add("../common/src/main/res")
    sourceSets["main"].kotlin.directories.add("../common/src/main/java")
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    lint { disable += "HardcodedText" }
}
dependencies {
    implementation("androidx.activity:activity:1.8.0")
    implementation("com.google.android.gms:play-services-wearable:18.0.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
}
