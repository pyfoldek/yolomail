package org.pyfold.yolomail.settings

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import com.fsck.k9.ui.base.BaseActivity
import net.thunderbird.core.preference.GeneralSettingsManager
import net.thunderbird.core.ui.theme.api.FeatureThemeProvider
import org.koin.android.ext.android.inject
import org.pyfold.yolomail.core.YoloPrefs

/** One activity per page, so a change of theme can rebuild every page on the stack. */
class YoloSettingsActivity : BaseActivity() {
    private val featureThemeProvider: FeatureThemeProvider by inject()
    private val generalSettingsManager: GeneralSettingsManager by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val page = SettingsPage.entries[intent.getIntExtra(EXTRA_PAGE, 0)]
        val initialLook = YoloPrefs.look

        setContent {
            featureThemeProvider.WithTheme {
                YoloSettingsScreen(
                    page = page,
                    generalSettingsManager = generalSettingsManager,
                    onOpen = { startActivity(intent(this, it)) },
                    onBack = ::finish,
                    onLookChange = { if (YoloPrefs.look != initialLook) recreateCompat() },
                )
            }
        }
    }

    companion object {
        private const val EXTRA_PAGE = "page"

        fun intent(context: Context): Intent = intent(context, SettingsPage.Home)

        internal fun intent(context: Context, page: SettingsPage): Intent =
            Intent(context, YoloSettingsActivity::class.java).putExtra(EXTRA_PAGE, page.ordinal)
    }
}
