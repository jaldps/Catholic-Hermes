@file:Suppress("DEPRECATION")

package com.example.ui.design

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Church
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Church
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocalLibrary
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.vector.ImageVector

/** Distinct destination glyphs from the Catholic1 icon family (§6). */
enum class AppIconSlot {
    HOME,
    HABITS,
    BIBLE,
    CATECHISM,
    ROSARY,
    PRAYERS,
    PILGRIMAGE,
    PARISH,
    DOCTRINE,
    NEWS,
    JOURNAL,
    MORE,
    PATH,
    CONFESSION,
    SAINTS,
    TEMPTATIONS,
    PRACTICES,
    REMINDERS,
    SEARCH,
    QUESTIONS,
    MARY_JESUS,
    HISTORY,
    ORDERS,
    PLANS,
    BEGINNER,
    STUDY_DOCTRINE,
    SCRIPTURE_STUDY,
    LICENSES,
    BIBLE_VERSIONS,
    /** The Mass: a chalice of the family's own (§6), never a calendar. */
    MASS,
    BOOKMARKS
}

/** The same icon in outlined and filled cuts; the dock chooses the cut by selection. */
object AppIcons {
    @Composable
    @ReadOnlyComposable
    fun pair(slot: AppIconSlot): Pair<ImageVector, ImageVector> = when (slot) {
        AppIconSlot.HOME -> Icons.Outlined.Home to Icons.Filled.Home
        AppIconSlot.HABITS -> Icons.Outlined.CheckCircle to Icons.Filled.CheckCircle
        AppIconSlot.BIBLE -> DevotionalGlyphs.bibleBookOutlined to DevotionalGlyphs.bibleBookFilled
        AppIconSlot.CATECHISM -> Icons.Outlined.School to Icons.Filled.School
        AppIconSlot.ROSARY -> DevotionalGlyphs.rosaryOutlined to DevotionalGlyphs.rosaryFilled
        AppIconSlot.PRAYERS -> DevotionalGlyphs.foldedHandsOutlined to DevotionalGlyphs.foldedHandsFilled
        AppIconSlot.PILGRIMAGE -> Icons.Outlined.CalendarMonth to Icons.Filled.CalendarMonth
        AppIconSlot.PARISH -> Icons.Outlined.LocationOn to Icons.Filled.LocationOn
        AppIconSlot.DOCTRINE -> Icons.Outlined.HistoryEdu to Icons.Filled.HistoryEdu
        AppIconSlot.NEWS -> Icons.Outlined.Newspaper to Icons.Filled.Newspaper
        AppIconSlot.JOURNAL -> Icons.Outlined.EditNote to Icons.Filled.EditNote
        AppIconSlot.MORE -> Icons.Outlined.GridView to Icons.Filled.GridView
        AppIconSlot.PATH -> Icons.Outlined.Route to Icons.Filled.Route
        AppIconSlot.CONFESSION -> Icons.Outlined.Church to Icons.Filled.Church
        AppIconSlot.SAINTS -> DevotionalGlyphs.haloOutlined to DevotionalGlyphs.haloFilled
        AppIconSlot.TEMPTATIONS -> Icons.Outlined.Shield to Icons.Filled.Shield
        AppIconSlot.PRACTICES -> Icons.Outlined.Spa to Icons.Filled.Spa
        AppIconSlot.REMINDERS -> Icons.Outlined.Notifications to Icons.Filled.Notifications
        AppIconSlot.SEARCH -> Icons.Outlined.Search to Icons.Filled.Search
        AppIconSlot.QUESTIONS -> Icons.Outlined.HelpOutline to Icons.Filled.HelpOutline
        AppIconSlot.MARY_JESUS -> Icons.Outlined.Favorite to Icons.Filled.Favorite
        AppIconSlot.HISTORY -> Icons.Outlined.History to Icons.Filled.History
        AppIconSlot.ORDERS -> Icons.Outlined.AccountBalance to Icons.Filled.AccountBalance
        AppIconSlot.PLANS -> Icons.Outlined.EventNote to Icons.Filled.EventNote
        AppIconSlot.BEGINNER -> Icons.Outlined.Lightbulb to Icons.Filled.Lightbulb
        AppIconSlot.STUDY_DOCTRINE -> Icons.Outlined.LocalLibrary to Icons.Filled.LocalLibrary
        AppIconSlot.SCRIPTURE_STUDY -> Icons.Outlined.AutoStories to Icons.Filled.AutoStories
        AppIconSlot.LICENSES -> Icons.Outlined.Description to Icons.Filled.Description
        AppIconSlot.BIBLE_VERSIONS -> Icons.Outlined.LibraryBooks to Icons.Filled.LibraryBooks
        AppIconSlot.MASS -> DevotionalGlyphs.chaliceOutlined to DevotionalGlyphs.chaliceFilled
        AppIconSlot.BOOKMARKS -> Icons.Outlined.BookmarkBorder to Icons.Filled.Bookmark
    }
}
