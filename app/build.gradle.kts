import java.util.Properties

val ciRun = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull()
val ciKeystore: String? = System.getenv("KEYSTORE_FILE")

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "eu.janxyxy.unreel"
    compileSdk = 35

    defaultConfig {
        applicationId = "eu.janxyxy.unreel"
        minSdk = 26
        targetSdk = 35
        versionCode = ciRun ?: 2
        versionName = if (ciRun != null) "1.1.$ciRun" else "1.1.0"
    }

    // Release signing: GitHub Actions passes KEYSTORE_FILE / KEYSTORE_PASSWORD; locally it comes from
    // keystore.properties (not in git).
    val keystoreFile = rootProject.file("keystore.properties")
    if (ciKeystore != null) {
        signingConfigs {
            create("release") {
                storeFile = file(ciKeystore)
                storeType = "pkcs12"
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = "unreel"
                keyPassword = System.getenv("KEYSTORE_PASSWORD")
            }
        }
    } else if (keystoreFile.exists()) {
        val props = Properties().apply { keystoreFile.inputStream().use(::load) }
        signingConfigs {
            create("release") {
                storeFile = file(props.getProperty("storeFile"))
                storePassword = props.getProperty("storePassword")
                keyAlias = props.getProperty("keyAlias")
                keyPassword = props.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
