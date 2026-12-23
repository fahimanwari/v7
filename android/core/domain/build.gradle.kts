plugins { id("com.android.library"); id("org.jetbrains.kotlin.android") }
android { namespace = "af.techhub.fahimassistant.domain"; compileSdk = 35
    defaultConfig { minSdk = 26 }
}
kotlin { jvmToolchain(17) }
dependencies { testImplementation("junit:junit:4.13.2") }
