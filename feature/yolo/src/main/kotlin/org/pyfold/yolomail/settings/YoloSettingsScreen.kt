package org.pyfold.yolomail.settings

import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.biometric.BiometricManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.k9mail.core.ui.legacy.designsystem.atom.icon.Icons
import com.fsck.k9.ui.base.LockActivity
import net.thunderbird.components.ui.bolt.atom.Outline
import net.thunderbird.core.preference.AppTheme
import net.thunderbird.core.preference.GeneralSettingsManager
import net.thunderbird.core.preference.display.visualSettings.message.list.UiDensity
import net.thunderbird.core.preference.update
import org.pyfold.yolomail.core.AppLock
import org.pyfold.yolomail.core.R
import org.pyfold.yolomail.core.YoloAccent
import org.pyfold.yolomail.core.YoloPrefs

internal enum class SettingsPage(@param:StringRes val title: Int?) {
    Home(null),
    Look(R.string.yolo_section_look),
    Privacy(R.string.yolo_section_privacy),
    Mail(R.string.yolo_section_mail),
}

@Composable
internal fun YoloSettingsScreen(
    page: SettingsPage,
    generalSettingsManager: GeneralSettingsManager,
    onOpen: (SettingsPage) -> Unit,
    onBack: () -> Unit,
    onLookChange: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(WindowInsets.safeDrawing.asPaddingValues())
                .padding(PaddingValues(start = 10.dp, end = 10.dp, bottom = 24.dp)),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            TopBar(title = page.title?.let { stringResource(it) }, onBack = onBack)
            when (page) {
                SettingsPage.Home -> HomePage(onOpen)
                SettingsPage.Look -> LookPage(generalSettingsManager, onLookChange)
                SettingsPage.Privacy -> PrivacyPage(onLookChange)
                SettingsPage.Mail -> MailPage(generalSettingsManager, onLookChange)
            }
        }
    }
}

@Composable
private fun TopBar(title: String?, onBack: () -> Unit) {
    Row(
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledTonalIconButton(onClick = onBack, modifier = Modifier.size(52.dp)) {
            Icon(painterResource(Icons.Outlined.ArrowBack), contentDescription = stringResource(R.string.yolo_back))
        }
        if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(start = 16.dp),
            )
        }
    }
}

@Composable
private fun HomePage(onOpen: (SettingsPage) -> Unit) {
    val context = LocalContext.current
    Column(
        modifier = Modifier.padding(bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(104.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.yolo_logo), contentDescription = null, modifier = Modifier.size(64.dp))
            }
        }
        Text(
            text = "YoloMail",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            text = stringResource(R.string.yolo_about_line, context.versionName()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }
    Group {
        LinkRow(Icons.Outlined.Image, R.string.yolo_section_look, R.string.yolo_section_look_hint) { onOpen(SettingsPage.Look) }
        LinkRow(Icons.Outlined.Key, R.string.yolo_section_privacy, R.string.yolo_section_privacy_hint) {
            onOpen(SettingsPage.Privacy)
        }
        LinkRow(Icons.Outlined.Mail, R.string.yolo_section_mail, R.string.yolo_section_mail_hint) { onOpen(SettingsPage.Mail) }
    }
    Note(R.string.yolo_license)
}

@Composable
private fun LookPage(generalSettingsManager: GeneralSettingsManager, onLookChange: () -> Unit) {
    val display = generalSettingsManager.getConfig().display
    Group {
        Setting(R.string.yolo_design) {
            Choice(
                options = listOf(false to stringResource(R.string.yolo_design_new), true to "Material"),
                initial = YoloPrefs.material,
                onSelect = {
                    YoloPrefs.material = it
                    Outline.isVisible = !it
                    onLookChange()
                },
            )
        }
        Setting(R.string.yolo_accent) {
            AccentPicker(
                accents = YoloAccent.entries.filter {
                    it != YoloAccent.System || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                },
                selected = YoloPrefs.accent,
                onSelect = {
                    YoloPrefs.accent = it
                    onLookChange()
                },
            )
        }
        Setting(R.string.yolo_theme) {
            Choice(
                options = listOf(
                    AppTheme.FOLLOW_SYSTEM to stringResource(R.string.yolo_theme_system),
                    AppTheme.LIGHT to stringResource(R.string.yolo_theme_light),
                    AppTheme.DARK to stringResource(R.string.yolo_theme_dark),
                ),
                initial = display.coreSettings.appTheme,
                onSelect = { theme ->
                    generalSettingsManager.update {
                        it.copy(display = it.display.copy(coreSettings = it.display.coreSettings.copy(appTheme = theme)))
                    }
                },
            )
        }
        SwitchRow(R.string.yolo_pure_black, stringResource(R.string.yolo_pure_black_hint), YoloPrefs.pureBlack) {
            YoloPrefs.pureBlack = it
            onLookChange()
        }
    }
    Group {
        SliderRow(R.string.yolo_corners, YoloPrefs.cornerScale, CORNER_RANGE, CORNER_STEPS) {
            YoloPrefs.cornerScale = it
            onLookChange()
        }
        SliderRow(R.string.yolo_text_size, YoloPrefs.textScale, TEXT_RANGE, TEXT_STEPS) {
            YoloPrefs.textScale = it
            onLookChange()
        }
        SwitchRow(
            R.string.yolo_square_avatars,
            stringResource(R.string.yolo_square_avatars_hint),
            YoloPrefs.squareAvatars,
        ) {
            YoloPrefs.squareAvatars = it
        }
        SwitchRow(R.string.yolo_bottom_bar, stringResource(R.string.yolo_bottom_bar_hint), YoloPrefs.showBottomBar) {
            YoloPrefs.showBottomBar = it
        }
    }
}

@Composable
private fun PrivacyPage(onLookChange: () -> Unit) {
    val context = LocalContext.current
    Group {
        SwitchRow(
            title = R.string.yolo_app_lock,
            hint = stringResource(R.string.yolo_app_lock_hint),
            initial = YoloPrefs.appLock,
            canChange = { enable -> !enable || context.canLock() },
        ) {
            // Whoever switches the lock on is already looking at their mail.
            AppLock.unlock()
            YoloPrefs.appLock = it
            onLookChange()
        }
        Setting(R.string.yolo_lock_delay) {
            Choice(
                options = listOf(
                    0 to stringResource(R.string.yolo_lock_now),
                    HALF_MINUTE to stringResource(R.string.yolo_lock_30s),
                    FIVE_MINUTES to stringResource(R.string.yolo_lock_5m),
                ),
                initial = YoloPrefs.lockDelay,
                onSelect = { YoloPrefs.lockDelay = it },
            )
        }
        SwitchRow(R.string.yolo_hide_screen, stringResource(R.string.yolo_hide_screen_hint), YoloPrefs.hideScreen) {
            YoloPrefs.hideScreen = it
            onLookChange()
        }
        SwitchRow(
            R.string.yolo_hide_notifications,
            stringResource(R.string.yolo_hide_notifications_hint),
            YoloPrefs.hideNotificationText,
        ) { YoloPrefs.hideNotificationText = it }
    }
    Group {
        SwitchRow(
            R.string.yolo_trackers,
            stringResource(R.string.yolo_trackers_hint, YoloPrefs.trackersBlocked),
            YoloPrefs.blockTrackers,
        ) { YoloPrefs.blockTrackers = it }
        SwitchRow(R.string.yolo_clean_links, stringResource(R.string.yolo_clean_links_hint), YoloPrefs.cleanLinks) {
            YoloPrefs.cleanLinks = it
        }
        SwitchRow(R.string.yolo_confirm_links, stringResource(R.string.yolo_confirm_links_hint), YoloPrefs.alwaysConfirmLinks) {
            YoloPrefs.alwaysConfirmLinks = it
        }
    }
    Note(R.string.yolo_headers_note)
}

@Composable
private fun MailPage(generalSettingsManager: GeneralSettingsManager, onLookChange: () -> Unit) {
    Group {
        Setting(R.string.yolo_undo) {
            Choice(
                options = UNDO_OPTIONS.map { seconds ->
                    seconds to if (seconds == 0) {
                        stringResource(R.string.yolo_undo_off)
                    } else {
                        stringResource(R.string.yolo_seconds, seconds)
                    }
                },
                initial = YoloPrefs.undoSeconds,
                onSelect = { YoloPrefs.undoSeconds = it },
            )
        }
        SwitchRow(R.string.yolo_codes, stringResource(R.string.yolo_codes_hint), YoloPrefs.findCodes) { YoloPrefs.findCodes = it }
    }
    Group {
        Setting(R.string.yolo_density) {
            Choice(
                options = listOf(
                    UiDensity.Compact to stringResource(R.string.yolo_density_compact),
                    UiDensity.Default to stringResource(R.string.yolo_density_default),
                    UiDensity.Relaxed to stringResource(R.string.yolo_density_relaxed),
                ),
                initial = generalSettingsManager.getConfig().display.visualSettings.messageListSettings.uiDensity,
                onSelect = { density -> generalSettingsManager.setDensity(density) },
            )
        }
        SwitchRow(R.string.yolo_filters, stringResource(R.string.yolo_filters_hint), YoloPrefs.showFilters) {
            YoloPrefs.showFilters = it
            onLookChange()
        }
    }
}

private fun GeneralSettingsManager.setDensity(density: UiDensity) = update { settings ->
    val visual = settings.display.visualSettings
    settings.copy(
        display = settings.display.copy(
            visualSettings = visual.copy(messageListSettings = visual.messageListSettings.copy(uiDensity = density)),
        ),
    )
}

private fun Context.canLock(): Boolean {
    val canLock = BiometricManager.from(this).canAuthenticate(LockActivity.ALLOWED) == BiometricManager.BIOMETRIC_SUCCESS
    if (!canLock) Toast.makeText(this, R.string.yolo_app_lock_unavailable, Toast.LENGTH_LONG).show()
    return canLock
}

private fun Context.versionName(): String = packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()

private const val HALF_MINUTE = 30
private const val FIVE_MINUTES = 300
private const val CORNER_STEPS = 11
private const val TEXT_STEPS = 8
private val CORNER_RANGE = 0.3f..1.5f
private val TEXT_RANGE = 0.85f..1.3f
private val UNDO_OPTIONS = listOf(0, 7, 15, 30)
