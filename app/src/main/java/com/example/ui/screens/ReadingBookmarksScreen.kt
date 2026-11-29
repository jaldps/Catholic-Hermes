package com.example.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.bookmarks.BookmarkKind
import com.example.data.bookmarks.ReadingBookmarkCodec
import com.example.data.bookmarks.ReadingReference
import com.example.data.models.AppLanguage
import com.example.data.persistence.PersonalDataCommands
import com.example.data.prefs.UserPreferencesStore
import com.example.ui.design.AppActionBarItem
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.AppEmptyState
import com.example.ui.design.AppGroupedRow
import com.example.ui.design.AppIconSlot
import com.example.ui.design.AppIcons
import com.example.ui.design.AppListRow
import com.example.ui.design.AppSectionHeader
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.theme.LocalAppDesign
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

internal fun bookmarksTitle(language: AppLanguage): String =
    language.pick3("Mis marcadores", "My bookmarks", "Meus marcadores")

@Composable
internal fun ReadingBookmarksEntry(language: AppLanguage, onClick: () -> Unit, tag: String = "nav_bookmarks") {
    AppListRow(
        title = bookmarksTitle(language),
        leadingIcon = AppIcons.pair(AppIconSlot.BOOKMARKS).first,
        onClick = onClick,
        modifier = Modifier.testTag(tag)
    )
}

@Composable
internal fun ReadingBookmarksScreen(
    store: UserPreferencesStore,
    language: AppLanguage,
    onOpen: (ReadingReference) -> Unit
) {
    val insets = AppEdgeToEdge()
    val snapshot by store.readingBookmarks.collectAsState(initial = null)
    val commands by PersonalDataCommands.states.collectAsState()
    val grouped = remember(snapshot) { snapshot?.entries.orEmpty().groupBy { it.reference.kind } }
    val date = remember(language) {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
            .withLocale(Locale.forLanguageTag(language.code))
            .withZone(ZoneId.systemDefault())
    }
    val title = bookmarksTitle(language)

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("reading_bookmarks_screen"),
        contentPadding = PaddingValues(bottom = insets.calculateBottomPadding() + 24.dp)
    ) {
        item(key = "header") {
            AppDetailHeader(title = title, titleTag = "reading_bookmarks_title")
        }

        if (snapshot?.available == false) {
            item(key = "unavailable") {
                AppEmptyState(
                    title = language.pick3("Marcadores no disponibles", "Bookmarks unavailable", "Marcadores indisponíveis"),
                    body = language.pick3(
                        "Vuelve a intentar leer los marcadores guardados.",
                        "Try loading your saved bookmarks again.",
                        "Tente carregar seus marcadores salvos novamente."
                    ),
                    icon = AppIcons.pair(AppIconSlot.BOOKMARKS).first
                )
                AppSecondaryCapsule(
                    label = language.pick3("Reintentar", "Try again", "Tentar de novo"),
                    onClick = store::retryRead,
                    modifier = Modifier.padding(horizontal = LocalAppDesign.current.spacing.gutter)
                )
            }
        } else if (snapshot != null && grouped.isEmpty()) {
            item(key = "empty") {
                AppEmptyState(
                    title = language.pick3("Aún no hay marcadores", "No bookmarks yet", "Ainda não há marcadores"),
                    body = language.pick3(
                        "Toca Marcar al leer la Biblia o el Catecismo para volver a ese punto.",
                        "Tap Bookmark in the Bible or Catechism to return to that spot.",
                        "Toque em Marcar na Bíblia ou no Catecismo para voltar a esse ponto."
                    ),
                    icon = AppIcons.pair(AppIconSlot.BOOKMARKS).first,
                    illustration = R.drawable.ill_empty_book,
                    modifier = Modifier.testTag("reading_bookmarks_empty")
                )
            }
        }

        BookmarkKind.entries.forEach { kind ->
            val entries = grouped[kind].orEmpty()
            if (entries.isEmpty()) return@forEach
            item(key = "heading_${kind.id}") {
                Spacer(Modifier.height(16.dp))
                AppSectionHeader(kind.label(language))
            }
            itemsIndexed(entries, key = { _, item -> item.reference.key }) { index, item ->
                val command = "preferences:${ReadingBookmarkCodec.preferenceKey(item.reference)}"
                AppGroupedRow(
                    title = item.title,
                    subtitle = date.format(Instant.ofEpochMilli(item.createdAtMillis)),
                    position = groupPosition(index, entries.size),
                    leadingIcon = AppIcons.pair(kind.icon()).first,
                    onClick = { onOpen(item.reference) },
                    clickLabel = language.pick3("Abrir lectura", "Open reading", "Abrir leitura"),
                    tag = "open_bookmark_${item.reference.key}",
                    trailing = {
                        AppActionBarItem(
                            icon = Icons.Outlined.DeleteOutline,
                            contentDescription = language.pick3("Quitar marcador", "Remove bookmark", "Remover marcador") +
                                ". " + item.title,
                            onClick = {
                                PersonalDataCommands.submit(command) { store.removeReadingBookmark(item.reference) }
                            },
                            enabled = snapshot?.available == true && commands[command]?.status != PersonalDataCommands.Status.SAVING,
                            tag = "remove_bookmark_${item.reference.key}"
                        )
                    }
                )
            }
        }
    }
}

private fun BookmarkKind.label(language: AppLanguage): String = when (this) {
    BookmarkKind.BIBLE -> language.pick3("Biblia", "Bible", "Bíblia")
    BookmarkKind.CATECHISM -> language.pick3("Catecismo", "Catechism", "Catecismo")
    BookmarkKind.PRAYER -> language.pick3("Oraciones", "Prayers", "Orações")
    BookmarkKind.NOVENA -> language.pick3("Novenas", "Novenas", "Novenas")
}

private fun BookmarkKind.icon(): AppIconSlot = when (this) {
    BookmarkKind.BIBLE -> AppIconSlot.BIBLE
    BookmarkKind.CATECHISM -> AppIconSlot.CATECHISM
    BookmarkKind.PRAYER, BookmarkKind.NOVENA -> AppIconSlot.PRAYERS
}
