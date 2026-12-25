plugins {
 id("com.android.application")
 id("org.jetbrains.kotlin.plugin.compose")
 id("com.google.devtools.ksp")
}
android {
 namespace = "br.com.agromanager"
 compileSdk = 37
 defaultConfig {
  applicationId = "br.com.agromanager"
  minSdk = 26
  targetSdk = 37
  versionCode = 9
  versionName = "0.9.0"
  testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
 }
 buildFeatures { compose = true }
 sourceSets { getByName("androidTest").assets.directories.add(layout.projectDirectory.dir("schemas").asFile.absolutePath) }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlin {
  compilerOptions {
   jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
  }
 }
}
ksp { arg("room.schemaLocation", "$projectDir/schemas") }

// Room Testing 2.8.5 usa Kotlin Serialization 1.8.1; mantém os módulos
// core/json alinhados com a runtime para evitar incompatibilidade binária.
configurations.configureEach {
 resolutionStrategy.force(
  "org.jetbrains.kotlinx:kotlinx-serialization-core:1.8.1",
  "org.jetbrains.kotlinx:kotlinx-serialization-core-jvm:1.8.1",
  "org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.1",
  "org.jetbrains.kotlinx:kotlinx-serialization-json-jvm:1.8.1"
 )
}

dependencies {
 val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
 implementation(composeBom)
 androidTestImplementation(composeBom)
 implementation("androidx.core:core-ktx:1.20.0")
 implementation("androidx.activity:activity-compose:1.13.1")
 implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.1")
 implementation("androidx.compose.ui:ui")
 implementation("androidx.compose.ui:ui-tooling-preview")
 implementation("androidx.compose.material3:material3")
 implementation("androidx.compose.material:material-icons-extended")
 implementation("androidx.navigation:navigation-compose:2.10.2")
 implementation("androidx.room:room-runtime:2.8.5")
 implementation("androidx.room:room-ktx:2.8.5")
 ksp("androidx.room:room-compiler:2.8.5")
 testImplementation("junit:junit:4.13.2")
 androidTestImplementation("androidx.test.ext:junit:1.3.0")
 androidTestImplementation("androidx.room:room-testing:2.8.5")
 androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
 androidTestImplementation("androidx.compose.ui:ui-test-junit4")
 debugImplementation("androidx.compose.ui:ui-tooling")
 debugImplementation("androidx.compose.ui:ui-test-manifest")
}
