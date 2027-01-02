package dev.wonderdesk.apphub

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.wonderdesk.shared.*

/**
 * Google Play Protect asks to scan every new version of every app that isn't from the Play Store, because it has never seen that file. No app can
 * answer or skip that question, and it should stay that way: only you can pause it, in its own settings. So App Hub asks once before a round of
 * updates, opens the right page, and afterwards reminds you to switch it on again.
 */
object PlayProtect {
    private fun prefs(c: Context) = c.getSharedPreferences("suite-updates", Context.MODE_PRIVATE)

    fun present(c: Context) = runCatching { c.packageManager.getPackageInfo("com.android.vending", 0); true }.getOrDefault(false)

    /** Whether it is switched off, as far as Android tells: a pause may not show here, so "false" means on or unknown. */
    fun off(c: Context) = runCatching { Settings.Global.getInt(c.contentResolver, "package_verifier_enable", 1) == 0 }.onFailure { android.util.Log.w("AppHub", "Can't read the Play Protect switch", it) }.getOrDefault(false)

    fun ask(c: Context) = prefs(c).getBoolean("askProtect", true)
    fun setAsk(c: Context, on: Boolean) = prefs(c).edit().putBoolean("askProtect", on).apply()

    /** You went to its settings from here, so you may want to switch it on again when the updates are in. */
    var remind by mutableStateOf(false)
    fun load(c: Context) { remind = prefs(c).getBoolean("remindProtect", false) }
    fun setRemind(c: Context, on: Boolean) { remind = on; prefs(c).edit().putBoolean("remindProtect", on).putBoolean("sawProtectOff", false).apply() }

    /** Back in App Hub: once it has been seen off and is on again, there is nothing left to remind you of. */
    fun refresh(c: Context) {
        if (!remind) return
        if (off(c)) prefs(c).edit().putBoolean("sawProtectOff", true).apply() else if (prefs(c).getBoolean("sawProtectOff", false)) setRemind(c, false)
    }

    fun open(c: Context) {
        c.launchSafely(Intent().setClassName("com.google.android.gms", "com.google.android.gms.security.settings.VerifyAppsSettingsActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) {
            c.launchSafely(Intent(Settings.ACTION_SECURITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) {} }
    }
}

/** Before a round of updates: pause the scan questions first, or go on with them. */
@Composable
fun ProtectDialog(entries: List<SuiteEntry>, onUpdate: () -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var been by remember { mutableStateOf(false) }
    var ask by remember { mutableStateOf(PlayProtect.ask(context)) }
    val shizuku by rememberShizuku()
    var guide by remember { mutableStateOf(false) }
    if (guide) { ShizukuDialog { guide = false; if (ShizukuInstall.state(context) == ShizukuInstall.State.READY) onUpdate() }; return }
    WonderDialog(onDismissRequest = onDismiss, title = { Text(if (been) "Ready to update" else if (entries.size == 1) "Play Protect may ask to scan it" else "Play Protect may ask ${entries.size} times") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(if (been) "If you paused Play Protect, the updates go in without its questions. App Hub reminds you to switch it on again afterwards."
                else "Google checks each new version of apps from outside the Play Store. You can pause that in Play Protect, on some phones behind the gear at the top.")
            if (!been) Text("No other app is scanned meanwhile, so switch it on again afterwards.", style = MaterialTheme.typography.bodySmall, color = wonderPalette().secondaryText)
            if (!been) ListRow(if (shizuku == ShizukuInstall.State.STOPPED) "Start Shizuku instead" else "Use Shizuku instead", subtitle = "Play Protect can stay on", icon = WonderIcons.Shield, tint = Color(0xFF3F51B5), chevron = true, onClick = { guide = true })
            SwitchRow("Show this before updates", ask, { ask = it; PlayProtect.setAsk(context, it) })
        }
    }, confirmButton = { TextButton(onClick = { if (been) onUpdate() else { been = true; PlayProtect.setRemind(context, true); PlayProtect.open(context) } }) { Text(if (been) "Update now" else "Open Play Protect") } },
        dismissButton = { TextButton(onClick = { if (been) PlayProtect.open(context) else onUpdate() }) { Text(if (been) "Open it again" else "Update anyway") } })
}

/** Shown once the updates are in, until it is dealt with. */
@Composable
fun ProtectReminder(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    if (!PlayProtect.remind || Hub.jobs.isNotEmpty() || Hub.asking.isNotEmpty()) return
    Panel(modifier) {
        ListRow("Switch Play Protect on again", subtitle = "If you paused it for the updates, turn the scanning back on", icon = WonderIcons.Shield, tint = Color(0xFFE39A12), chevron = true, onClick = { PlayProtect.open(context) })
        PanelDivider()
        ListRow("Done, or it was never off", icon = WonderIcons.CheckCircle, tint = Color(0xFF2E9E44), onClick = { PlayProtect.setRemind(context, false) })
    }
}
