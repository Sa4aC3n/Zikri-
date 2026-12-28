import java.io.FileInputStream
import java.util.Properties
import org.gradle.api.GradleException

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.roborazzi)
}

val keystoreProps = Properties().apply {
  val propsFile = listOf(
    rootProject.file("keystore.properties"),
    rootProject.file("key.properties")
  ).firstOrNull { it.exists() }
  if (propsFile != null) {
    FileInputStream(propsFile).use { load(it) }
  }
}

fun resolveSigningValue(propKey: String, envKey: String): String? {
  return keystoreProps.getProperty(propKey)?.takeIf { it.isNotBlank() }
    ?: providers.environmentVariable(envKey).orNull?.takeIf { it.isNotBlank() }
    ?: providers.gradleProperty(envKey).orNull?.takeIf { it.isNotBlank() }
}

val releaseKeystorePath = resolveSigningValue("storeFile", "KEYSTORE_PATH")
  ?: "${rootDir}/my-upload-key.jks"
val releaseStoreFile = rootProject.file(releaseKeystorePath)
val releaseStorePassword = resolveSigningValue("storePassword", "STORE_PASSWORD")
val releaseKeyAlias = resolveSigningValue("keyAlias", "KEY_ALIAS") ?: "upload"
val releaseKeyPassword = resolveSigningValue("keyPassword", "KEY_PASSWORD")
val hasReleaseSigning = releaseStoreFile.exists() &&
  !releaseStorePassword.isNullOrBlank() &&
  !releaseKeyPassword.isNullOrBlank()
val expectedReleaseStorePath = releaseStoreFile.absolutePath

android {
  namespace = "com.example"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.zikri.app"
    minSdk = 24
    targetSdk = 36
    versionCode = 7
    versionName = "2.1"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  signingConfigs {
    create("release") {
      storeFile = releaseStoreFile
      storePassword = releaseStorePassword
      keyAlias = releaseKeyAlias
      keyPassword = releaseKeyPassword
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = true
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      ndk {
        debugSymbolLevel = "FULL"
      }
      signingConfig = signingConfigs.getByName("release")
    }
    debug { signingConfig = signingConfigs.getByName("debugConfig") }
  }
  packaging {
    jniLibs {
      // Ensures 16 KB page-size aligned uncompressed native libs in AAB/APK
      useLegacyPackaging = false
    }
  }
  compileOptions {
    isCoreLibraryDesugaringEnabled = true
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

ksp {
  arg("room.schemaLocation", "$projectDir/schemas")
}

// Offline-first local dependencies (Zero network/analytics/GMS runtime dependencies)
dependencies {
  coreLibraryDesugaring(libs.desugar.jdk.libs)
  implementation(libs.adhan)
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.androidx.room.testing)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation(libs.roborazzi)
  testImplementation(libs.roborazzi.compose)
  testImplementation(libs.roborazzi.junit.rule)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
}

tasks.matching { it.name == "signReleaseBundle" }.configureEach {
  val signingReady = hasReleaseSigning
  val storePath = expectedReleaseStorePath
  doFirst {
    if (!signingReady) {
      throw GradleException(
        "All uploaded bundles must be signed! Missing release keystore or passwords " +
          "(expected keystore: $storePath). Configure local git-ignored keystore.properties " +
          "(storeFile, storePassword, keyAlias, keyPassword) or env vars KEYSTORE_PATH, " +
          "STORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD, or build via Android Studio -> Generate Signed App Bundle."
      )
    }
  }
}
