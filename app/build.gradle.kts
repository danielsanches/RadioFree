import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) {
        keystorePropsFile.inputStream().use(::load)
    }
}

android {
    namespace = "com.radiofree.wave"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.radiofree.wave"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (keystorePropsFile.exists()) {
            create("release") {
                val storeFilePath = requireNotNull(
                    keystoreProps.getProperty("storeFile")?.takeIf { it.isNotBlank() }
                ) { "Propriedade 'storeFile' ausente em keystore.properties" }
                val storePass = requireNotNull(
                    keystoreProps.getProperty("storePassword")?.takeIf { it.isNotBlank() }
                ) { "Propriedade 'storePassword' ausente em keystore.properties" }
                val alias = requireNotNull(
                    keystoreProps.getProperty("keyAlias")?.takeIf { it.isNotBlank() }
                ) { "Propriedade 'keyAlias' ausente em keystore.properties" }
                val keyPass = requireNotNull(
                    keystoreProps.getProperty("keyPassword")?.takeIf { it.isNotBlank() }
                ) { "Propriedade 'keyPassword' ausente em keystore.properties" }

                storeFile = rootProject.file(storeFilePath)
                storePassword = storePass
                keyAlias = alias
                keyPassword = keyPass
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.findByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.exoplayer.hls)
    implementation(libs.androidx.media3.session)
    implementation(libs.androidx.media3.ui)

    implementation(libs.okhttp)
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.coil.compose)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.androidx.room.testing)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.kotlinx.coroutines.test)
}

val releaseApkFile = layout.buildDirectory.file("outputs/apk/release/app-release.apk")
val releaseExportDir = providers.gradleProperty("releaseApkExportDir")
    .orElse("D:/GIt/AppServer/data/repo")
val releaseApkName = "RadioFreeWave-${android.defaultConfig.versionName}.apk"

val copyReleaseApkToRepo = tasks.register<Copy>("copyReleaseApkToRepo") {
    from(releaseApkFile)
    into(releaseExportDir.map { file(it) })
    rename { releaseApkName }
    onlyIf { releaseApkFile.get().asFile.exists() }
}

tasks.matching { it.name == "assembleRelease" }.configureEach {
    finalizedBy(copyReleaseApkToRepo)
}
