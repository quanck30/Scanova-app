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
    // 画面遷移：1つの Activity の中で Fragment を入れ替える（NavHostFragment・nav_graph.xml）
    implementation(libs.androidx.navigation.fragment.ktx)
    // 画面とデータの分け方：ViewModel（画面の回転などで Activity/Fragment が作り直されても状態を保つ）と
    // LiveData（値が変わったら画面に知らせる。画面が見えている間だけ通知するので、閉じた画面を触って落ちない）
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    testImplementation(libs.junit)
    // テストだけで使う（アプリには入らない）。LiveData を JUnit のテストで動かすための InstantTaskExecutorRule が入っている
    testImplementation(libs.androidx.arch.core.testing)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}