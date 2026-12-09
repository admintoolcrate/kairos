package app.kairos.lock

import android.app.Activity
import android.view.WindowManager

/**
 * "Hide in recent apps": blanks Kairos's preview in the app switcher and blocks screenshots.
 * Always on while the app lock is on. Applied after the first frame, from cached settings, so
 * it never slows panic help down.
 */
fun Activity.hideScreen(on: Boolean) {
    if (on) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
    else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
}
