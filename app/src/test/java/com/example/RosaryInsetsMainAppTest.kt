package com.example

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.test.*
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.models.AppLanguage
import com.example.data.models.RosaryMysteryType
import com.example.ui.AppDestination
import com.example.ui.screens.RosarySession
import com.example.ui.screens.RosarySessionStore
import com.example.ui.theme.DesignLanguage
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Narrow regression for the shared-inset hypothesis: the real MainApp frame at 800x360,
 * Lumen light, with status 24 / bottom gestures 16 / lateral gestures 32. No isolated
 * RosaryScreen: the scaffold, LumenKit and AppSupportingPaneLayout must all participate.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w800dp-h360dp-land-xhdpi")
class RosaryInsetsMainAppTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var fixture: LandscapeRealAppFixture? = null

    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        fixture?.close()
    }

    private data class Measures(
        val cut: String,
        val panelWidth: Float,
        val beadLeft: Float,
        val textLeft: Float,
        val textWidth: Float,
        val nextLeft: Float,
        val nextRight: Float,
        val nextWidth: Float,
        val nextHeight: Float,
        val nextCenterY: Float
    )

    private fun measure(cut: String?): Measures {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val resource = fixture ?: LandscapeRealAppFixture(context, AppLanguage.ES).also { fixture = it }
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        landscapeViewport(compose, compose.activity, 800, 360)
        RosarySessionStore.save(context, RosarySession.opening(0), RosaryMysteryType.JOYFUL)
        compose.runOnUiThread {
            compose.activity.setContent { resource.Content(AppDestination.ROSARY, DesignLanguage.APPLE, dark = false) }
        }
        compose.waitForIdle()
        compose.runOnUiThread { LandscapeInsetsHarness.dispatch(compose.activity, 360, cutout = cut) }
        compose.waitForIdle()
        fun box(tag: String): Rect = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
        val density = compose.activity.resources.displayMetrics.density
        val panel = box("app_supporting_panel")
        val bead = box("prayer_bead_counter")
        val text = box("prayer_content_scroll")
        val next = box("next_bead_button")
        return Measures(
            cut ?: "none", panel.width / density, bead.left / density, text.left / density, text.width / density,
            next.left / density, next.right / density, next.width / density, next.height / density, next.center.y / density
        )
    }

    @Test fun narrowLandscapeWithCutoutKeepsAllFiveTransportTargetsAccessible() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val resource = LandscapeRealAppFixture(context, AppLanguage.ES).also { fixture = it }
        landscapeViewport(compose, compose.activity, 600, 360)
        RosarySessionStore.save(context, RosarySession.opening(0).copy(rosaryStep = 1), RosaryMysteryType.JOYFUL)
        compose.runOnUiThread {
            compose.activity.setContent { resource.Content(AppDestination.ROSARY, DesignLanguage.CATHOLIC1, dark = false) }
        }
        compose.waitForIdle()
        compose.runOnUiThread { LandscapeInsetsHarness.dispatch(compose.activity, 360, cutout = "left", navbar = "right") }
        compose.waitForIdle()
        val labels = listOf("Volver al inicio", "Anterior", "Escuchar", "Siguiente", "Opciones de oración")
        labels.forEach { label ->
            compose.onNodeWithContentDescription(label).assertIsDisplayed()
                .assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
        }
        val bounds = labels.map { compose.onNodeWithContentDescription(it).getUnclippedBoundsInRoot() }
        assertTrue(bounds.zipWithNext().all { (left, right) -> left.right <= right.left })
    }

    @Test fun noDoubleLateralInsetInTheRealFrame() {
        val none = measure(null)
        val left = measure("left")
        val right = measure("right")
        val all = listOf(none, left, right)

        java.io.File("build/audit").mkdirs()
        java.io.File("build/audit/rosary_insets_mainapp.json").writeText(
            all.joinToString(prefix = "[\n", postfix = "\n]\n", separator = ",\n") { m ->
                """  {"cut":"${m.cut}","panel_width":${m.panelWidth},"bead_left":${m.beadLeft},"text_left":${m.textLeft},"text_width":${m.textWidth},"next_left":${m.nextLeft},"next_right":${m.nextRight},"next_size":[${m.nextWidth},${m.nextHeight}],"next_center_y":${m.nextCenterY}}"""
            }
        )

        all.forEach { m ->
            assertEquals("supporting panel stays 256 dp", 256f, m.panelWidth, 1f)
            assertEquals("thread x = max(safeStart, gestures) + 8 = 40", 40f, m.beadLeft, 1f)
            assertTrue("Siguiente retains at least 48 dp of width", m.nextWidth >= 48f)
            assertEquals("Single transport row with 48 dp controls", 48f, m.nextHeight, .5f)
            assertTrue("Siguiente stays above the navigation inset", m.nextCenterY + m.nextHeight / 2 <= 344.5f)
        }
        // W_L + 20 + the 4 dp spine seam; one safeStart shift, never two.
        assertEquals(280f, none.textLeft, 1f)
        assertEquals(312f, left.textLeft, 1f)
        assertEquals(280f, right.textLeft, 1f)
        assertTrue("The reader reclaimed the space from the old vertical transport", none.textWidth > 424f)
        assertEquals("left cut reserves safeStart once", 32f, none.textWidth - left.textWidth, 1f)
        assertEquals("right cut reserves safeEnd once", 32f, none.textWidth - right.textWidth, 1f)
        assertTrue("Siguiente inside the safe right edge", right.nextRight <= 768f + 1f)
    }
}
