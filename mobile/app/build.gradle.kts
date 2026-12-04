plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "kz.photocenter.connected"
    compileSdk = 35
    defaultConfig { applicationId = "kz.photocenter.connected"; minSdk = 26; targetSdk = 35; versionCode = 1; versionName = "1.0" }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")
}
