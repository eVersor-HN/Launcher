package com.eversorhn.laun.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Link between the home screen and [LauncherLiveWallpaper] (same process).
 *
 * When Launcher's own live wallpaper is Android's wallpaper, the home screen stops drawing its own
 * copy of the scene and lets the wallpaper show through instead. There is then only ONE scene:
 * Android's home gesture (which shrinks the launcher window for a moment and shows the wallpaper
 * behind it) no longer reveals a second scene with other positions and another clock, and the
 * scene is drawn once instead of twice.
 */
object WallpaperBridge {
    /** True while Launcher's live wallpaper is Android's home wallpaper. */
    var liveWallpaperActive by mutableStateOf(false)

    /** Wallpaper engines of this process currently on screen. If none shows up shortly after the
     *  home screen appears, Android has dropped the wallpaper (seen after an app update) and the
     *  home screen draws the scene itself again instead of showing black — see LauncherScreen. */
    var visibleEngines by mutableIntStateOf(0)

    /** Slider values while they are dragged in Settings (not yet saved) — the wallpaper reads
     *  them so the background follows the finger. Null = use the saved settings. */
    @Volatile var previewOpacity: Int? = null
    @Volatile var previewIntensity: Int? = null
    @Volatile var previewEffectSize: Int? = null

    /** 0..1 — extra dim while the tile grid is open (the home screen used to draw this itself). */
    @Volatile var homeDim = 1f

    /** True while an opaque screen of Launcher's own (the PHONE screen) covers the home screen:
     *  the wallpaper behind it can't be seen, so it pauses instead of drawing for nobody. */
    @Volatile var homeCovered = false

    /** True while the home screen is in front — the wallpaper may then run at the full FRAME RATE. */
    @Volatile var homeVisible = false

    fun refresh(context: Context) {
        liveWallpaperActive = runCatching {
            android.app.WallpaperManager.getInstance(context).wallpaperInfo?.packageName == context.packageName
        }.getOrDefault(false)
    }
}
