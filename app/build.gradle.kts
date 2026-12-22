plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
  namespace = "id.thailatin"; compileSdk = 34
  defaultConfig { applicationId = "id.thailatin"; minSdk = 26; targetSdk = 33; versionCode = 8; versionName = "0.3.1" }
  compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
  kotlinOptions { jvmTarget = "17" }
}
dependencies { testImplementation("junit:junit:4.13.2")
  testImplementation("org.json:json:20231013") }
