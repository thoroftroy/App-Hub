package dev.wonderdesk.shared

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Binder
import android.os.IBinder
import android.os.Parcel
import android.provider.Settings
import android.util.Log
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import rikka.shizuku.Shizuku

/**
 * Installs updates with the rights of ADB, through Shizuku, an app you set up and start yourself. Installs made this way need no tap. Used only while
 * Shizuku runs and you allowed App Hub in it; otherwise everything goes the normal way.
 */
object ShizukuInstall {
    enum class State { MISSING, STOPPED, NOT_ALLOWED, OFF, READY }
    const val PACKAGE = "moe.shizuku.privileged.api"
    private const val ASK = 71
    private fun prefs(c: Context) = c.getSharedPreferences("suite-updates", Context.MODE_PRIVATE)
    fun wanted(c: Context) = prefs(c).getBoolean("useShizuku", true)
    fun setWanted(c: Context, on: Boolean) = prefs(c).edit().putBoolean("useShizuku", on).apply()

    private fun alive() = runCatching { Shizuku.pingBinder() && !Shizuku.isPreV11() }.getOrDefault(false)
    private fun installed(c: Context) = runCatching { c.packageManager.getPackageInfo(PACKAGE, 0); true }.getOrDefault(false)

    fun state(c: Context): State = when {
        !alive() -> if (installed(c)) State.STOPPED else State.MISSING
        runCatching { Shizuku.checkSelfPermission() }.getOrDefault(PackageManager.PERMISSION_DENIED) != PackageManager.PERMISSION_GRANTED -> State.NOT_ALLOWED
        !wanted(c) -> State.OFF
        else -> State.READY
    }

    /** Shows Shizuku's own question. */
    fun askPermission() { runCatching { Shizuku.requestPermission(ASK) }.onFailure { Log.w("AppHub", "Shizuku didn't take the question", it) } }

    /** Calls [changed] when Shizuku starts, stops or answers. Returns what undoes it. */
    fun watch(changed: () -> Unit): () -> Unit {
        val got = Shizuku.OnBinderReceivedListener { changed() }; val lost = Shizuku.OnBinderDeadListener { changed() }; val said = Shizuku.OnRequestPermissionResultListener { _, _ -> changed() }
        Shizuku.addBinderReceivedListenerSticky(got); Shizuku.addBinderDeadListener(lost); Shizuku.addRequestPermissionResultListener(said)
        return { Shizuku.removeBinderReceivedListener(got); Shizuku.removeBinderDeadListener(lost); Shizuku.removeRequestPermissionResultListener(said) }
    }

    /** Android's "Verify apps over USB" (developer options), which also covers installs like these. */
    fun verifiesAdb(c: Context) = runCatching { Settings.Global.getInt(c.contentResolver, "verifier_verify_adb_installs", 1) != 0 }.getOrDefault(true)

    private var helper: IBinder? = null
    private fun helper(c: Context): IBinder? {
        helper?.let { if (it.pingBinder()) return it }
        val latch = CountDownLatch(1); var got: IBinder? = null
        val link = object : ServiceConnection {
            override fun onServiceConnected(n: ComponentName?, b: IBinder?) { got = b; latch.countDown() }
            override fun onServiceDisconnected(n: ComponentName?) { synchronized(this@ShizukuInstall) { helper = null } }
        }
        val version = c.packageManager.getPackageInfo(c.packageName, 0).longVersionCode.toInt()
        Shizuku.bindUserService(Shizuku.UserServiceArgs(ComponentName(c.packageName, ShellInstaller::class.java.name)).daemon(false).processNameSuffix("install").tag("install").debuggable(false).version(version), link)
        latch.await(15, TimeUnit.SECONDS)
        return got?.takeIf { it.pingBinder() }.also { helper = it }
    }

    /** Blocking, never on the main thread. Null when this way isn't available, so the normal one is used; a refusal by Android is a result, not null. */
    @Synchronized
    fun install(c: Context, file: File, label: String): SilentInstall.Result? {
        if (!wanted(c)) return null
        // In a process that has only just started (a background check) Shizuku says hello a moment later.
        if (!alive()) { if (!installed(c)) return null; for (i in 0 until 15) { Thread.sleep(200); if (alive()) break } }
        state(c).let { if (it != State.READY) { Log.i("AppHub", "$label goes the normal way: Shizuku is $it"); return null } }
        var handedOver = false
        return try {
            val b = helper(c) ?: run { Log.w("AppHub", "$label goes the normal way: Shizuku didn't start the helper"); return null }
            call(b, ShellInstaller.BEGIN) { writeString(c.packageName); writeLong(file.length()) }
            file.inputStream().use { s -> val buf = ByteArray(256 * 1024); while (true) { val n = s.read(buf); if (n < 0) break; call(b, ShellInstaller.WRITE) { writeByteArray(buf, 0, n) } } }
            handedOver = true
            val said = call(b, ShellInstaller.FINISH) {}
            if (said.lineSequence().any { it.trim() == "Success" }) SilentInstall.Result(true, null)
            else { Log.w("AppHub", "$label through Shizuku: $said"); SilentInstall.Result(false, "$label: " + reason(said)) }
        } catch (e: Exception) {
            Log.w("AppHub", "$label: Shizuku stopped answering", e); helper = null
            if (handedOver) SilentInstall.Result(false, "$label: Shizuku stopped before the install was done. Try again") else null
        }
    }

    /** One line out of what Android said: "Failure [WHY]", or the message of an error. */
    private fun reason(said: String): String = (Regex("Failure \\[(.*)]").find(said)?.groupValues?.get(1) ?: Regex("(?m)^\\S*(?:Exception|Error): (.*)$").find(said)?.groupValues?.get(1)
        ?: said.lineSequence().firstOrNull { it.isNotBlank() } ?: "not installed").trim().take(160)

    private fun call(b: IBinder, code: Int, fill: Parcel.() -> Unit): String {
        val d = Parcel.obtain(); val r = Parcel.obtain()
        try { d.writeInterfaceToken(ShellInstaller.NAME); d.fill(); check(b.transact(code, d, r, 0)) { "no answer" }; r.readException(); return r.readString().orEmpty() } finally { d.recycle(); r.recycle() }
    }
}

/**
 * Runs in a process of its own that Shizuku starts as the shell user, and can do one thing: hand an APK to Android's package installer. Shizuku gives it only to
 * App Hub, which has checked the package and its signature before.
 */
class ShellInstaller : Binder() {
    private var pm: Process? = null
    override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
        if (code == DESTROY) { runCatching { pm?.outputStream?.close() }; System.exit(0) }
        if (code != BEGIN && code != WRITE && code != FINISH) return super.onTransact(code, data, reply, flags)
        data.enforceInterface(NAME)
        val said = try { handle(code, data) } catch (e: Exception) { pm?.destroy(); pm = null; reply?.writeException(IllegalStateException(e.message)); return true }
        reply?.writeNoException(); reply?.writeString(said)
        return true
    }

    @Synchronized private fun handle(code: Int, data: Parcel): String = when (code) {
        BEGIN -> {
            pm?.destroy()
            val by = data.readString()!!; val size = data.readLong(); val user = getCallingUid() / 100_000
            require(by.matches(Regex("[A-Za-z0-9_.]+")))
            // For this user only, and with App Hub as the installer, so it also keeps the right to update without Shizuku.
            pm = ProcessBuilder("/system/bin/pm", "install", "-r", "--user", "$user", "-i", by, "-S", "$size").redirectErrorStream(true).start(); ""
        }
        // When pm has already given up, its own words (read at the end) say why.
        WRITE -> { val part = data.createByteArray()!!; runCatching { pm!!.outputStream.write(part) }; "" }
        else -> { val p = pm!!; runCatching { p.outputStream.close() }; val out = p.inputStream.bufferedReader().readText().trim(); p.waitFor(); pm = null; out }
    }

    companion object {
        const val NAME = "dev.wonderdesk.shared.ShellInstaller"
        const val BEGIN = 1; const val WRITE = 2; const val FINISH = 3
        /** Fixed by Shizuku: end this process. */
        const val DESTROY = 16777115
    }
}
