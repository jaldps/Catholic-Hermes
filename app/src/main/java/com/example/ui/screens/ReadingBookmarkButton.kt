package com.example.ui.screens

import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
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
import com.example.ui.theme.LocalAppDesign
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow

internal sealed interface BookmarkNotice {
    data object Saved : BookmarkNotice
    data class Removed(val bookmark: ReadingBookmark) : BookmarkNotice
    data object Restored : BookmarkNotice
}

internal val LocalBookmarkNotice = staticCompositionLocalOf<(BookmarkNotice) -> Unit> { {} }

@Composable
internal fun BookmarkNoticeHost(
    notices: Channel<BookmarkNotice>,
    language: AppLanguage,
    store: UserPreferencesStore,
    onOpenList: () -> Unit,
    modifier: Modifier = Modifier
) {
    val host = remember(notices) { SnackbarHostState() }
    val palette = LocalAppDesign.current.palette
    val openList by rememberUpdatedState(onOpenList)
    LaunchedEffect(notices, language) {
        notices.receiveAsFlow().collectLatest { notice ->
            val (message, action) = when (notice) {
                BookmarkNotice.Saved -> language.pick3("Marcado", "Bookmarked", "Marcado") to
                    language.pick3("Ver", "View", "Ver")
                is BookmarkNotice.Removed -> language.pick3("Marcador quitado", "Bookmark removed", "Marcador removido") to
                    language.pick3("Deshacer", "Undo", "Desfazer")
                BookmarkNotice.Restored -> language.pick3("Marcador restaurado", "Bookmark restored", "Marcador restaurado") to null
            }
            val result = host.showSnackbar(
                message = message,
                actionLabel = action,
                duration = if (action == null) SnackbarDuration.Short else SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) when (notice) {
                BookmarkNotice.Saved -> openList()
                is BookmarkNotice.Removed -> PersonalDataCommands.submit(bookmarkCommand(notice.bookmark.reference)) {
                    store.saveReadingBookmark(notice.bookmark, onlyIfMissing = true)
                    notices.trySend(BookmarkNotice.Restored)
                }
                BookmarkNotice.Restored -> Unit
            }
        }
    }
    SnackbarHost(host, modifier) { data ->
        Snackbar(
            snackbarData = data,
            modifier = Modifier.testTag("bookmark_notice"),
            containerColor = palette.glassStrong,
            contentColor = palette.textPrimary,
            actionColor = palette.textPrimary
        )
    }
}

internal fun bookmarkCommand(reference: ReadingReference): String =
    "preferences:${ReadingBookmarkCodec.preferenceKey(reference)}"

internal fun removeBookmark(
    store: UserPreferencesStore,
    reference: ReadingReference,
    onNotice: (BookmarkNotice) -> Unit
) {
    PersonalDataCommands.submit(bookmarkCommand(reference)) {
        store.removeReadingBookmark(reference)?.let { onNotice(BookmarkNotice.Removed(it)) }
    }
}

@Composable
internal fun ReadingBookmarkButton(
    reference: ReadingReference,
    targetLabel: String,
    title: String,
    language: AppLanguage,
    savedTargetLabel: ((ReadingReference) -> String)? = null,
    bookmarkAtTap: (() -> Pair<ReadingReference, String>)? = null
) {
    val context = LocalContext.current
    val store = LocalPreferencesStore.current ?: remember(context) { UserPreferencesStore(context.applicationContext) }
    val snapshot by store.readingBookmarks.collectAsState(initial = null)
    val savedBookmark = snapshot?.entries?.firstOrNull { it.reference.key == reference.key }
    val saved = savedBookmark != null
    val locationLabel = savedBookmark?.reference?.let { savedTargetLabel?.invoke(it) } ?: targetLabel
    val command = bookmarkCommand(reference)
    val states by PersonalDataCommands.states.collectAsState()
    val state = states[command]
    val onNotice = LocalBookmarkNotice.current
    val (outline, filled) = AppIcons.pair(AppIconSlot.BOOKMARKS)
    AppActionBarItem(
        icon = if (saved) filled else outline,
        contentDescription = language.pick3("Marcar $locationLabel", "Bookmark $locationLabel", "Marcar $locationLabel"),
        onClick = {
            if (saved) removeBookmark(store, reference, onNotice)
            else {
                val (location, displayTitle) = bookmarkAtTap?.invoke() ?: (reference to title)
                val bookmark = ReadingBookmark(location, displayTitle, System.currentTimeMillis())
                PersonalDataCommands.submit(command) {
                    store.saveReadingBookmark(bookmark)
                    onNotice(BookmarkNotice.Saved)
                }
            }
        },
        tag = "reader_bookmark_toggle",
        modifier = Modifier.semantics {
            toggleableState = ToggleableState(saved)
            stateDescription = if (saved) language.pick3("Marcado", "Bookmarked", "Marcado")
                else language.pick3("Sin marcar", "Not bookmarked", "Não marcado")
        },
        enabled = snapshot?.available == true && state?.status != PersonalDataCommands.Status.SAVING,
        targetSize = 48.dp,
        role = Role.Switch
    )
}
