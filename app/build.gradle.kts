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
        applicationId = "app.avisos.notas.prueba"
        minSdk = 24
        targetSdk = 34
        versionCode = 66
        versionName = "0.66"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Firma de depuracion: sirve para instalar la copia de prueba sin
            // tocar la llave buena, que no vive en este repositorio.
            signingConfig = signingConfigs.getByName("debug")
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
