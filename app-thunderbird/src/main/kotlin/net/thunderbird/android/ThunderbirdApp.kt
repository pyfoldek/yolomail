package net.thunderbird.android

import android.content.Context
import app.k9mail.feature.telemetry.api.TelemetryManager
import com.fsck.k9.K9
import net.thunderbird.app.common.FeatureFlagApplication
import org.koin.android.ext.android.inject
import org.koin.core.module.Module
import net.thunderbird.components.ui.bolt.atom.Outline
import org.pyfold.yolomail.core.YoloPrefs

class ThunderbirdApp : FeatureFlagApplication() {
    private val telemetryManager: TelemetryManager by inject()

    override fun provideAppModule(): Module = appModule
    override val appName: String = "thunderbird"
    override val appVersion: String = BuildConfig.VERSION_NAME
    override val buildType: String = BuildConfig.BUILD_TYPE

    override fun attachBaseContext(base: Context?) {
        // Before anything else: themes, the app lock and privacy features depend on these settings.
        base?.let { YoloPrefs.init(it) }
        Outline.isVisible = !YoloPrefs.material
        super.attachBaseContext(base)
    }

    override fun onCreate() {
        super.onCreate()

        initializeTelemetry()
    }

    private fun initializeTelemetry() {
        telemetryManager.init(
            uploadEnabled = K9.isTelemetryEnabled,
            releaseChannel = BuildConfig.GLEAN_RELEASE_CHANNEL,
            versionCode = BuildConfig.VERSION_CODE,
            versionName = BuildConfig.VERSION_NAME,
        )
    }
}
