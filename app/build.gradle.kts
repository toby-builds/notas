import java.util.Properties

// Notas: envoltorio Android sobre la web que vive en assets/web.
//
// El envoltorio es codigo de framework puro (Activity + WebView + el puente
// AndroidBridge); no usa androidx ni ninguna libreria de terceros, por eso aqui
// no hay bloque de dependencies. La app de verdad es la web: assets/web.
plugins {
    id("com.android.application")
}

android {
    namespace = "app.avisos.notas"
    compileSdk = 36

    defaultConfig {
        // Variante de prueba: se instala al lado de la app de Toby sin pisarla.
        applicationId = "com.toby.notas.prueba"
        minSdk = 24
        targetSdk = 34
        versionCode = 69
        versionName = "0.69"
    }

    // La llave buena no vive en este repositorio: el workflow la deja en
    // keystore.properties desde un secreto y Gradle firma con ella. Si el
    // archivo falta, la compilacion falla en vez de firmar con otra llave.
    signingConfigs {
        create("release") {
            val archivo = rootProject.file("keystore.properties")
            if (archivo.exists()) {
                val props = Properties()
                archivo.inputStream().use { props.load(it) }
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
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources.excludes += setOf("META-INF/*.SF", "META-INF/*.RSA", "META-INF/*.MF")
    }
}
