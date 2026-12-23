package ch.duartesantos.opengym.platform.channel

import ch.duartesantos.opengym.BuildConfig
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin

/** Reports the build channel and whether background location is available. */
@CapacitorPlugin(name = "Channel")
class ChannelPlugin : Plugin() {
    @PluginMethod
    fun get(call: PluginCall) {
        val result = JSObject().apply {
            put("channel", BuildConfig.CHANNEL)
            put("backgroundLocation", BuildConfig.BACKGROUND_LOCATION)
        }
        call.resolve(result)
    }
}
