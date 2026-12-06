package com.example.ui.components

import android.app.Activity
import android.content.ContextWrapper
import android.view.Window
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import java.util.WeakHashMap

private data class WindowProtection(val wasSecure: Boolean, var users: Int)

// Compose effects run on the main thread. Several active surfaces may share the activity window.
private val protectedWindows = WeakHashMap<Window, WindowProtection>()

/** Block system screenshots and previews while private content is visible in this window. */
@Composable
internal fun SecureWindow(enabled: Boolean = true) {
    val view = LocalView.current
    val window = (view.parent as? DialogWindowProvider)?.window
        ?: generateSequence(view.context) { (it as? ContextWrapper)?.baseContext }
            .filterIsInstance<Activity>().firstOrNull()?.window

    DisposableEffect(window, enabled) {
        if (window == null || !enabled) return@DisposableEffect onDispose {}
        val flag = WindowManager.LayoutParams.FLAG_SECURE
        val protection = protectedWindows.getOrPut(window) {
            WindowProtection(window.attributes.flags and flag != 0, 0)
        }
        protection.users++
        window.addFlags(flag)
        onDispose {
            protection.users--
            if (protection.users == 0) {
                protectedWindows.remove(window)
                if (!protection.wasSecure) window.clearFlags(flag)
            }
        }
    }
}
