package com.example.screenshots

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.landscapeCapture
import com.example.landscapeViewport
import com.example.data.models.AppLanguage
import com.example.ui.AppDestination
import com.example.ui.design.AppIconSlot
import com.example.ui.design.AppIcons
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppNavItem
import com.example.ui.design.AppScaffold
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Actual dock and actual 24dp vectors; no personal state or data. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h640dp-xhdpi")
class T071IconRevisionShotsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun capture(dark: Boolean) {
        if (System.getProperty("shots.only") !in setOf("t071icons", "t071revision")) return
        val active = mutableIntStateOf(0)
        landscapeViewport(compose, compose.activity, 411, 640)
        compose.setContent {
            SanctaFidesTheme(darkModeSetting = if (dark) "DARK" else "LIGHT", reduceMotion = true, dockIconTint = "THEME") {
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    val items = AppDestination.tabs.map { d ->
                        val (outline, solid) = AppIcons.pair(d.iconSlot)
                        AppNavItem(d.tabLabel(AppLanguage.ES), outline, solid, d.tag, d.compactTabLabel(AppLanguage.ES))
                    }
                    AppScaffold("", items, active.intValue, { active.intValue = it }) { insets ->
                        val p = LocalAppDesign.current.palette
                        Column(Modifier.padding(insets).padding(top = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp)) {
                            AppListGroup {
                                AppListRow("Santos", leadingIcon = AppIcons.pair(AppIconSlot.SAINTS).first)
                            }
                            for ((label, slot) in listOf("Leer" to AppIconSlot.BIBLE, "Santos" to AppIconSlot.SAINTS)) {
                                val (outline, solid) = AppIcons.pair(slot)
                                Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Text(label, color = p.textPrimary)
                                    Icon(outline, null, tint = p.brand, modifier = Modifier.size(24.dp))
                                    Icon(solid, null, tint = p.brand, modifier = Modifier.size(24.dp))
                                    Icon(outline, null, tint = p.brand, modifier = Modifier.size(48.dp))
                                    Icon(solid, null, tint = p.brand, modifier = Modifier.size(48.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        compose.waitForIdle()
        val suffix = if (dark) "noche" else "dia"
        fun shot(state: String) = landscapeCapture(compose, compose.activity, 411, 640,
            File("build/screenshots/t071/revision-1/iconos/leer_${state}_$suffix.png"))
        shot("inactivo")
        compose.runOnIdle { active.intValue = AppDestination.tabs.indexOf(AppDestination.BIBLE) }
        compose.waitForIdle()
        shot("activo")
    }

    @Test fun dia() = capture(false)
    @Test fun noche() = capture(true)
}
