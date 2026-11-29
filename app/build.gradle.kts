plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.legacy.kapt)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
}

android {
    namespace = "de.kappmeier.absies"
    compileSdk = 37

    defaultConfig {
        applicationId = "de.kappmeier.absies"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "0.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    kapt(libs.hilt.compiler)

    implementation(project(":core:exercise"))
    implementation(project(":core:ink"))
    implementation(project(":feature:math"))

    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)

    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
}

configurations.all {
    resolutionStrategy {
        // androidx.test.ext:junit:1.3.0 (androidTest) needs concurrent-futures 1.2.0,
        // while androidx.core:core:1.17.0 constrains it to 1.0.0/1.1.0. Without this
        // force the debugAndroidTestRuntimeClasspath fails to resolve.
        force("androidx.concurrent:concurrent-futures:1.2.0")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}
