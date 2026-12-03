plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }

android { namespace = "com.smarttvconnect.receiver"; compileSdk = 35
    defaultConfig { applicationId = "com.smarttvconnect.receiver"; minSdk = 30; targetSdk = 35; versionCode = 2; versionName = "0.2.0" }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies { implementation("org.java-websocket:Java-WebSocket:1.5.6") }
