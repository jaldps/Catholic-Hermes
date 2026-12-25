package com.example.ui.components

import android.content.Context
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.intl.LocaleList
import com.example.data.models.AppLanguage
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles

private const val PREFS = "latin_text"
private const val SHOWN = "shown"

/** One choice for the prayers and the Rosary: whoever prays in Latin finds it already open everywhere. */
internal class LatinChoice private constructor(private val context: Context) {
    private val prefs get() = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val state: MutableState<Boolean> = mutableStateOf(prefs.getBoolean(SHOWN, false))
    val shown: Boolean get() = state.value
    fun toggle() {
        state.value = !state.value
        prefs.edit().putBoolean(SHOWN, state.value).apply()
    }

    companion object {
        @Volatile private var instance: LatinChoice? = null
        fun of(context: Context): LatinChoice = instance ?: synchronized(this) {
            instance ?: LatinChoice(context.applicationContext).also { instance = it }
        }
    }
}

@Composable
internal fun rememberLatinChoice(): LatinChoice {
    val context = LocalContext.current
    return remember(context) { LatinChoice.of(context) }
}

@Composable
internal fun LatinToggle(choice: LatinChoice, language: AppLanguage, tag: String) {
    AppSecondaryCapsule(
        when (language) {
            AppLanguage.ES -> if (choice.shown) "Ocultar latín" else "Ver latín"
            AppLanguage.EN -> if (choice.shown) "Hide Latin" else "Show Latin"
            AppLanguage.PT -> if (choice.shown) "Ocultar latim" else "Ver latim"
        },
        onClick = choice::toggle, tag = tag
    )
}

/** Latin under or beside the prayer: the reading face in the quieter ink, marked as Latin for the screen reader. */
@Composable
internal fun LatinText(text: String, modifier: Modifier = Modifier, style: TextStyle = LocalAppTextStyles.current.reading) {
    // Without «locl» off, EB Garamond would print every u as v once the text is marked as Latin.
    Text(AnnotatedString(text, SpanStyle(localeList = LocaleList("la"))), style = style.copy(fontFeatureSettings = "'locl' 0"),
        color = LocalAppDesign.current.palette.textSecondary, modifier = modifier)
}
