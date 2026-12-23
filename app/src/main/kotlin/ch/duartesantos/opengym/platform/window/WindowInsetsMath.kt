package ch.duartesantos.opengym.platform.window

/** The portion of each system bar that overlaps the WebView, in window pixels. */
internal object WindowInsetsMath {
    fun overlapTop(barPx: Int, viewTop: Int): Int =
        maxOf(0, barPx - maxOf(0, viewTop))

    fun overlapBottom(barPx: Int, viewBottom: Int, windowHeight: Int): Int =
        maxOf(0, barPx - maxOf(0, windowHeight - viewBottom))
}
