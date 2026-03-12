import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("kotlin-kapt")
    id("com.google.dagger.hilt.android")
}

val localProperties = Properties().apply {
    load(rootProject.file("local.properties").inputStream())
}

val stdictApiKey = localProperties.getProperty("STDICT_API_KEY")
val geminiApiKey = localProperties.getProperty("GEMINI_API_KEY")
val nativeAppKey = localProperties.getProperty("NATIVE_APP_KEY")



android {
    namespace = "com.kauproject.ggujun"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.kauproject.ggujun"
        minSdk = 24
        targetSdk = 35
        versionCode = 2
        versionName = "1.2"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "STDICT_API_KEY", "\"$stdictApiKey\"")
        buildConfigField("String", "GEMINI_API_KEY", "\"$geminiApiKey\"")
        buildConfigField("String", "NATIVE_APP_KEY", "\"$nativeAppKey\"")

        manifestPlaceholders["NATIVE_APP_KEY"] = nativeAppKey

    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        viewBinding = true
        dataBinding = true
        buildConfig = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.play.services.wallet)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // Dagger Hilt
    implementation("com.google.dagger:hilt-android:2.51.1")
    kapt("com.google.dagger:hilt-compiler:2.51.1")

    // Google Material
    implementation ("com.google.android.material:material:1.11.0")

    // Circle Imageview
    implementation ("de.hdodenhof:circleimageview:3.1.0")

    // Material Calendar
    implementation("com.github.prolificinteractive:material-calendarview:2.0.1")

    //Viewpager
    implementation ("androidx.viewpager2:viewpager2:1.1.0")

    // Retrofit
    implementation ("com.squareup.retrofit2:retrofit:2.9.0")

    // Gson
    implementation ("com.squareup.retrofit2:converter-gson:2.9.0")

    // okhttp3
    implementation ("com.squareup.okhttp3:logging-interceptor:4.9.0")

    // Coroutines
    implementation ("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.6.4")

    // Lottie
    implementation("com.github.LottieFiles:dotlottie-android:0.4.1")

    // Gemini
    implementation ("com.google.ai.client.generativeai:generativeai:0.6.0")

    // PhotoView
    implementation ("com.github.chrisbanes:PhotoView:2.3.0")

    // Glide
    implementation ("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor ("com.github.bumptech.glide:compiler:4.16.0")

    // Kakao
    implementation("com.kakao.sdk:v2-all:2.20.1")

    // Room
    implementation("androidx.room:room-runtime:2.7.1")
    annotationProcessor("androidx.room:room-compiler:2.7.1")
    kapt("androidx.room:room-compiler:2.7.1")

    implementation ("com.android.billingclient:billing:7.1.1")

    implementation ("com.google.android.gms:play-services-wallet:19.3.0")

    implementation("com.squareup.retrofit2:converter-scalars:2.9.0")
}