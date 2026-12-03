plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }

android { namespace = "com.smarttvconnect.receiver"; compileSdk = 35
    defaultConfig { applicationId = "com.smarttvconnect.receiver"; minSdk = 30; targetSdk = 35; versionCode = 2; versionName = "0.2.0" }
}

dependencies { implementation("org.java-websocket:Java-WebSocket:1.5.6") }
