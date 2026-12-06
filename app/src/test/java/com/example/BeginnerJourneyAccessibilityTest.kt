package com.example

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.semantics.SemanticsProperties
import com.example.data.models.AppLanguage
import com.example.ui.screens.BeginnerJourneyScreen
import com.example.ui.screens.BeginnerJourneyStore
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h780dp-xhdpi")
class BeginnerJourneyAccessibilityTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun bothSourceLinksAnnounceThatTheyOpenInTheBrowser() {
        // The first Mass step cites both the Catechism and the Code of Canon Law.
        BeginnerJourneyStore(compose.activity).advance(3)
        compose.setContent {
            SanctaFidesTheme(reduceMotion = true, fontScale = 1.3f) {
                BeginnerJourneyScreen(AppLanguage.ES, onOpenBible = {}, onOpenPrayer = {}, onOpenParishes = {})
            }
        }
        val screen = compose.onNodeWithTag("beginner_journey_screen")
        val links = mapOf(
            "journey_source" to "Consultar el Catecismo",
            "journey_canon_source" to "Consultar el Código"
        )
        for ((tag, label) in links) {
            screen.performScrollToNode(hasTestTag(tag))
            compose.onNodeWithTag(tag).assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.ContentDescription,
                    listOf("$label. Se abre en el navegador")
                )
            )
        }
    }
}
