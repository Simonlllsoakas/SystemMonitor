plugins {

    alias(libs.plugins.android.application)

    alias(libs.plugins.kotlin.compose)

}

android {

    namespace = "com.example.systemmonitor"

    compileSdk = 35



    defaultConfig {

        applicationId = "com.example.systemmonitor"

        minSdk = 23

        targetSdk = 34

        versionCode = 1

        versionName = "1.0"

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



    buildFeatures {

        compose = true

    }



    compileOptions {

        sourceCompatibility = JavaVersion.VERSION_17

        targetCompatibility = JavaVersion.VERSION_17

    }

}



kotlin {

    jvmToolchain(17)

}



dependencies {

    implementation("androidx.core:core-ktx:1.13.1")

    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")

    implementation("androidx.activity:activity-compose:1.9.2")



    implementation(platform("androidx.compose:compose-bom:2024.10.00"))

    implementation("androidx.compose.ui:ui")

    implementation("androidx.compose.ui:ui-graphics")

    implementation("androidx.compose.ui:ui-tooling-preview")

    implementation("androidx.compose.material3:material3")



    implementation("androidx.navigation:navigation-compose:2.7.7")



    debugImplementation("androidx.compose.ui:ui-tooling")

    debugImplementation("androidx.compose.ui:ui-test-manifest")

}