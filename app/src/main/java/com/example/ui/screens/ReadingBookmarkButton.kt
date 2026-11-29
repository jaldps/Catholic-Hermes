package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.example.data.bookmarks.ReadingBookmark
import com.example.data.bookmarks.ReadingBookmarkCodec
import com.example.data.bookmarks.ReadingReference
import com.example.data.models.AppLanguage
import com.example.data.persistence.PersonalDataCommands
import com.example.data.prefs.UserPreferencesStore
import com.example.ui.design.AppActionBarItem
import com.example.ui.design.AppIconSlot
import com.example.ui.design.AppIcons
import com.example.ui.design.LocalPreferencesStore

@Composable
internal fun ReadingBookmarkButton(reference: ReadingReference, title: String, language: AppLanguage) {
    val context = LocalContext.current
    val store = LocalPreferencesStore.current ?: remember(context) { UserPreferencesStore(context.applicationContext) }
    val snapshot by store.readingBookmarks.collectAsState(initial = null)
    val saved = snapshot?.entries?.any { it.reference.key == reference.key } == true
    val command = "preferences:${ReadingBookmarkCodec.preferenceKey(reference)}"
    val states by PersonalDataCommands.states.collectAsState()
    val state = states[command]
    val (outline, filled) = AppIcons.pair(AppIconSlot.BOOKMARKS)
    AppActionBarItem(
        icon = if (saved) filled else outline,
        contentDescription = if (saved) language.pick3("Quitar marcador", "Remove bookmark", "Remover marcador")
            else language.pick3("Marcar", "Bookmark", "Marcar"),
        onClick = {
            PersonalDataCommands.submit(command) {
                if (saved) store.removeReadingBookmark(reference)
                else store.saveReadingBookmark(ReadingBookmark(reference, title, System.currentTimeMillis()))
            }
        },
        tag = "reader_bookmark_toggle",
        modifier = Modifier.semantics {
            stateDescription = if (saved) language.pick3("Marcado", "Bookmarked", "Marcado")
                else language.pick3("Sin marcar", "Not bookmarked", "Não marcado")
        },
        enabled = snapshot?.available == true && state?.status != PersonalDataCommands.Status.SAVING
    )
}
