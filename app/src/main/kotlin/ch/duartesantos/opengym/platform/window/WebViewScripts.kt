package ch.duartesantos.opengym.platform.window

/** CSS variables and events consumed by the Capacitor web application. */
internal object WebViewScripts {
    fun bars(top: Float, bottom: Float): String =
        "(function(e){if(!e)return;" +
            "e.style.setProperty('--native-sat','" + top.toString() + "px');" +
            "e.style.setProperty('--native-sab','" + bottom.toString() + "px')" +
            "})(document.documentElement)"

    fun keyboard(height: Float): String {
        val px = height.toString()
        return "(function(e){if(!e)return;" +
            "e.style.setProperty('--native-kb','" + px + "px');" +
            "if(" + px + ">0)e.setAttribute('data-native-kb','');else e.removeAttribute('data-native-kb');" +
            "window.dispatchEvent(new CustomEvent('opengym:native-keyboard',{detail:{height:" + px + "}}))" +
            "})(document.documentElement)"
    }
}
