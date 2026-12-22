plugins {
    id(ThunderbirdPlugins.Library.androidCompose)
}

android {
    namespace = "org.pyfold.yolomail.settings"
}

dependencies {
    implementation(projects.core.yolo)
    implementation(projects.core.preference.api)
    implementation(projects.core.ui.theme.api)
    implementation(projects.core.ui.legacy.designsystem)
    implementation(projects.legacy.ui.base)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.biometric)
    implementation(libs.jetbrains.compose.material3)
}

codeCoverage {
    branchCoverage = 0
    lineCoverage = 0
}
