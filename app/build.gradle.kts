plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "ecccomp.quan.scanova.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "ecccomp.quan.scanova.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        // XML レイアウトごとに「〇〇Binding」クラスを自動で作る（例：activity_main.xml → ActivityMainBinding）。
        // findViewById と違い、ID の打ち間違いや型の取り違えがビルド時に分かる。
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}