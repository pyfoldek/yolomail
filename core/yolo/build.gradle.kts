plugins {
    id(ThunderbirdPlugins.Library.android)
}

android {
    namespace = "org.pyfold.yolomail.core"

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.annotation)
    implementation(libs.android.material)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.robolectric)
}

codeCoverage {
    branchCoverage = 0
    lineCoverage = 0
}
