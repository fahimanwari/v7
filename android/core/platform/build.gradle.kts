plugins { id("com.android.library"); id("org.jetbrains.kotlin.android") }
android { namespace = "af.techhub.fahimassistant.platform"; compileSdk = 35
    defaultConfig { minSdk = 26 }
}
kotlin { jvmToolchain(17) }
dependencies {
    implementation(project(":core:domain"))
    implementation("androidx.core:core-ktx:1.15.0")
}
