package com.example.data.xref

import java.util.concurrent.atomic.AtomicInteger

/**
 * In-memory switches for how cross-references are read, so each change can be turned off without
 * reinstalling or touching any data. They are read on every call; flipping one takes effect on the next
 * sheet or panel that loads. Nothing here is persisted and nothing a person reads is recorded: the counters
 * only say how many Bible chapters were opened to quote reference text and how many times the whole-Bible
 * web was asked for, for tests and local diagnosis.
 */
object CrossReferenceTuning {
    /** The chapter web of the study panel uses the bare targets, so drawing arcs opens no chapter. */
    @Volatile var lightFocus: Boolean = true

    /** One resolution opens each target chapter once, however many references land in it. */
    @Volatile var reuseChapters: Boolean = true

    /** The verse sheet, the study panel and the passage sheet read references off the main thread. */
    @Volatile var asyncViews: Boolean = true

    /** Chapters opened to quote the text of references (labels and previews), since the last [resetCounters]. */
    val chapterReads = AtomicInteger()

    /** Times the whole-Bible web of connections (the landscape study's atlas) was asked for. */
    val atlasReads = AtomicInteger()

    /**
     * Tests only: called on the IO thread at the start of every off-main-thread read of the views, with the
     * selection it belongs to, so a test can hold a read back and change the selection meanwhile. Null in the app.
     */
    @Volatile internal var readHook: ((List<Any?>) -> Unit)? = null

    /** Tests only: told, after each composition of the study panel, which arcs it drew. Null in the app. */
    @Volatile internal var focusDrawn: ((List<Pair<VerseRef, VerseRef>>) -> Unit)? = null

    fun resetCounters() {
        chapterReads.set(0)
        atlasReads.set(0)
    }

    /** Back to the shipped behaviour of this build (tests). */
    fun restoreDefaults() {
        lightFocus = true
        reuseChapters = true
        asyncViews = true
        readHook = null
        focusDrawn = null
        resetCounters()
    }
}
