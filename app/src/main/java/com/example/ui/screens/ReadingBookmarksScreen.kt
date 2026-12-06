package com.example.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.bookmarks.BookmarkKind
import com.example.data.bookmarks.ReadingBookmark
import com.example.data.bookmarks.ReadingReference
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.persistence.PersonalDataCommands
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.CatechismStructureCatalog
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

internal fun bookmarksTitle(language: AppLanguage): String =
    language.pick3("Mis marcadores", "My bookmarks", "Meus marcadores")

@Composable
internal fun ReadingBookmarksEntry(
    language: AppLanguage,
    onClick: () -> Unit,
    tag: String = "nav_bookmarks",
    subtitle: String? = null
) {
    AppListRow(
        title = bookmarksTitle(language),
        subtitle = subtitle,
        leadingIcon = AppIcons.pair(AppIconSlot.BOOKMARKS).first,
        onClick = onClick,
        modifier = Modifier.testTag(tag)
    )
}

@Composable
internal fun ReadingBookmarksScreen(
    store: UserPreferencesStore,
    repository: CatholicDataRepository,
    language: AppLanguage,
    onOpen: (ReadingReference) -> Unit,
    onOpenBible: () -> Unit
) {
    val insets = AppEdgeToEdge()
    val gutter = LocalAppDesign.current.spacing.gutter
    val snapshot by store.readingBookmarks.collectAsState(initial = null)
    val commands by PersonalDataCommands.states.collectAsState()
    val onNotice = LocalBookmarkNotice.current
    val grouped = remember(snapshot) { snapshot?.entries.orEmpty().groupBy { it.reference.kind } }
    val hasPrayers = BookmarkKind.PRAYER in grouped
    val hasNovenas = BookmarkKind.NOVENA in grouped
    val catalogTitles by produceState(emptyMap<BookmarkKind, Map<String, LocalizedText>>(), repository, hasPrayers, hasNovenas) {
        value = withContext(Dispatchers.IO) {
            buildMap {
                if (hasPrayers) runCatching { repository.vaticanPrayers.associate { it.id to it.title } }
                    .onSuccess { put(BookmarkKind.PRAYER, it) }
                if (hasNovenas) runCatching { repository.officialNovenas.associate { it.id to it.title } }
                    .onSuccess { put(BookmarkKind.NOVENA, it) }
            }
        }
    }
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
                        "No se pudieron cargar tus marcadores. Siguen guardados en el teléfono.",
                        "Your bookmarks couldn’t be loaded. They are still saved on your phone.",
                        "Não foi possível carregar seus marcadores. Eles continuam salvos no celular."
                    ),
                    icon = AppIcons.pair(AppIconSlot.BOOKMARKS).first
                )
                AppSecondaryCapsule(
                    label = language.pick3("Reintentar", "Try again", "Tentar de novo"),
                    onClick = store::retryRead,
                    modifier = Modifier.padding(horizontal = gutter)
                )
            }
        } else if (snapshot != null && grouped.isEmpty()) {
            item(key = "empty") {
                AppEmptyState(
                    title = language.pick3("Aún no hay marcadores", "No bookmarks yet", "Ainda não há marcadores"),
                    body = language.pick3(
                        "Toca el icono de marcador al leer la Biblia o el Catecismo para volver a ese punto.",
                        "Tap the bookmark icon in the Bible or Catechism to return to that spot.",
                        "Toque no ícone de marcador ao ler a Bíblia ou o Catecismo para voltar a esse ponto."
                    ),
                    icon = AppIcons.pair(AppIconSlot.BOOKMARKS).first,
                    illustration = R.drawable.ill_empty_book,
                    modifier = Modifier.testTag("reading_bookmarks_empty")
                ) {
                    AppSecondaryCapsule(
                        label = language.pick3("Abrir la Biblia", "Open the Bible", "Abrir a Bíblia"),
                        onClick = onOpenBible,
                        tag = "bookmarks_open_bible"
                    )
                }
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
                val command = bookmarkCommand(item.reference)
                val displayTitle = item.displayTitle(repository, language, catalogTitles[kind].orEmpty())
                AppGroupedRow(
                    title = displayTitle,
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
                                ". " + displayTitle,
                            onClick = { removeBookmark(store, item.reference, onNotice) },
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
    BookmarkKind.PRAYER -> AppIconSlot.PRAYERS
    BookmarkKind.NOVENA -> AppIconSlot.ROSARY
}

private fun ReadingBookmark.displayTitle(
    repository: CatholicDataRepository,
    language: AppLanguage,
    catalogTitles: Map<String, LocalizedText>
): String = when (val location = reference) {
    is ReadingReference.Bible -> repository.catholicBooks.firstOrNull { it.id == location.bookId }?.name?.get(language)
        ?.let { name -> location.verse?.let { citationOf(name, location.chapter, it, language) } ?: "$name ${location.chapter}" }
    is ReadingReference.Catechism -> listOfNotNull(
        "§${location.paragraph}",
        CatechismStructureCatalog.default.structure.articleTitle(location.paragraph, language)
    ).joinToString(" · ")
    is ReadingReference.Prayer -> catalogTitles[location.prayerId]?.get(language)
    is ReadingReference.Novena -> catalogTitles[location.novenaId]?.get(language)?.let { name ->
        val day = location.day
        "$name · " + language.pick3("Día $day", "Day $day", "Dia $day")
    }
} ?: title
