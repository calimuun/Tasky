plugins {
	alias(libs.plugins.android.application)
	alias(libs.plugins.kotlin.ksp)
	alias(libs.plugins.kotlin.compose)
}

android {
	namespace = "com.calimuun.tasky"
	compileSdk {
		version = release(37) {
			minorApiLevel = 2
		}
	}

	defaultConfig {
		applicationId = "com.calimuun.tasky"
		minSdk = 26
		targetSdk = 37
		versionCode = 1
		versionName = "1.0.0"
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

	buildFeatures {
		compose = true
		buildConfig = true
	}
}

dependencies {
	implementation(libs.core.ktx)
	implementation(libs.lifecycle.viewmodel.ktx)
	implementation(libs.splashscreen)
	implementation(libs.datastore.preferences)
	implementation(libs.activity.compose)

	implementation(libs.room)
	implementation(libs.room.ktx)

	implementation(platform(libs.compose.bom))
	implementation(libs.compose.ui)
	implementation(libs.compose.ui.graphics)
	implementation(libs.compose.ui.tooling.preview)
	implementation(libs.compose.material3)
	implementation(libs.viewmodel.compose)
	implementation(libs.navigation3.runtime)
	implementation(libs.navigation3.ui)

	implementation(libs.konfetti.compose) // https://github.com/DanielMartinus/Konfetti

	debugImplementation(libs.compose.ui.tooling)

	ksp(libs.room.compiler)
}