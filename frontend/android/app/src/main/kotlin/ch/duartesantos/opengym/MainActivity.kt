package ch.duartesantos.opengym

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.webkit.WebView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import ch.duartesantos.opengym.platform.channel.ChannelPlugin
import ch.duartesantos.opengym.platform.window.WebViewScripts
import ch.duartesantos.opengym.platform.window.WindowInsetsMath
import com.getcapacitor.BridgeActivity
import com.getcapacitor.Plugin
import com.getcapacitor.WebViewListener

private const val PRIVACY_URL = "https://opengym.ch/privacy"

/** Capacitor host. Native feature implementations remain in their respective plugins. */
class MainActivity : BridgeActivity() {
    private var barTop = -1f
    private var barBottom = -1f
    private var barTopPx = -1
    private var barBottomPx = -1
    private var keyboard = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        registerPlugin(HealthConnectPlugin::class.java)
        registerPlugin(ChannelPlugin::class.java)
        FlavorPlugins.register(this)
        registerPlugin(PrintPlugin::class.java)
        registerPlugin(SaveImagePlugin::class.java)
        registerPlugin(RestAlertPlugin::class.java)
        registerPlugin(LiveActivityPlugin::class.java)
        registerPlugin(BackupFolderPlugin::class.java)
        registerPlugin(BarIconsPlugin::class.java)
        registerPlugin(DeviceAuthPlugin::class.java)
        registerPlugin(OidcBrowserPlugin::class.java)
        registerPlugin(AnimationPacksPlugin::class.java)
        registerPlugin(NudgeCheckPlugin::class.java)
        registerPlugin(GymReminderPlugin::class.java)
        registerPlugin(AppIconPlugin::class.java)
        registerPlugin(NfcTagsPlugin::class.java)
        registerPlugin(WidgetBridgePlugin::class.java)
        registerPlugin(WatchBridgePlugin::class.java)
        registerPlugin(OrientationPlugin::class.java)
        registerPlugin(ReminderSoundPlugin::class.java)
        registerPlugin(TextScalePlugin::class.java)
        OrientationPlugin.applySaved(this)
        super.onCreate(savedInstanceState)
        AccentTheme.apply(this)
        passSystemBarsToPage()
        getBridge()?.webView?.apply {
            overScrollMode = View.OVER_SCROLL_NEVER
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val action = intent.action
        if (action != "androidx.health.ACTION_SHOW_PERMISSIONS_RATIONALE" &&
            action != "android.intent.action.VIEW_PERMISSION_USAGE"
        ) return
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            // The app remains usable when no browser is installed.
        }
    }

    /** Called by the flavor-specific plugin registrar. */
    fun registerFlavorPlugin(plugin: Class<out Plugin>) {
        registerPlugin(plugin)
    }

    private fun passSystemBarsToPage() {
        val currentBridge = getBridge() ?: return
        val web = currentBridge.webView ?: return
        val holder = web.parent as? View ?: return
        // Listen on the parent so the WebView can retain its own insets listener.
        ViewCompat.setOnApplyWindowInsetsListener(holder) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            barTopPx = bars.top
            barBottomPx = bars.bottom
            val density = view.resources.displayMetrics.density
            val kb = if (Build.VERSION.SDK_INT < 35) 0f else {
                coveredByKeyboard(view, insets.getInsets(WindowInsetsCompat.Type.ime()).bottom) / density
            }
            val changed = kb != keyboard
            keyboard = kb
            applyBars(web)
            if (changed) web.evaluateJavascript(WebViewScripts.keyboard(keyboard), null)
            ViewCompat.onApplyWindowInsets(view, insets)
        }
        holder.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> applyBars(web) }
        currentBridge.addWebViewListener(object : WebViewListener() {
            override fun onPageLoaded(view: WebView) {
                barTop = -1f
                barBottom = -1f
                applyBars(view)
                view.evaluateJavascript(WebViewScripts.keyboard(keyboard), null)
            }
        })
        ViewCompat.requestApplyInsets(holder)
    }

    private fun coveredByKeyboard(view: View, imeBottom: Int): Int {
        if (imeBottom <= 0) return 0
        val at = IntArray(2)
        view.getLocationInWindow(at)
        val below = view.rootView.height - (at[1] + view.height)
        return maxOf(0, imeBottom - maxOf(0, below))
    }

    private fun applyBars(web: WebView) {
        if (barTopPx < 0 || barBottomPx < 0) return
        val at = IntArray(2)
        web.getLocationInWindow(at)
        val windowHeight = web.rootView.height
        val density = web.resources.displayMetrics.density
        val top = WindowInsetsMath.overlapTop(barTopPx, at[1]) / density
        val bottom = if (windowHeight > 0) {
            WindowInsetsMath.overlapBottom(barBottomPx, at[1] + web.height, windowHeight) / density
        } else 0f
        if (top == barTop && bottom == barBottom) return
        barTop = top
        barBottom = bottom
        web.evaluateJavascript(WebViewScripts.bars(top, bottom), null)
    }
}
