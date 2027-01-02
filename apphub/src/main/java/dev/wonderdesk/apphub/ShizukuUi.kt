package dev.wonderdesk.apphub

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import dev.wonderdesk.shared.*
import kotlinx.coroutines.launch

/** Where Shizuku stands, kept current while it is on the screen. */
@Composable
fun rememberShizuku(): State<ShizukuInstall.State> {
    val context = LocalContext.current; val owner = LocalLifecycleOwner.current
    val state = remember { mutableStateOf(ShizukuInstall.state(context)) }
    DisposableEffect(owner) {
        val read = { state.value = ShizukuInstall.state(context) }
        val stop = ShizukuInstall.watch { Hub.scope.launch { read() } }
        val back = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) read() }
        owner.lifecycle.addObserver(back)
        onDispose { stop(); owner.lifecycle.removeObserver(back) }
    }
    return state
}

/** The row in Settings. */
@Composable
fun ShizukuRow() {
    val context = LocalContext.current
    val state by rememberShizuku()
    var guide by remember { mutableStateOf(false) }
    var on by remember(state) { mutableStateOf(state == ShizukuInstall.State.READY) }
    if (state == ShizukuInstall.State.READY || state == ShizukuInstall.State.OFF)
        SwitchRow("Install through Shizuku", on, { on = it; ShizukuInstall.setWanted(context, it) }, subtitle = if (on) "Ready. Updates go in without questions" else "Shizuku is running, but App Hub doesn't use it", icon = WonderIcons.Shield, tint = Color(0xFF3F51B5),
            help = "Shizuku lets App Hub install with the rights of ADB. When Shizuku isn't running, App Hub installs the normal way.")
    else ListRow("Install through Shizuku", subtitle = when (state) {
        ShizukuInstall.State.MISSING -> "Set it up to update without questions. No root needed"
        ShizukuInstall.State.STOPPED -> "Shizuku isn't running. Start it to update without questions"
        else -> "Shizuku is running. Allow App Hub to use it"
    }, icon = WonderIcons.Shield, tint = Color(0xFF3F51B5), chevron = true, onClick = { guide = true })
    if (state == ShizukuInstall.State.READY && ShizukuInstall.verifiesAdb(context)) { PanelDivider()
        ListRow("Still asked to scan?", subtitle = "Switch off “Verify apps over USB” in Developer options. Play Protect itself can stay on", icon = WonderIcons.Info, tint = Color(0xFF7A7F87), chevron = true,
            onClick = { context.launchSafely(Intent(android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) {} }) }
    if (guide) ShizukuDialog { guide = false }
}

/** One step at a time: get it, start it, allow it. Moves on by itself. */
@Composable
fun ShizukuDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val state by rememberShizuku()
    val (title, text, button) = when (state) {
        ShizukuInstall.State.MISSING -> Triple("1 of 3: Get Shizuku", "Shizuku is a free, open source app that lets apps you choose work with the rights of ADB. Install it from its own site or the Play Store, then come back here.", "Get Shizuku")
        ShizukuInstall.State.STOPPED -> Triple("2 of 3: Start Shizuku", "In Shizuku, choose “Start via Wireless debugging” and follow its steps: pair once, then tap Start. It usually has to be started again after the phone restarts.", "Open Shizuku")
        ShizukuInstall.State.NOT_ALLOWED -> Triple("3 of 3: Allow App Hub", "Shizuku asks whether App Hub may use it. Choose “Allow all the time”. If nothing appears, allow App Hub in Shizuku under Authorized applications.", "Ask now")
        else -> Triple("Ready", "Updates now go in through Shizuku. When it isn't running, App Hub installs the normal way.", "Done")
    }
    WonderDialog(onDismissRequest = onDismiss, title = { Text(title) }, text = { Column(Modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) { Text(text, style = MaterialTheme.typography.bodyMedium) } },
        confirmButton = { TextButton(onClick = {
            when (state) {
                ShizukuInstall.State.MISSING -> context.launchSafely(Intent(Intent.ACTION_VIEW, Uri.parse("https://shizuku.rikka.app/download/"))) {}
                ShizukuInstall.State.STOPPED -> context.packageManager.getLaunchIntentForPackage(ShizukuInstall.PACKAGE)?.let { context.launchSafely(it) {} }
                ShizukuInstall.State.NOT_ALLOWED -> ShizukuInstall.askPermission()
                else -> { ShizukuInstall.setWanted(context, true); onDismiss() }
            }
        }) { Text(button) } },
        dismissButton = if (state == ShizukuInstall.State.READY || state == ShizukuInstall.State.OFF) null else ({ TextButton(onClick = onDismiss) { Text("Not now") } }))
}
