package com.muslim.app.focus

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.muslim.app.MainActivity
import java.util.Locale

/**
 * Deep Focus accessibility service. While a Deep Focus session is running it watches which app
 * comes to the foreground and, for any package the user did not allow, shows a full-screen
 * blocking overlay and returns to the home screen. Dialer, emergency, system UI, the active
 * keyboard and MUSLIM itself are always allowed. Screen content is never read.
 */
class FocusGuardService : AccessibilityService(), SharedPreferences.OnSharedPreferenceChangeListener {

    companion object {
        @Volatile
        var connected: Boolean = false
            private set

        fun isEnabledInSettings(context: Context): Boolean {
            val expected = ComponentName(context.applicationContext, FocusGuardService::class.java)
            val enabled = runCatching {
                Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            }.getOrNull() ?: return false
            val splitter = TextUtils.SimpleStringSplitter(':')
            splitter.setString(enabled)
            while (splitter.hasNext()) {
                val component = ComponentName.unflattenFromString(splitter.next())
                if (component != null && component.packageName == expected.packageName && component.className == expected.className) {
                    return true
                }
            }
            return false
        }

        /** True only when the service is enabled in system settings AND actually connected. */
        fun isVerified(context: Context): Boolean = connected && isEnabledInSettings(context)

        fun dialerPackages(context: Context): Set<String> {
            val pm = context.packageManager
            val result = mutableSetOf<String>()
            runCatching {
                val intent = Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName?.let { result.add(it) }
            }
            runCatching {
                val intent = Intent("android.intent.action.CALL_EMERGENCY")
                pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName?.let { result.add(it) }
            }
            result.addAll(listOf("com.android.phone", "com.android.server.telecom", "com.android.emergency", "com.android.dialer"))
            return result
        }

        fun launcherPackages(context: Context): Set<String> {
            val pm = context.packageManager
            val result = mutableSetOf<String>()
            runCatching {
                val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName?.let { result.add(it) }
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY).forEach {
                    it.activityInfo?.packageName?.let { pkg -> result.add(pkg) }
                }
            }
            return result
        }

        private fun imePackages(context: Context): Set<String> {
            val result = mutableSetOf<String>()
            runCatching {
                val defaultIme = Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
                ComponentName.unflattenFromString(defaultIme.orEmpty())?.packageName?.let { result.add(it) }
            }
            return result
        }

        /** Packages that can never be blocked so calls, emergency dialing and system UI keep working. */
        fun essentialPackages(context: Context): Set<String> {
            val result = mutableSetOf(
                context.packageName,
                "android",
                "com.android.systemui",
                "com.android.phone",
                "com.android.server.telecom",
                "com.android.emergency"
            )
            result.addAll(dialerPackages(context))
            result.addAll(launcherPackages(context))
            result.addAll(imePackages(context))
            return result
        }
    }

    private var overlayView: FrameLayout? = null
    private var overlayParams: WindowManager.LayoutParams? = null
    private var overlayPackage: String = ""
    private var streakPackages: Set<String> = emptySet()
    private var essentialPackages: Set<String> = emptySet()
    private var launcherPkgs: Set<String> = emptySet()
    private var lastBlockedPkg: String = ""
    private var lastBlockedAt: Long = 0L
    private var remainingLabel: TextView? = null
    private var blockedLabel: TextView? = null
    private var titleLabel: TextView? = null
    private var badgeLabel: TextView? = null
    private var buttonLabel: Button? = null
    private var hintLabel: TextView? = null
    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            if (overlayView != null) {
                updateClock()
                handler.postDelayed(this, 500L)
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        connected = true
        essentialPackages = essentialPackages(this)
        launcherPkgs = launcherPackages(this)
        streakPackages = emptySet()
        runCatching {
            serviceInfo = serviceInfo?.apply {
                eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
                notificationTimeout = 50L
                flags = AccessibilityServiceInfo.DEFAULT
            }
        }
        getSharedPreferences(FocusPrefs.GUARD_PREFS, Context.MODE_PRIVATE)
            .registerOnSharedPreferenceChangeListener(this)
        if (!FocusPrefs.isGuardActive(this)) hideOverlay()
    }

    override fun onInterrupt() {
        // Nothing to interrupt: the service only reacts to foreground window changes.
    }

    override fun onUnbind(intent: Intent?): Boolean {
        connected = false
        cleanup()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        connected = false
        cleanup()
        super.onDestroy()
    }

    private fun cleanup() {
        runCatching {
            getSharedPreferences(FocusPrefs.GUARD_PREFS, Context.MODE_PRIVATE)
                .unregisterOnSharedPreferenceChangeListener(this)
        }
        hideOverlay()
        handler.removeCallbacksAndMessages(null)
    }

    override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences?, key: String?) {
        if (key == "active" || key == null) {
            if (!FocusPrefs.isGuardActive(this)) hideOverlay()
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString()?.takeIf { it.isNotBlank() } ?: return
        val now = System.currentTimeMillis()
        if (!FocusPrefs.isGuardActive(this, now)) {
            hideOverlay()
            return
        }
        if (pkg == packageName) {
            // Only hide for MUSLIM's own activity windows. Events caused by our overlay view itself
            // also carry our package name and must not dismiss the overlay right after it appears.
            val cls = event.className?.toString().orEmpty()
            if (cls.contains("Activity")) hideOverlay()
            return
        }
        val customAllowed = FocusPrefs.guardAllowedPackages(this)
        // Allowed apps and the dialer dismiss the overlay.
        if (pkg in customAllowed || pkg in dialerPackages(this)) {
            hideOverlay()
            return
        }
        // The home screen is reachable again after a blocked app was sent home: dismiss the overlay
        // so the user can open MUSLIM, an allowed app, or the dialer. Launching any other app while
        // the session is active is intercepted again.
        if (pkg in launcherPkgs) {
            hideOverlay()
            return
        }
        // Remaining essential packages (system UI, keyboards, our own package) are never blocked.
        if (pkg in essentialPackages) return
        blockPackage(pkg, now)
    }

    private fun blockPackage(pkg: String, now: Long) {
        if (pkg != lastBlockedPkg || now - lastBlockedAt > 1500L) {
            FocusPrefs.incrementBlockedCount(this)
            lastBlockedPkg = pkg
            lastBlockedAt = now
        }
        showOverlay(pkg)
        performGlobalAction(GLOBAL_ACTION_HOME)
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()

    private fun labelFor(pkg: String): String = runCatching {
        val info = packageManager.getApplicationInfo(pkg, 0)
        packageManager.getApplicationLabel(info).toString()
    }.getOrDefault(pkg)

    private fun showOverlay(pkg: String) {
        val arabic = FocusPrefs.guardArabic(this)
        if (overlayView == null) buildOverlay(arabic)
        val view = overlayView ?: return
        titleLabel?.text = if (arabic) "ابقَ مركّزًا" else "Stay focused"
        badgeLabel?.text = if (arabic) "التركيز العميق" else "DEEP FOCUS"
        buttonLabel?.text = if (arabic) "العودة إلى التركيز" else "Return to focus"
        hintLabel?.text = if (arabic) {
            "التطبيقات المشتتة متوقفة حتى تنتهي الجلسة.\nيمكنك إنهاء الجلسة من داخل التطبيق."
        } else {
            "Distracting apps stay paused until the session ends.\nYou can end the session from inside MUSLIM."
        }
        if (overlayPackage != pkg) {
            overlayPackage = pkg
            val name = labelFor(pkg)
            blockedLabel?.text = if (arabic) "تم إيقاف $name مؤقتًا" else "$name is paused right now"
        }
        updateClock()
        if (overlayView?.parent == null) {
            runCatching {
                val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
                val params = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                        WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED,
                    PixelFormat.TRANSLUCENT
                ).apply { gravity = Gravity.TOP or Gravity.START }
                overlayParams = params
                wm.addView(view, params)
            }.onFailure {
                overlayView = null
                return
            }
            handler.removeCallbacks(ticker)
            handler.post(ticker)
        }
    }

    private fun hideOverlay() {
        handler.removeCallbacks(ticker)
        val view = overlayView
        if (view != null) {
            runCatching {
                if (view.parent != null) {
                    (getSystemService(Context.WINDOW_SERVICE) as WindowManager).removeView(view)
                }
            }
        }
        overlayView = null
        overlayParams = null
        overlayPackage = ""
    }

    private fun updateClock() {
        val deadline = FocusPrefs.guardDeadline(this)
        val left = (deadline - System.currentTimeMillis()).coerceAtLeast(0L)
        val arabic = FocusPrefs.guardArabic(this)
        val text = String.format(Locale.US, "%02d:%02d", (left / 60_000L).toInt(), ((left % 60_000L) / 1000L).toInt())
        remainingLabel?.text = if (arabic) "متبقٍ $text" else "$text remaining"
        if (left <= 0L) hideOverlay()
    }

    private inner class OverlayRoot(context: Context) : FrameLayout(context) {
        override fun dispatchKeyEvent(event: KeyEvent): Boolean {
            if (event.keyCode == KeyEvent.KEYCODE_BACK || event.keyCode == KeyEvent.KEYCODE_ESCAPE) return true
            return super.dispatchKeyEvent(event)
        }
    }

    private fun buildOverlay(arabic: Boolean) {
        val root = OverlayRoot(this)
        val bg = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(
            Color.parseColor("#070C18"), Color.parseColor("#131A38"), Color.parseColor("#2A1D5C")
        ))
        root.background = bg
        if (arabic) root.layoutDirection = View.LAYOUT_DIRECTION_RTL

        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(30), dp(24), dp(30), dp(24))
        }
        root.addView(column, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))

        val badge = TextView(this).apply {
            text = if (arabic) "التركيز العميق" else "DEEP FOCUS"
            setTextColor(Color.parseColor("#B9C7FF"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.12f
            gravity = Gravity.CENTER
        }
        column.addView(badge)
        badgeLabel = badge

        val title = TextView(this).apply {
            text = if (arabic) "ابقَ مركّزًا" else "Stay focused"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 34f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, dp(14), 0, dp(8))
        }
        column.addView(title)
        titleLabel = title

        val blocked = TextView(this).apply {
            setTextColor(Color.parseColor("#F5C15A"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            gravity = Gravity.CENTER
        }
        column.addView(blocked)
        blockedLabel = blocked

        val remaining = TextView(this).apply {
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 52f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, dp(6))
        }
        column.addView(remaining)
        remainingLabel = remaining

        val ring = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(2).toFloat()
                setColor(Color.parseColor("#8EA8FF"))
            }
        }
        column.addView(ring, LinearLayout.LayoutParams(dp(80), dp(4)).apply {
            topMargin = dp(6); bottomMargin = dp(28); gravity = Gravity.CENTER_HORIZONTAL
        })

        val button = Button(this).apply {
            text = if (arabic) "العودة إلى التركيز" else "Return to focus"
            isAllCaps = false
            setTextColor(Color.parseColor("#0A1633"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(18).toFloat()
                setColor(Color.parseColor("#8EA8FF"))
            }
            setPadding(dp(28), dp(16), dp(28), dp(16))
            stateListAnimator = null
            setOnClickListener {
                val intent = Intent(this@FocusGuardService, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(MainActivity.EXTRA_OPEN_FOCUS, true)
                }
                runCatching { startActivity(intent) }
                hideOverlay()
            }
        }
        column.addView(button)
        buttonLabel = button

        val hint = TextView(this).apply {
            setTextColor(Color.parseColor("#AAB6D1"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            gravity = Gravity.CENTER
            setLineSpacing(dp(4).toFloat(), 1f)
            setPadding(0, dp(26), 0, 0)
        }
        column.addView(hint)
        hintLabel = hint

        overlayView = root
    }
}

/** UI-facing helpers for Deep Focus protection and the allowed-apps picker. */
data class InstalledAppInfo(
    val packageName: String,
    val label: String,
    val icon: Drawable?
)

object FocusProtection {
    fun accessibilityEnabled(context: Context): Boolean = FocusGuardService.isEnabledInSettings(context)
    fun serviceConnected(): Boolean = FocusGuardService.connected
    fun isVerified(context: Context): Boolean = FocusGuardService.isVerified(context)
    fun isActivelyBlocking(context: Context, now: Long = System.currentTimeMillis()): Boolean =
        isVerified(context) && FocusPrefs.isGuardActive(context, now)

    fun loadLaunchableApps(context: Context): List<InstalledAppInfo> {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION")
        val resolved = runCatching { pm.queryIntentActivities(mainIntent, 0) }.getOrDefault(emptyList())
        val essential = FocusGuardService.essentialPackages(context)
        val launcher = FocusGuardService.launcherPackages(context)
        return resolved
            .mapNotNull { info ->
                val activity = info.activityInfo ?: return@mapNotNull null
                val pkg = activity.packageName ?: return@mapNotNull null
                if (pkg == context.packageName || pkg in essential || pkg == "android") return@mapNotNull null
                InstalledAppInfo(pkg, info.loadLabel(pm)?.toString() ?: pkg, runCatching { info.loadIcon(pm) }.getOrNull())
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
    }

    fun openAccessibilitySettings(context: Context) {
        runCatching {
            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure {
            runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
    }
}
