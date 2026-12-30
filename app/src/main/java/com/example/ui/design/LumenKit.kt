package com.example.ui.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBackIos
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import kotlin.math.roundToInt
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles

/**
 * The shared Lumen / Sanctuary kit (docs/quality/DESIGN.md).
 *
 * Warm canvas, frosted glass, regular-weight display type, one accent at a
 * time, charcoal capsules for primary actions. The owner's floating six-tab
 * dock is kept as designed; only its material follows the glass tokens.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
object LumenKit : AppKit {

    /** Height of the back/actions row under the status bar. */
    private val BarRow = 52.dp

    /** Rows inside a card align with the card's text column, not the gutter. */
    private val LocalInsideCard = staticCompositionLocalOf { false }

    // ------------------------------------------------------------- chrome

    @Composable
    override fun Scaffold(
        title: String,
        navItems: List<AppNavItem>,
        selectedNavIndex: Int,
        onNavSelected: (Int) -> Unit,
        onBack: (() -> Unit)?,
        backLabel: String?,
        actions: @Composable RowScope.() -> Unit,
        content: @Composable (PaddingValues) -> Unit
    ) {
        val design = LocalAppDesign.current
        val palette = design.palette
        val styles = LocalAppTextStyles.current
        val density = LocalDensity.current
        val overrides = remember { BackOverrides() }
        if (overrides.baseCallback !== onBack) overrides.baseCallback = onBack
        if (overrides.baseLabel != backLabel) overrides.baseLabel = backLabel
        val chrome = remember { ChromeState() }
        val navInset = androidx.compose.foundation.layout.WindowInsets.navigationBars
            .asPaddingValues().calculateBottomPadding()
        // Wide windows swap the bottom tab bar for a leading-edge rail with the
        // same destinations; the content then reserves the rail's width instead
        // of the bar's height.
        val compact = appIsLandscapePhone()
        val safe = appSafeInsets()
        // Landscape phone, Catholic1: the "spine" stays on readers too (back + symbol only).
        val spine = compact && design.isCatholic1
        val rail = appUsesNavigationRail() && (!compact || spine || !chrome.dockHidden)
        val railInset = if (rail) (if (compact) { if (design.isSanctuary) 76.dp else 80.dp } else railReserve(design.isSanctuary)) else 0.dp

        // Scroll-edge behaviour: at rest the bar is invisible and the large
        // title in the content is the title; once content scrolls under it,
        // a near-opaque canvas bar with a hairline and an inline 17sp title
        // fades in.
        val scrolled = remember(title) { mutableFloatStateOf(0f) }
        val watcher = remember(title) {
            object : NestedScrollConnection {
                override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                    scrolled.floatValue = (scrolled.floatValue - consumed.y).coerceAtLeast(0f)
                    return Offset.Zero
                }
            }
        }
        val statusTopForEdge = statusBarHeight()
        val bannerBottom = chrome.bannerBottomPx
        val edgeTarget = with(density) {
            if (bannerBottom != null && design.isCatholic1)
                // The bar fades in as the banner's foot rises past the bar row (status + 52 dp).
                ((statusTopForEdge.toPx() + 92.dp.toPx() - bannerBottom) / 40.dp.toPx()).coerceIn(0f, 1f)
            else ((scrolled.floatValue - 120.dp.toPx()) / 40.dp.toPx()).coerceIn(0f, 1f)
        }
        val edge by animateFloatAsState(edgeTarget, tween(design.motion.fastMillis), label = "barEdge")

        val statusTop = statusBarHeight()
        val bannerCoversStatus = LocalStatusBarGlyphsController.current?.coversStatusBar == true

        val backdrop = rememberLiquidBackdrop()
        val live = backdrop != null

        CompositionLocalProvider(
            LocalBackOverrides provides overrides,
            LocalChrome provides chrome,
            LocalLiquidBackdrop provides backdrop
        ) {
            val effectiveBack = overrides.current ?: onBack
            val guest = LocalHeaderGuest.current
            // The compact bar carries the guest once the banner has gone, and on the few screens without one.
            val guestInBar = guest != null && !compact && design.isCatholic1 && (bannerBottom == null || edge > 0.5f)
            Box(Modifier.fillMaxSize()) {
                androidx.compose.material3.Scaffold(
                    // Under a full-screen layer the page is only a backdrop.
                    modifier = if (chrome.layers.isEmpty()) Modifier else Modifier.clearAndSetSemantics {}.outOfKeyboardReach(),
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        if (!rail) androidx.compose.animation.AnimatedVisibility(
                            visible = !chrome.dockHidden,
                            enter = if (design.reduceMotion) androidx.compose.animation.EnterTransition.None else androidx.compose.animation.slideInVertically(tween(design.motion.mediumMillis)) { it } + androidx.compose.animation.fadeIn(tween(design.motion.fastMillis)),
                            exit = if (design.reduceMotion) androidx.compose.animation.ExitTransition.None else androidx.compose.animation.slideOutVertically(tween(design.motion.mediumMillis)) { it } + androidx.compose.animation.fadeOut(tween(design.motion.fastMillis))
                        ) { Dock(navItems, selectedNavIndex, onNavSelected) }
                    }
                ) { padding ->
                    val bottom = if (rail || chrome.dockHidden) navInset else padding.calculateBottomPadding().coerceAtLeast(navInset)
                    if (chrome.dockInset != bottom) chrome.dockInset = bottom
                    val inner = PaddingValues(
                        top = statusTop + if (effectiveBack != null && !spine) BarRow else 8.dp,
                        bottom = bottom, start = safe.start, end = safe.end
                    )
                    Box(Modifier.fillMaxSize()) {
                        // The ambient light and everything that scrolls are one
                        // recorded layer: the floating glass above samples it.
                        // Glass inside the content must never sample itself.
                        val opaque = design.opaqueMaterial()
                        val dockShown = !rail && !chrome.dockHidden
                        Box(Modifier.fillMaxSize().liquidBackdropSource(backdrop)) {
                            Box(Modifier.fillMaxSize().lumenCanvas())
                            if (compact) Box(Modifier.fillMaxWidth().height(safe.top).clipToBounds().testTag("status_header_artwork").drawBehind {
                                chrome.statusArtwork.forEach { art ->
                                    translate(art.source.origin.x, art.source.origin.y) {
                                        if (drawContext.canvas.nativeCanvas.isHardwareAccelerated) {
                                            if (art.ready && !art.source.layer.isReleased) drawLayer(art.source.layer)
                                        } else if (art.softwareReady) drawContext.canvas.nativeCanvas.drawPicture(art.softwarePicture)
                                    }
                                }
                            })
                            // Scroll edges: content dissolves into the ambient light
                            // above the dock (and, without live blur, under the bar),
                            // so nothing ghosts through the glass or hides a band.
                            Box(
                                Modifier.fillMaxSize().padding(start = railInset + safe.start, end = safe.end)
                                    .then(if (compact) Modifier.padding(top = safe.top, bottom = safe.bottom).clipToBounds()
                                        .layout { measurable, constraints ->
                                            // Keep the full-window layout and header baseline,
                                            // but clip the actual viewport (and its semantics)
                                            // to safe bars, including while a list scrolls.
                                            val top = safe.top.roundToPx()
                                            val bars = top + safe.bottom.roundToPx()
                                            val child = measurable.measure(constraints.copy(minHeight = constraints.minHeight + bars, maxHeight = constraints.maxHeight + bars))
                                            layout(constraints.maxWidth, constraints.maxHeight) { child.placeRelative(0, -top) }
                                        } else Modifier)
                                    .then(if (compact && opaque) Modifier.alphaMask {
                                        // Landscape phone: scrolling content softens over its last 12 dp instead of being cut flat.
                                        val h = size.height
                                        Brush.verticalGradient(
                                            0f to Color.Black, ((h - 12.dp.toPx()) / h).coerceIn(0f, 1f) to Color.Black,
                                            1f to Color.Black.copy(alpha = 0f), startY = 0f, endY = h)
                                    } else Modifier)
                                    .then(if (opaque) Modifier else Modifier.alphaMask {
                                        val h = size.height
                                        val fadeBottom = if (dockShown) (bottom + if (live) 0.dp else 26.dp).toPx() else 0f
                                        val floor = if (live) 0.72f else 0.02f
                                        val topSpan = (statusTop + BarRow + 28.dp).toPx()
                                        val topAlpha = if (compact || live) 1f else 1f - edge * 0.97f
                                        val bottomStops = if (!dockShown) arrayOf(1f to Color.Black) else if (live) arrayOf(
                                            ((h - fadeBottom) / h).coerceIn(0.5f, 1f) to Color.Black,
                                            1f to Color.Black.copy(alpha = floor)
                                        ) else if (design.isGlass) arrayOf(
                                            // Clear glass hides nothing: the content must be gone
                                            // before it reaches the dock's top edge.
                                            ((h - fadeBottom - 40.dp.toPx()) / h).coerceIn(0.5f, 1f) to Color.Black,
                                            ((h - fadeBottom) / h).coerceIn(0.5f, 1f) to Color.Black.copy(alpha = 0.34f),
                                            ((h - fadeBottom + 22.dp.toPx()) / h).coerceIn(0.5f, 1f) to Color.Black.copy(alpha = 0.03f),
                                            1f to Color.Black.copy(alpha = 0f)
                                        ) else arrayOf(
                                            ((h - fadeBottom) / h).coerceIn(0.5f, 1f) to Color.Black,
                                            ((h - fadeBottom * 0.80f) / h).coerceIn(0.5f, 1f) to Color.Black.copy(alpha = 0.42f),
                                            ((h - fadeBottom * 0.56f) / h).coerceIn(0.5f, 1f) to Color.Black.copy(alpha = 0.06f),
                                            1f to Color.Black.copy(alpha = floor)
                                        )
                                        Brush.verticalGradient(
                                            0f to Color.Black.copy(alpha = topAlpha),
                                            (topSpan * 0.55f / h) to Color.Black.copy(alpha = topAlpha + (1f - topAlpha) * 0.12f),
                                            (topSpan / h) to Color.Black,
                                            *bottomStops
                                        )
                                    })
                                    .nestedScroll(watcher)
                            ) {
                                val inheritedBringIntoView = androidx.compose.foundation.gestures.LocalBringIntoViewSpec.current
                                val clearance = with(density) { if (dockShown) (bottom + 8.dp).toPx() else 0f }
                                val bringIntoView = remember(inheritedBringIntoView, clearance) {
                                    object : androidx.compose.foundation.gestures.BringIntoViewSpec {
                                        override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
                                            inheritedBringIntoView.calculateScrollDistance(offset, size, (containerSize - clearance).coerceAtLeast(1f))
                                    }
                                }
                                CompositionLocalProvider(LocalLiquidBackdrop provides null,
                                    androidx.compose.foundation.gestures.LocalBringIntoViewSpec provides bringIntoView) { content(inner) }
                            }
                        }

                        // Opaque identities keep the solid fade under the dock.
                        if (dockShown && opaque) {
                            val total = bottom + 24.dp
                            val lift = 24.dp / total
                            Box(
                                Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(total)
                                    .background(
                                        Brush.verticalGradient(
                                            0f to Color.Transparent,
                                            lift to palette.canvasBottom.copy(alpha = 0.55f),
                                            (lift + 0.14f).coerceAtMost(0.98f) to palette.canvasBottom.copy(alpha = 0.92f),
                                            1f to palette.canvasBottom.copy(alpha = 0.97f)
                                        )
                                    )
                            )
                        }

                        // The bottom gesture strip and the gap below the floating dock
                        // are opaque; no scrolling text appears behind the system handle.
                        if (dockShown && design.isCatholic1) {
                            Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                                .height(navInset + 10.dp).background(palette.canvasBottom))
                        }
                        // The system clock and battery must never sit over scrolling
                        // content. The banner owns this strip only while it covers it.
                        if (!compact && design.isCatholic1 && !bannerCoversStatus) {
                            Box(Modifier.fillMaxWidth().height(statusTop).background(palette.canvasTop))
                        }

                        // The bar material, only once content has scrolled under it.
                        if (!compact && design.opaqueMaterial()) {
                            Column(Modifier.fillMaxWidth().padding(start = railInset + safe.start, end = safe.end,
                                top = if (design.isCatholic1) statusTop else 0.dp).graphicsLayer { alpha = edge }) {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(if (design.isCatholic1) BarRow else statusTop + BarRow)
                                        .background(if (design.isCatholic1) palette.canvasTop else palette.canvasTop.copy(alpha = 0.95f))
                                ) {
                                    if (design.isCatholic1) {
                                        // Catholic1: the brand lockup at the leading edge (after Back on a detail, owner 29-nov)
                                        // and the title centred on the bar (owner, 30-nov).
                                        val hasBack = effectiveBack != null && overrides.panelClaims == 0
                                        Catholic1CompactTitle(
                                            title = chrome.titleOverride ?: title,
                                            startPad = if (hasBack) design.spacing.gutter + 46.dp else design.spacing.gutter,
                                            endPad = if (guestInBar) 112.dp else 72.dp,
                                            modifier = Modifier.matchParentSize()
                                        )
                                    } else Text(
                                        text = chrome.titleOverride ?: title,
                                        style = styles.headline,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .testTag("app_bar_title")
                                            .align(Alignment.BottomCenter)
                                            .padding(horizontal = 72.dp)
                                            .height(BarRow)
                                            .padding(top = 15.dp)
                                    )
                                }
                                Box(Modifier.fillMaxWidth().height(0.5.dp).background(palette.separator))
                            }
                        } else if (!compact) {
                            // Progressive glass: with a live backdrop the content blurs
                            // under the status bar and clears below the title; without
                            // one it has already dissolved into the light (the mask above).
                            val veil = statusTop + BarRow + 28.dp
                            Box(Modifier.fillMaxWidth().padding(start = railInset + safe.start, end = safe.end).height(veil).graphicsLayer { alpha = edge }) {
                                if (live) {
                                    Box(
                                        Modifier.matchParentSize().alphaMask {
                                            Brush.verticalGradient(
                                                0f to Color.Black,
                                                0.62f to Color.Black,
                                                0.84f to Color.Black.copy(alpha = 0.45f),
                                                1f to Color.Transparent
                                            )
                                        }
                                    ) {
                                        LiquidBackdropFill(androidx.compose.ui.graphics.RectangleShape, Modifier.matchParentSize(), blur = 18.dp, lens = false)
                                        Box(Modifier.matchParentSize().background(palette.canvasTop.copy(alpha = 0.50f)))
                                    }
                                }
                                Text(
                                    text = chrome.titleOverride ?: title,
                                    style = styles.headline,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .testTag("app_bar_title")
                                        .fillMaxWidth()
                                        .padding(top = statusTop)
                                        .padding(horizontal = 72.dp)
                                        .height(BarRow)
                                        .padding(top = 15.dp)
                                )
                            }
                        }

                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(start = railInset + safe.start, end = safe.end)
                                .padding(top = statusTop)
                                .height(BarRow)
                                .padding(horizontal = design.spacing.gutter - 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (effectiveBack != null && overrides.panelClaims == 0 && !spine) {
                                AppGlassIconButton(
                                    icon = Icons.AutoMirrored.Outlined.ArrowBackIos,
                                    contentDescription = backLabel ?: "Back",
                                    onClick = effectiveBack,
                                    tag = "nav_back",
                                    modifier = Modifier.offset(x = (-2).dp)
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            Row(
                                Modifier.layout { measurable, constraints ->
                                    val placeable = measurable.measure(constraints)
                                    if (placeable.width <= 9.dp.roundToPx()) layout(0, 0) {}
                                    else layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                                },
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                content = actions
                            )
                        }

                        if (guest != null && guestInBar) Box(
                            Modifier.align(Alignment.TopEnd).padding(top = statusTop, end = safe.end + design.spacing.gutter - 8.dp).height(BarRow),
                            contentAlignment = Alignment.Center
                        ) { guest.bar() }

                        if (rail && spine) {
                            val readerMode = chrome.dockHidden || effectiveBack != null
                            Box(Modifier.align(Alignment.CenterStart)) {
                                CatholicSpine(navItems, selectedNavIndex, onNavSelected, statusTop, safe.start, safe.bottom, readerMode,
                                    if (overrides.panelClaims == 0) effectiveBack else null, backLabel ?: "Back")
                            }
                        } else if (rail) Box(Modifier.align(Alignment.CenterStart).padding(start = safe.start)) {
                            if (compact) CompactRail(navItems, selectedNavIndex, onNavSelected, statusTop, navInset)
                            else Rail(navItems, selectedNavIndex, onNavSelected, statusTop, navInset)
                        }
                    }
                }
                chrome.layers.forEach { layer -> androidx.compose.runtime.key(layer.id) { layer.content() } }
            }
        }
    }

    /** Four primary destinations. Captions reflow and always retain their type size. */
    @Composable
    private fun Dock(navItems: List<AppNavItem>, selectedNavIndex: Int, onNavSelected: (Int) -> Unit) {
        if (LocalAppDesign.current.isSanctuary) FolioDock(navItems, selectedNavIndex, onNavSelected)
        else GlassDock(navItems, selectedNavIndex, onNavSelected)
    }

    /**
     * Lumen's dock: one floating capsule of glass. The selected destination
     * sits under a bright lens that slides between tabs on a spring.
     */
    @Composable
    private fun GlassDock(navItems: List<AppNavItem>, selectedNavIndex: Int, onNavSelected: (Int) -> Unit) {
        val design = LocalAppDesign.current
        val p = design.palette
        val styles = LocalAppTextStyles.current
        val radius = 32.dp
        val shape = RoundedCornerShape(radius)
        val live = LocalLiquidBackdrop.current != null
        val still = design.reduceMotion || androidx.compose.ui.platform.LocalInspectionMode.current
        val position by animateFloatAsState(
            selectedNavIndex.coerceIn(0, (navItems.size - 1).coerceAtLeast(0)).toFloat(),
            if (still) androidx.compose.animation.core.snap()
            else androidx.compose.animation.core.spring(dampingRatio = 0.74f, stiffness = 380f),
            label = "dockLens"
        )
        Box(
            Modifier.fillMaxWidth().navigationBarsPadding()
                .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            BoxWithConstraints(Modifier.widthIn(max = 560.dp).fillMaxWidth().testTag("bottom_nav_bar")) {
                LiquidBackdropFill(shape, Modifier.matchParentSize(), blur = 22.dp, cornerRadius = radius)
                Box(Modifier.matchParentSize().liquidPane(shape, design.chromeGlassSpec(live)))
                val inset = 5.dp
                val textMeasurer = rememberTextMeasurer()
                val slotSpace = with(LocalDensity.current) { (maxWidth - inset * 2).roundToPx() }
                val labelInset = 8.dp
                val labelPadding = with(LocalDensity.current) { (labelInset * 2).roundToPx() + 2 }
                val minimumSlot = with(LocalDensity.current) { 48.dp.roundToPx() }
                val labelStyle = styles.navLabel.copy(fontWeight = FontWeight.SemiBold)
                val (labelSize, slotWeights) = remember(navItems, slotSpace, labelPadding, minimumSlot, labelStyle, textMeasurer) {
                    val slot = slotSpace / navItems.size.coerceAtLeast(1)
                    var size = labelStyle.fontSize.value.coerceAtLeast(11f)
                    fun widths(): List<Int> = navItems.map { item ->
                        val labelWidth = textMeasurer.measure(AnnotatedString(item.label), labelStyle.copy(fontSize = size.sp),
                            softWrap = false, maxLines = 1).size.width
                        maxOf(minimumSlot, labelWidth + labelPadding)
                    }
                    var required = widths()
                    while (size > 11f && required.any { it > slot }) {
                        size = (size - 0.5f).coerceAtLeast(11f)
                        required = widths()
                    }
                    val total = required.sum()
                    // At the font floor, give extra room to wider words before falling back to ellipsis.
                    val weights = if (total <= slotSpace && required.any { it > slot }) {
                        val spare = (slotSpace - total).toFloat() / navItems.size
                        required.map { it + spare }
                    } else List(navItems.size) { 1f }
                    size.sp to weights
                }
                Box(Modifier.fillMaxWidth().padding(inset)) {
                    // The lens. Drawn behind the row, sized to one slot.
                    if (navItems.isNotEmpty()) {
                        val lensShape = RoundedCornerShape(radius - inset)
                        Box(
                            Modifier.matchParentSize().layout { measurable, constraints ->
                                val totalWeight = slotWeights.sum()
                                val lower = position.toInt().coerceIn(navItems.indices)
                                val upper = (lower + 1).coerceAtMost(navItems.lastIndex)
                                val progress = (position - lower).coerceIn(0f, 1f)
                                val width = constraints.maxWidth * androidx.compose.ui.util.lerp(
                                    slotWeights[lower], slotWeights[upper], progress
                                ) / totalWeight
                                val starts = slotWeights.runningFold(0f, Float::plus)
                                val left = constraints.maxWidth * androidx.compose.ui.util.lerp(
                                    starts[lower], starts[upper], progress
                                ) / totalWeight
                                val placeable = measurable.measure(constraints.copy(minWidth = width.roundToInt(), maxWidth = width.roundToInt()))
                                layout(constraints.maxWidth, placeable.height) {
                                    placeable.placeRelative(left.roundToInt(), 0)
                                }
                            }
                        ) {
                            // Over a live backdrop the thumb must not redraw the ambient light on top of it.
                            Box(Modifier.fillMaxSize().liquidPane(lensShape,
                                design.glassSpec(GlassRole.Thumb).let { if (live) it.copy(lens = 0f) else it }))
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        navItems.forEachIndexed { index, item ->
                            val active = index == selectedNavIndex
                            val catholic1 = design.isCatholic1
                            val tint by animateColorAsState(
                                if (active) (if (catholic1) p.onBrand else if (design.opaqueMaterial()) p.onAction else p.accent)
                                else if (catholic1) p.textPrimary else p.textSecondary,
                                tween(design.motion.fastMillis), label = "tabTint")
                            // Catholic1: idle icons carry today's liturgical colour (or the theme ink), CATHOLIC1.md §2.3.
                            val dockIcon = com.example.ui.theme.LocalDockIconTint.current
                            val iconTint by animateColorAsState(
                                if (catholic1 && !active) dockIcon else tint,
                                tween(design.motion.fastMillis), label = "tabIconTint")
                            Column(
                                Modifier.weight(slotWeights[index]).heightIn(min = 56.dp)
                                    .clip(RoundedCornerShape(radius - inset))
                                    .lumenPress({ onNavSelected(index) }, 0.94f, Role.Tab, shape = RoundedCornerShape(radius - inset))
                                    .semantics { selected = active }
                                    .testTag(item.tag)
                                    .padding(horizontal = labelInset, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(if (active) item.selectedIcon else item.icon, null,
                                    tint = iconTint, modifier = Modifier.size(24.dp))
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    item.label,
                                    modifier = Modifier.fillMaxWidth(),
                                    style = labelStyle.copy(fontSize = labelSize,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium),
                                    color = tint, textAlign = TextAlign.Center, softWrap = false,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    /** Sanctuary's ruled folio rail. */
    @Composable
    private fun FolioDock(navItems: List<AppNavItem>, selectedNavIndex: Int, onNavSelected: (Int) -> Unit) {
        val design = LocalAppDesign.current
        val p = design.palette
        val styles = LocalAppTextStyles.current
        Box(Modifier.fillMaxWidth().navigationBarsPadding(), contentAlignment = Alignment.Center) {
            Column(
                Modifier.widthIn(max = 680.dp).fillMaxWidth().background(p.glassStrong).testTag("bottom_nav_bar")
            ) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(p.hairline))
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    navItems.forEachIndexed { index, item ->
                        val active = index == selectedNavIndex
                        val tint by animateColorAsState(
                            if (active) p.accent else p.textSecondary,
                            tween(design.motion.fastMillis), label = "tabTint")
                        Column(
                            Modifier.weight(1f).heightIn(min = 64.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .lumenPress({ onNavSelected(index) }, 0.97f, Role.Tab, shape = RoundedCornerShape(6.dp))
                                .semantics { selected = active }
                                .testTag(item.tag)
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(if (active) item.selectedIcon else item.icon, null,
                                tint = tint, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.height(4.dp))
                            Text(item.label, style = styles.navLabel.copy(
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium),
                                color = tint, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(5.dp))
                            Box(Modifier.width(20.dp).height(2.dp)
                                .background(if (active) p.accent else Color.Transparent))
                        }
                    }
                }
            }
        }
    }

    /** Width the content gives up for the rail, margins included. */
    private fun railReserve(sanctuary: Boolean) = if (sanctuary) 88.dp else 92.dp

    /**
     * The same four destinations as the dock, standing on the leading edge of
     * a wide window. Each identity draws its own: a floating glass capsule
     * (Lumen, Cristal, Tradicional) or a ruled folio strip (Sanctuary).
     */
    @Composable
    private fun Rail(
        navItems: List<AppNavItem>,
        selectedNavIndex: Int,
        onNavSelected: (Int) -> Unit,
        topInset: Dp,
        bottomInset: Dp
    ) {
        val sanctuary = LocalAppDesign.current.isSanctuary
        Box(
            Modifier.fillMaxHeight().width(railReserve(sanctuary))
                .then(if (sanctuary) Modifier else Modifier.padding(top = topInset, bottom = bottomInset)),
            contentAlignment = Alignment.CenterStart
        ) {
            if (sanctuary) FolioRail(navItems, selectedNavIndex, onNavSelected, topInset, bottomInset)
            else GlassRail(navItems, selectedNavIndex, onNavSelected)
        }
    }

    /** Height of one rail destination; it grows with the user's text size so captions never clip. */
    @Composable
    private fun railSlot(extra: Dp = 0.dp): Dp {
        val scale = LocalDensity.current.fontScale
        return 68.dp + extra + 44.dp * (scale - 1f).coerceAtLeast(0f)
    }

    /** Lumen's rail: a floating capsule of glass; the lens slides vertically between destinations. */
    @Composable
    private fun GlassRail(navItems: List<AppNavItem>, selectedNavIndex: Int, onNavSelected: (Int) -> Unit) {
        val design = LocalAppDesign.current
        val p = design.palette
        val styles = LocalAppTextStyles.current
        val radius = 32.dp
        val shape = RoundedCornerShape(radius)
        val live = LocalLiquidBackdrop.current != null
        val still = design.reduceMotion || androidx.compose.ui.platform.LocalInspectionMode.current
        val slot = railSlot()
        val position by animateFloatAsState(
            selectedNavIndex.coerceIn(0, (navItems.size - 1).coerceAtLeast(0)).toFloat(),
            if (still) androidx.compose.animation.core.snap()
            else androidx.compose.animation.core.spring(dampingRatio = 0.74f, stiffness = 380f),
            label = "railLens"
        )
        val inset = 5.dp
        Box(Modifier.padding(start = 12.dp).width(72.dp).testTag("navigation_rail")) {
            Box(Modifier.matchParentSize()) {
                LiquidBackdropFill(shape, Modifier.matchParentSize(), blur = 22.dp, cornerRadius = radius)
                Box(Modifier.matchParentSize().liquidPane(shape, design.chromeGlassSpec(live)))
            }
            Box(Modifier.fillMaxWidth().padding(inset)) {
                if (navItems.isNotEmpty()) {
                    val lensShape = RoundedCornerShape(radius - inset)
                    Box(Modifier.fillMaxWidth().height(slot).offset { androidx.compose.ui.unit.IntOffset(0, (position * slot.toPx()).toInt()) }) {
                        Box(Modifier.fillMaxSize().liquidPane(lensShape,
                            design.glassSpec(GlassRole.Thumb).let { if (live) it.copy(lens = 0f) else it }))
                    }
                }
                Column(Modifier.fillMaxWidth()) {
                    navItems.forEachIndexed { index, item ->
                        val active = index == selectedNavIndex
                        val tint by animateColorAsState(
                            if (active) (if (design.opaqueMaterial()) design.onThumb() else p.accent)
                            else if (design.isCatholic1) p.textPrimary else p.textSecondary,
                            tween(design.motion.fastMillis), label = "railTint")
                        // Catholic1: the rail's idle icons follow the dock's liturgical tint.
                        val railIcon = com.example.ui.theme.LocalDockIconTint.current
                        val iconTint = if (design.isCatholic1 && !active) railIcon else tint
                        Column(
                            Modifier.fillMaxWidth().height(slot)
                                .clip(RoundedCornerShape(radius - inset))
                                .lumenPress({ onNavSelected(index) }, 0.94f, Role.Tab, shape = RoundedCornerShape(radius - inset))
                                .semantics { selected = active }
                                .testTag(item.tag)
                                .padding(horizontal = 2.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(if (active) item.selectedIcon else item.icon, null,
                                tint = iconTint, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.height(3.dp))
                            Text(item.label, style = styles.navLabel.copy(
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium),
                                color = tint, textAlign = TextAlign.Center, maxLines = appMaxLines(2))
                        }
                    }
                }
            }
        }
    }

    /** Sanctuary's rail: a ruled strip of paper running the full height, hairline on its trailing edge. */
    @Composable
    private fun FolioRail(
        navItems: List<AppNavItem>,
        selectedNavIndex: Int,
        onNavSelected: (Int) -> Unit,
        topInset: Dp,
        bottomInset: Dp
    ) {
        val design = LocalAppDesign.current
        val p = design.palette
        val styles = LocalAppTextStyles.current
        val slot = railSlot(extra = 10.dp)
        Row(Modifier.fillMaxHeight().width(railReserve(true)).background(p.glassStrong).testTag("navigation_rail")) {
            Column(
                Modifier.weight(1f).fillMaxHeight().padding(top = topInset, bottom = bottomInset),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                navItems.forEachIndexed { index, item ->
                    val active = index == selectedNavIndex
                    val tint by animateColorAsState(
                        if (active) p.accent else p.textSecondary,
                        tween(design.motion.fastMillis), label = "railTint")
                    Column(
                        Modifier.fillMaxWidth().height(slot).padding(horizontal = 6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .lumenPress({ onNavSelected(index) }, 0.97f, Role.Tab, shape = RoundedCornerShape(6.dp))
                            .semantics { selected = active }
                            .testTag(item.tag)
                            .padding(horizontal = 2.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(if (active) item.selectedIcon else item.icon, null,
                            tint = tint, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.height(4.dp))
                        Text(item.label, style = styles.navLabel.copy(
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium),
                            color = tint, textAlign = TextAlign.Center, maxLines = appMaxLines(2))
                        Spacer(Modifier.height(5.dp))
                        Box(Modifier.width(20.dp).height(2.dp).background(if (active) p.accent else Color.Transparent))
                    }
                }
            }
            Box(Modifier.width(1.dp).fillMaxHeight().background(p.hairline))
        }
    }

    /** Landscape-phone Catholic1 spine (LANDSCAPE-B.md L0): navy, banner art, gold wave edge. */
    @Composable
    private fun CatholicSpine(
        navItems: List<AppNavItem>, selectedNavIndex: Int, onNavSelected: (Int) -> Unit,
        topInset: Dp, startInset: Dp, bottomInset: Dp, readerMode: Boolean, onBack: (() -> Unit)?, backLabel: String
    ) {
        val design = LocalAppDesign.current
        val styles = LocalAppTextStyles.current
        val night = design.isDark
        val navy = Color(0xFF10345C)
        val ivory = Color(0xFFF4EDE0)
        val gold = Color(0xFFE3B65A)
        val background = rememberAssetBitmap("brand/banner_background.webp", 540)
        val symbol = rememberAssetBitmap("brand/logo_symbol_light.png", 112)
        val reduce = design.reduceTransparency || design.highContrast
        val dp = LocalDensity.current.density
        // One wave: the clip's edge swings 7 dp between w-8 and w-1 (w = 80 dp + inset, the content reserve).
        fun wave(w: Float, h: Float, inset: Float) = androidx.compose.ui.graphics.Path().apply {
            moveTo(w - 8f * dp - inset, 0f)
            cubicTo(w - 0.5f * dp - inset, h * 0.30f, w - 8.5f * dp - inset, h * 0.68f, w - 1f * dp - inset, h)
        }
        val waveShape = remember(dp) {
            androidx.compose.foundation.shape.GenericShape { size, _ ->
                val w = size.width; val h = size.height
                moveTo(0f, 0f)
                lineTo(w - 8f * dp, 0f)
                cubicTo(w - 0.5f * dp, h * 0.30f, w - 8.5f * dp, h * 0.68f, w - 1f * dp, h)
                lineTo(0f, h)
                close()
            }
        }
        Box(Modifier.width(80.dp + startInset).fillMaxHeight().clip(waveShape).background(navy)) {
            if (background != null && !reduce) androidx.compose.foundation.Image(background, null,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop, alpha = 0.35f, modifier = Modifier.matchParentSize())
            androidx.compose.foundation.Canvas(Modifier.matchParentSize()) {
                val path = wave(size.width, size.height, 0.75.dp.toPx())
                drawPath(path, gold, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx(),
                    cap = androidx.compose.ui.graphics.StrokeCap.Round))
            }
            Column(Modifier.matchParentSize().padding(start = startInset + 3.dp, end = 9.dp).padding(top = topInset + 8.dp, bottom = bottomInset + 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                if (readerMode) {
                    if (onBack != null) Box(Modifier.size(48.dp).clip(CircleShape).background(ivory)
                        .lumenPress(onBack, role = Role.Button, shape = CircleShape)
                        .semantics { contentDescription = backLabel }.testTag("nav_back"),
                        contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBackIos, null, tint = navy,
                            modifier = Modifier.size(20.dp).offset(x = 3.dp))
                    }
                    Spacer(Modifier.weight(1f).testTag("navigation_rail"))
                    LocalHeaderGuest.current?.let { it.rail(); Spacer(Modifier.height(4.dp)) }
                    if (symbol != null) androidx.compose.foundation.Image(symbol, null, Modifier.size(28.dp))
                } else {
                    if (symbol != null) androidx.compose.foundation.Image(symbol, null, Modifier.size(28.dp))
                    Spacer(Modifier.height(6.dp))
                    Column(Modifier.weight(1f).fillMaxWidth().testTag("navigation_rail").verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)) {
                        navItems.forEachIndexed { index, item ->
                            val active = index == selectedNavIndex
                            val tint = if (active) navy else ivory.copy(alpha = 0.72f)
                            val pill = RoundedCornerShape(16.dp)
                            Column(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(pill)
                                .then(if (active) Modifier.background(if (night) gold else ivory, pill) else Modifier)
                                .lumenPress({ onNavSelected(index) }, role = Role.Tab, shape = pill)
                                .semantics { selected = active }.testTag(item.tag)
                                .padding(horizontal = 1.dp, vertical = 5.dp),
                                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Icon(if (active) item.selectedIcon else item.icon, null, tint = tint, modifier = Modifier.size(22.dp))
                                Text(item.label, style = styles.navLabel.copy(fontSize = styles.navLabel.fontSize * 0.94f, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium),
                                    color = tint, textAlign = TextAlign.Center, maxLines = 2, softWrap = true,
                                    overflow = TextOverflow.Visible, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                    LocalHeaderGuest.current?.rail?.invoke()
                }
            }
        }
    }

    /** Phone rail: 56 dp rows (72 only for a two-line caption), never tablet geometry. */
    @Composable
    private fun CompactRail(navItems: List<AppNavItem>, selectedNavIndex: Int, onNavSelected: (Int) -> Unit,
                            topInset: Dp, bottomInset: Dp) {
        val design = LocalAppDesign.current
        val p = design.palette
        val styles = LocalAppTextStyles.current
        val density = LocalDensity.current
        val measure = rememberTextMeasurer()
        val sanctuary = design.isSanctuary
        val reserve = if (sanctuary) 76.dp else 80.dp
        val width = if (sanctuary) 72.dp else 64.dp
        val inner = width - 12.dp
        val heights = navItems.map { item ->
            val text = measure.measure(item.label, styles.navLabel,
                constraints = androidx.compose.ui.unit.Constraints(maxWidth = with(density) { inner.roundToPx() }))
            maxOf(if (text.lineCount > 1) 72.dp else 56.dp, with(density) { text.size.height.toDp() } + 30.dp)
        }
        val available = (appWindowSize().height - topInset - bottomInset).coerceAtLeast(44.dp)
        val scroll = rememberScrollState()
        androidx.compose.runtime.LaunchedEffect(selectedNavIndex, available, heights) {
            val start = with(density) { heights.take(selectedNavIndex).sumOf { it.toPx().toDouble() }.toInt() }
            val end = start + with(density) { heights.getOrElse(selectedNavIndex) { 56.dp }.roundToPx() }
            val viewport = with(density) { available.roundToPx() }
            val target = when { start < scroll.value -> start; end > scroll.value + viewport -> end - viewport; else -> scroll.value }
            scroll.scrollTo(target.coerceAtLeast(0))
        }
        val still = design.reduceMotion || androidx.compose.ui.platform.LocalInspectionMode.current
        val lensTop by androidx.compose.animation.core.animateDpAsState(
            heights.take(selectedNavIndex.coerceAtLeast(0)).fold(0.dp) { total, value -> total + value },
            if (still) androidx.compose.animation.core.snap() else androidx.compose.animation.core.spring(dampingRatio = 0.74f, stiffness = 380f), label = "compactRailLens")
        val lensHeight by androidx.compose.animation.core.animateDpAsState(heights.getOrElse(selectedNavIndex) { 56.dp },
            if (still) androidx.compose.animation.core.snap() else androidx.compose.animation.core.spring(), label = "compactRailLensHeight")
        val shape = RoundedCornerShape(32.dp)
        Box(Modifier.width(reserve).fillMaxHeight()
            .then(if (sanctuary) Modifier.background(p.glassStrong) else Modifier)
            .padding(top = topInset, bottom = bottomInset), contentAlignment = Alignment.Center) {
            Box(Modifier.width(width).heightIn(max = available).testTag("navigation_rail")
                .clip(if (sanctuary) androidx.compose.ui.graphics.RectangleShape else shape)) {
                if (!sanctuary) Box(Modifier.matchParentSize()) {
                    val live = LocalLiquidBackdrop.current != null
                    LiquidBackdropFill(shape, Modifier.matchParentSize(), blur = 22.dp, cornerRadius = 32.dp)
                    Box(Modifier.matchParentSize().liquidPane(shape, design.chromeGlassSpec(live)))
                }
                Box(Modifier.fillMaxWidth().verticalScroll(scroll)) {
                    if (!sanctuary && navItems.isNotEmpty()) Box(Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                        .height(lensHeight).offset(y = lensTop + 4.dp)
                        .liquidPane(RoundedCornerShape(28.dp), design.glassSpec(GlassRole.Thumb)))
                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    navItems.forEachIndexed { index, item ->
                        val active = index == selectedNavIndex
                        val tint = if (active && design.opaqueMaterial() && !sanctuary) design.onThumb() else if (active) p.accent else p.textSecondary
                        val rowShape = RoundedCornerShape(if (sanctuary) 4.dp else 28.dp)
                        Column(Modifier.fillMaxWidth().height(heights[index]).padding(horizontal = 4.dp)
                            .clip(rowShape).lumenPress({ onNavSelected(index) }, role = Role.Tab, shape = rowShape)
                            .semantics { selected = active }.testTag(item.tag),
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Icon(if (active) item.selectedIcon else item.icon, null, tint = tint, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.height(2.dp))
                            Text(item.label, style = styles.navLabel.copy(fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium),
                                color = tint, textAlign = TextAlign.Center)
                            if (sanctuary) Box(Modifier.padding(top = 2.dp).width(20.dp).height(2.dp).background(if (active) p.accent else Color.Transparent))
                        }
                    }
                }
                }
            }
            if (sanctuary) Box(Modifier.align(Alignment.CenterEnd).width(0.5.dp).fillMaxHeight().background(p.hairline))
        }
    }

    @Composable
    override fun TopBar(title: String, subtitle: String?, onBack: (() -> Unit)?, actions: @Composable RowScope.() -> Unit) {
        // The single back control is the scaffold's glass button; an inline
        // bar only takes it over.
        if (onBack != null) AppBackHandler(onBack = onBack)
        val design = LocalAppDesign.current
        val p = design.palette
        val styles = LocalAppTextStyles.current
        Row(
            Modifier.fillMaxWidth().heightIn(min = BarRow).padding(horizontal = design.spacing.gutter),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, style = styles.headline, color = p.textPrimary, maxLines = appMaxLines(1), overflow = TextOverflow.Ellipsis)
                if (subtitle != null) Text(subtitle, style = styles.footnote, color = p.textSecondary, maxLines = appMaxLines(1))
            }
            Row(verticalAlignment = Alignment.CenterVertically, content = actions)
        }
    }

    @Composable
    override fun ScreenTitle(title: String, subtitle: String?, modifier: Modifier, trailingContent: (@Composable () -> Unit)?) {
        val design = LocalAppDesign.current
        val p = design.palette
        val styles = LocalAppTextStyles.current
        // A short subtitle (a date, a season) is an eyebrow above the title;
        // a sentence goes under it in subhead.
        val eyebrow = subtitle?.takeIf { it.length <= 32 && !it.trimEnd().endsWith(".") }
        val under = subtitle?.takeIf { eyebrow == null }
        Row(
            modifier
                .fillMaxWidth()
                .padding(horizontal = design.spacing.gutter)
                .padding(top = design.spacing.headerTopGap, bottom = 14.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(Modifier.weight(1f)) {
                if (eyebrow != null) {
                    Text(eyebrow, style = styles.eyebrow, color = p.textSecondary, maxLines = appMaxLines(1), overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(2.dp))
                }
                Text(
                    title,
                    style = if (title.length > 18) styles.title1 else styles.largeTitle,
                    color = p.textPrimary,
                    modifier = Modifier.semantics { heading() }
                )
                if (under != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(under, style = styles.subhead, color = p.textSecondary)
                }
            }
            if (trailingContent != null) {
                Spacer(Modifier.width(12.dp))
                trailingContent()
            }
        }
    }

    // ---------------------------------------------------------- structure

    @Composable
    override fun SectionHeader(title: String, subtitle: String?, modifier: Modifier) {
        val design = LocalAppDesign.current
        val p = design.palette
        val styles = LocalAppTextStyles.current
        val inCard = LocalInsideCard.current
        Column(
            modifier
                .fillMaxWidth()
                .padding(horizontal = if (inCard) 0.dp else design.spacing.gutter)
                .padding(top = if (inCard) 0.dp else 10.dp, bottom = if (appIsLandscapePhone()) 4.dp else 12.dp)
        ) {
            Text(
                title,
                style = if (inCard) styles.headline else styles.title3,
                color = p.textPrimary,
                modifier = Modifier.semantics { heading() }
            )
            if (subtitle != null) {
                Spacer(Modifier.height(3.dp))
                Text(subtitle, style = styles.footnote, color = p.textSecondary)
            }
        }
    }

    @Composable
    override fun Card(modifier: Modifier, onClick: (() -> Unit)?, featured: Boolean, content: @Composable ColumnScope.() -> Unit) {
        val design = LocalAppDesign.current
        val shape = design.shapes.card
        Column(
            modifier
                .fillMaxWidth()
                .lumenPress(onClick, 0.98f, shape = shape)
                .appContentSurface(shape, featured)
                .clip(shape)
                .padding(design.spacing.cardPadding)
        ) {
            val scope = this
            CompositionLocalProvider(LocalInsideCard provides true) { with(scope) { content() } }
        }
    }

    @Composable
    override fun ListGroup(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
        val design = LocalAppDesign.current
        val shape = design.shapes.listGroup
        Column(
            modifier
                .fillMaxWidth()
                .padding(horizontal = design.spacing.gutter)
                .appContentSurface(shape)
                .clip(shape)
        ) {
            // The last row's separator falls outside the clip.
            Column(
                Modifier.fillMaxWidth().layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    val trimmed = (placeable.height - 1.dp.roundToPx()).coerceAtLeast(0)
                    layout(placeable.width, trimmed) { placeable.place(0, 0) }
                },
                content = content
            )
        }
    }

    @Composable
    override fun Row(
        title: String,
        subtitle: String?,
        leadingIcon: ImageVector?,
        trailingText: String?,
        showsNavigationAffordance: Boolean,
        selected: Boolean,
        onClick: (() -> Unit)?,
        modifier: Modifier,
        selectedContainerColor: Color?
    ) {
        val design = LocalAppDesign.current
        val p = design.palette
        val styles = LocalAppTextStyles.current
        val scheme = MaterialTheme.colorScheme
        val source = remember { MutableInteractionSource() }
        val pressed by source.collectIsPressedAsState()
        val fill by animateColorAsState(
            when {
                pressed -> p.textPrimary.copy(alpha = 0.06f)
                selected -> selectedContainerColor ?: scheme.primary.copy(alpha = if (design.isDark) 0.16f else 0.08f)
                else -> Color.Transparent
            },
            if (pressed) tween(0) else tween(design.motion.mediumMillis),
            label = "rowFill"
        )
        val inCard = LocalInsideCard.current
        val inset = if (inCard) 0.dp else 18.dp
        Column(modifier.fillMaxWidth().then(if (selected) Modifier.semantics { this.selected = true } else Modifier)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(fill)
                    .then(
                        if (onClick != null) Modifier.clickable(source, indication = appFocusRing(source, androidx.compose.ui.graphics.RectangleShape), role = Role.Button, onClick = onClick)
                        else Modifier
                    )
                    .heightIn(min = design.spacing.rowMinHeight)
                    .padding(horizontal = inset, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (leadingIcon != null) {
                    if (design.isSanctuary) Icon(leadingIcon, null, tint = if (selected) scheme.primary else p.textPrimary, modifier = Modifier.size(26.dp))
                    else AppIconWell(leadingIcon)
                    Spacer(Modifier.width(14.dp))
                }
                // Large text: a trailing value would leave the title a sliver of width, so it joins the second line.
                val stacked = appLargeText() && !trailingText.isNullOrBlank() && trailingText.length > 2 // a ✓ or a count never stacks
                Column(Modifier.weight(1f)) {
                    // Catholic1 (CATHOLIC1.md §5.3): SemiBold 17 title over a 15 subtitle, a clear two-step hierarchy.
                    Text(title, style = if (design.isCatholic1) styles.headline else styles.body, color = if (selected) scheme.primary else p.textPrimary)
                    val second = if (stacked) listOfNotNull(subtitle, trailingText).joinToString(" · ") else subtitle
                    if (second != null) {
                        Spacer(Modifier.height(2.dp))
                        Text(second, style = if (design.isCatholic1) styles.subhead else styles.footnote, color = p.textSecondary)
                    }
                }
                if (trailingText != null && !stacked) {
                    Spacer(Modifier.width(10.dp))
                    Text(
                        trailingText,
                        style = styles.subhead,
                        color = p.textSecondary,
                        maxLines = appMaxLines(1),
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 130.dp)
                    )
                }
                if (showsNavigationAffordance && onClick != null) {
                    Spacer(Modifier.width(10.dp))
                    AppChevron()
                }
            }
            if (!inCard) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = inset + if (leadingIcon != null) (if (design.isSanctuary) 40.dp else 50.dp) else 0.dp)
                        .height(0.5.dp)
                        .background(p.separator)
                )
            }
        }
    }

    @Composable
    override fun Divider(modifier: Modifier) {
        val design = LocalAppDesign.current
        val inCard = LocalInsideCard.current
        Box(
            modifier
                .fillMaxWidth()
                .padding(horizontal = if (inCard) 0.dp else design.spacing.gutter)
                .height(0.5.dp)
                .background(design.palette.separator)
        )
    }

    /** Lumen's ornament is space. */
    @Composable
    override fun Ornament(modifier: Modifier) {
        val design = LocalAppDesign.current
        if (design.isSanctuary) Row(modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.weight(1f).height(0.5.dp).background(design.palette.hairline))
            Text("✦", style = LocalAppTextStyles.current.caption, color = design.palette.gold,
                modifier = Modifier.semantics { contentDescription = "" })
            Box(Modifier.weight(1f).height(0.5.dp).background(design.palette.hairline))
        } else Spacer(modifier.height(8.dp))
    }

    // -------------------------------------------------------------- inputs

    @Composable
    override fun PrimaryButton(label: String, onClick: () -> Unit, enabled: Boolean, leadingIcon: ImageVector?, modifier: Modifier) {
        AppPrimaryCapsule(label, onClick, modifier, leadingIcon, enabled, fillWidth = false)
    }

    @Composable
    override fun SecondaryButton(label: String, onClick: () -> Unit, enabled: Boolean, leadingIcon: ImageVector?, modifier: Modifier, destructive: Boolean) {
        AppSecondaryCapsule(label, onClick, modifier, leadingIcon, enabled, destructive = destructive)
    }

    @Composable
    override fun SearchField(value: String, onValueChange: (String) -> Unit, placeholder: String, modifier: Modifier) {
        val design = LocalAppDesign.current
        val p = design.palette
        val styles = LocalAppTextStyles.current
        val shape = design.shapes.field
        val compactSearch = LocalCompactSearch.current || LocalHeaderPlacement.current == AppHeaderPlacement.SidePanel
        Row(
            modifier
                .fillMaxWidth()
                .padding(horizontal = if (LocalCompactSearch.current) 0.dp else design.spacing.gutter)
                .heightIn(min = if (compactSearch) 44.dp else 48.dp)
                .lumenGlass(shape, lifted = false)
                .semantics { contentDescription = placeholder }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Search, null, tint = p.textSecondary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(placeholder, style = styles.body, color = p.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = styles.body.copy(color = p.textPrimary),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    @Composable
    override fun SegmentedTabs(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier, optionTags: List<String?>, optionDescriptions: List<String?>, compactOptions: List<String>) {
        if (LocalHeaderPlacement.current == AppHeaderPlacement.SidePanel) {
            val design = LocalAppDesign.current
            val p = design.palette
            val styles = LocalAppTextStyles.current
            Column(modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter)) {
                options.forEachIndexed { index, label ->
                    val active = index == selectedIndex
                    Box(Modifier.fillMaxWidth().heightIn(min = 44.dp)
                        .then(if (active) Modifier.liquidPane(design.shapes.buttonSmall, design.glassSpec(GlassRole.Thumb)) else Modifier)
                        .lumenPress({ onSelect(index) }, role = Role.Tab, shape = design.shapes.buttonSmall).semantics {
                            selected = active
                            optionDescriptions.getOrNull(index)?.let { contentDescription = it }
                        }
                        .then(optionTags.getOrNull(index)?.let { Modifier.testTag(it) } ?: Modifier)
                        .padding(horizontal = 12.dp, vertical = 8.dp), contentAlignment = Alignment.CenterStart) {
                        Text(label, style = styles.subhead.copy(fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium),
                            color = if (active && design.isSanctuary) p.accent else if (active && design.opaqueMaterial()) design.onThumb() else if (active) p.textPrimary else p.textSecondary,
                            modifier = if (optionDescriptions.getOrNull(index) != null) Modifier.clearAndSetSemantics {} else Modifier)
                    }
                }
            }
            return
        }
        val design = LocalAppDesign.current
        val p = design.palette
        val styles = LocalAppTextStyles.current
        val shape = design.shapes.buttonSmall
        if (options.isEmpty()) return
        val opaque = design.opaqueMaterial()
        val thumb = design.glassSpec(GlassRole.Thumb)
        val onThumb = if (opaque && !design.isSanctuary) design.onThumb() else if (design.isSanctuary) p.onAction else p.textPrimary
        BoxWithConstraints(modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter)) {
            val density = LocalDensity.current
            val measure = rememberTextMeasurer()
            val labelStyle = styles.subhead.copy(fontWeight = FontWeight.SemiBold)
            fun textWidthsOf(labels: List<String>) = labels.map { label ->
                measure.measure(AnnotatedString(label), labelStyle, maxLines = 1).size.width / density.density
            }
            fun widthsOf(labels: List<String>, pad: Float, scale: Float = 1f) =
                textWidthsOf(labels).map { (it * scale + 2 * pad).coerceAtLeast(48f) }
            fun trackOf(gap: Float, edge: Float) = maxWidth.value - 2 * edge - (options.size - 1) * gap
            val track = trackOf(4f, 4f)
            fun fits(w: List<Float>) = w.sum() <= track
            // Full words first, with a little less padding if that is all they need; where they still
            // cannot share the track (320 dp at 130 % text), the compact words, and only then less
            // padding around them. Last, the compact words step down in size, never below the
            // labels' size at 100 % text, keeping 6 dp beside each word. Tightest, the gaps and the
            // track's edge narrow to 2 dp and only the selected word keeps 6 dp (4 dp beside the
            // others), its 4 dp more reserved whichever segment is chosen, so nothing jumps when
            // the selection moves. A track that still cannot fit scrolls.
            val compact = compactOptions.size == options.size
            val fullWidths = widthsOf(options, 12f)
            // The app's own text size and the system's together: never smaller than at 100 %.
            val floor = 1f / (com.example.ui.theme.LocalAppFontScale.current * density.fontScale).coerceAtLeast(1f)
            fun shrinkIn(room: Float, pad: Float, reserve: Float = 0f): Float? = if (!compact) null else {
                val text = textWidthsOf(compactOptions).sum() + options.size * 1f
                (((room - options.size * 2 * pad - reserve) / text).coerceAtMost(1f)).takeIf { it >= floor }
            }
            val selectedExtra = 4f // 6 dp beside the selected word against 4 dp beside the others.
            val shrinkNormal = shrinkIn(track, 6f)
            val shrinkTight = shrinkIn(trackOf(2f, 2f), 4f, selectedExtra)
            // Labels, padding beside each word, word scale, the gap between segments (also the
            // track's edge), and whether the selected segment alone takes [selectedExtra].
            data class Fit(val labels: List<String>, val pad: Float, val scale: Float = 1f, val gap: Float = 4f, val tight: Boolean = false)
            val fit = when {
                fits(fullWidths) || !compact -> Fit(options, 12f)
                fits(widthsOf(options, 8f)) -> Fit(options, 8f)
                fits(widthsOf(compactOptions, 12f)) -> Fit(compactOptions, 12f)
                fits(widthsOf(compactOptions, 8f)) -> Fit(compactOptions, 8f)
                fits(widthsOf(compactOptions, 6f)) -> Fit(compactOptions, 6f)
                shrinkNormal != null -> Fit(compactOptions, 6f, shrinkNormal)
                shrinkTight != null -> Fit(compactOptions, 4f, shrinkTight, gap = 2f, tight = true)
                else -> Fit(compactOptions, 12f)
            }
            val labels = fit.labels
            val hPad = fit.pad
            val labelScale = fit.scale
            val gapDp = fit.gap
            val usable = trackOf(gapDp, gapDp)
            val widths = if (labels === options && hPad == 12f) fullWidths else widthsOf(labels, hPad, labelScale)
            val slotWidth = usable / options.size
            val uneven = widths.any { it > slotWidth }
            // Labels too wide for equal slots but that fit together share the track in proportion to
            // their width (four segments on a phone); only a track that cannot fit them scrolls.
            val proportional = uneven && widths.sum() + (if (fit.tight) selectedExtra else 0f) <= usable
            val scrolling = uneven && !proportional
            val initialOffset = if (scrolling) ((widths.take(selectedIndex.coerceAtLeast(0)).sum() + selectedIndex * 4f) * density.density).toInt() else 0
            val scrollState = rememberScrollState(initial = initialOffset)
            val still = design.reduceMotion || androidx.compose.ui.platform.LocalInspectionMode.current
            val position by animateFloatAsState(
                selectedIndex.coerceIn(0, options.lastIndex).toFloat(),
                if (still) androidx.compose.animation.core.snap()
                else androidx.compose.animation.core.spring(dampingRatio = 0.76f, stiffness = 420f),
                label = "segmentThumb"
            )
            // Tightest mode: each slot is its word plus 4 dp a side and a share of any room left; the
            // selected one (following the thumb) has 4 dp more, so its word keeps 6 dp a side.
            fun tightSlots(at: Float): List<Float> {
                val spare = (usable - widths.sum() - selectedExtra).coerceAtLeast(0f)
                return widths.mapIndexed { i, w ->
                    w + spare * w / widths.sum() + selectedExtra * (1f - kotlin.math.abs(at - i)).coerceIn(0f, 1f)
                }
            }
            // Five or more words that cannot share one line even compact take two, so none hides off the edge;
            // each word has room in proportion to its width, so none breaks (more lines at the largest text).
            if (scrolling && compact && options.size >= 5) {
                fun rowsFit(words: List<String>, count: Int) = textWidthsOf(words).chunked(count).all { row ->
                    row.sum() + row.size * 12f + (row.size - 1) * 4f <= maxWidth.value - 8f
                }
                val most = (options.size + 1) / 2
                val rowLabels = if (rowsFit(options, most)) options else compactOptions
                val perRow = (most downTo 1).firstOrNull { rowsFit(rowLabels, it) } ?: 1
                val rowWidths = textWidthsOf(rowLabels)
                // Concentric with the 48 dp segments: a full capsule this tall would cut the corner ones.
                val trackShape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp)
                Column(Modifier.fillMaxWidth().lumenGlass(trackShape, lifted = false).clip(trackShape).padding(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    options.indices.chunked(perRow).forEach { row ->
                        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            row.forEach { index ->
                                val active = index == selectedIndex
                                val description = optionDescriptions.getOrNull(index) ?: options[index].takeIf { it != rowLabels[index] }
                                Box(
                                    Modifier.weight(rowWidths[index] + 12f).fillMaxHeight().heightIn(min = 48.dp)
                                        .then(if (!active) Modifier else if (design.isSanctuary) Modifier.clip(shape).background(p.action) else Modifier.liquidPane(shape, thumb))
                                        .clip(shape)
                                        .lumenPress({ onSelect(index) }, role = Role.Tab, shape = shape)
                                        .semantics { selected = active; description?.let { contentDescription = it } }
                                        .then(optionTags.getOrNull(index)?.let { Modifier.testTag(it) } ?: Modifier)
                                        .padding(horizontal = 4.dp, vertical = 11.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(rowLabels[index], style = styles.subhead.copy(fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium),
                                        color = if (active) onThumb else if (design.isCatholic1) p.textPrimary else p.textSecondary,
                                        textAlign = TextAlign.Center,
                                        modifier = if (description != null) Modifier.clearAndSetSemantics {} else Modifier)
                                }
                            }
                        }
                    }
                }
                return@BoxWithConstraints
            }
            // A scrolling track keeps the chosen segment in view (centred when it can be).
            if (scrolling) LaunchedEffect(selectedIndex) {
                val i = selectedIndex.coerceIn(0, options.lastIndex)
                val start = (4f + widths.take(i).sum() + i * 4f) * density.density
                val target = (start + widths[i] * density.density / 2f - constraints.maxWidth / 2f)
                    .roundToInt().coerceIn(0, scrollState.maxValue)
                if (still) scrollState.scrollTo(target) else scrollState.animateScrollTo(target)
            }
            Box(Modifier.fillMaxWidth().lumenGlass(shape, lifted = false).clip(shape)) {
                // One thumb slides between the slots, equal or (labels too wide for equal slots)
                // proportional to each label; a scrolling track lights the selected item instead.
                if (!scrolling && !design.isSanctuary) {
                    val weights = if (proportional) widths else List(options.size) { 1f }
                    Box(
                        Modifier.matchParentSize().padding(gapDp.dp).layout { measurable, constraints ->
                            val gap = gapDp.dp.toPx()
                            val free = constraints.maxWidth - gap * (options.size - 1)
                            val slots = if (fit.tight) tightSlots(position).let { t -> t.map { free * it / t.sum() } }
                                else weights.map { free * it / weights.sum() }
                            val starts = slots.runningFold(0f) { x, w -> x + w + gap }
                            // Between two slots the thumb moves and resizes with the same spring.
                            val from = position.toInt().coerceIn(0, options.lastIndex)
                            val to = (from + 1).coerceAtMost(options.lastIndex)
                            val t = position - from
                            val x = starts[from] + (starts[to] - starts[from]) * t
                            val w = (slots[from] + (slots[to] - slots[from]) * t).roundToInt().coerceAtLeast(0)
                            val placeable = measurable.measure(constraints.copy(minWidth = w, maxWidth = w))
                            layout(constraints.maxWidth, placeable.height) {
                                placeable.place(x.roundToInt(), 0)
                            }
                        }
                    ) { Box(Modifier.fillMaxSize().liquidPane(shape, thumb)) }
                }
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Min)
                        .then(if (scrolling) Modifier.segmentScrollFades(scrollState)
                            .horizontalScroll(scrollState) else Modifier).padding(gapDp.dp),
                    horizontalArrangement = Arrangement.spacedBy(gapDp.dp)
                ) {
                    labels.forEachIndexed { index, label ->
                        val active = index == selectedIndex
                        // A compact word still announces the full option.
                        val description = optionDescriptions.getOrNull(index) ?: options[index].takeIf { it != label }
                        // Catholic1 §5.5: idle segments in primary ink, Medium weight.
                        val ink by animateColorAsState(if (active) onThumb else if (design.isCatholic1) p.textPrimary else p.textSecondary,
                            tween(design.motion.fastMillis), label = "segmentInk")
                        Box(
                            (if (scrolling) Modifier.widthIn(min = 48.dp)
                                else if (fit.tight) Modifier.weight(tightSlots(position)[index])
                                else Modifier.weight(if (proportional) widths[index] else 1f)).heightIn(min = 48.dp)
                                .then(
                                    if (active && design.isSanctuary) Modifier.clip(shape).background(p.action)
                                    else if (active && scrolling) Modifier.liquidPane(shape, thumb)
                                    else Modifier
                                )
                                .clip(shape)
                                .lumenPress({ onSelect(index) }, role = Role.Tab, shape = shape)
                                .semantics {
                                    selected = active
                                    description?.let { contentDescription = it }
                                }
                                .then(optionTags.getOrNull(index)?.let { Modifier.testTag(it) } ?: Modifier)
                                .padding(horizontal = hPad.dp, vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, style = styles.subhead.copy(fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                    fontSize = styles.subhead.fontSize * labelScale),
                                color = ink,
                                maxLines = 1, textAlign = TextAlign.Center,
                                modifier = if (description != null) Modifier.clearAndSetSemantics {} else Modifier)
                        }
                    }
                }
            }
        }
    }

    @Composable
    override fun Chip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
        AppKitChip(label, selected, onClick, modifier)
    }

    // ------------------------------------------------------------- content

    @Composable
    override fun VerseRow(
        number: Int,
        text: String,
        isFirstOfChapter: Boolean,
        hasCommentary: Boolean,
        onClick: (() -> Unit)?,
        modifier: Modifier
    ) {
        val design = LocalAppDesign.current
        val p = design.palette
        val styles = LocalAppTextStyles.current
        val source = remember { MutableInteractionSource() }
        val annotated = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    fontSize = styles.verseNumber.fontSize,
                    fontWeight = FontWeight.SemiBold,
                    color = p.textSecondary,
                    baselineShift = BaselineShift(0.35f)
                )
            ) { append("$number ") }
            append(text)
        }
        Row(
            modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(source, appFocusRing(source, androidx.compose.ui.graphics.RectangleShape), onClick = onClick) else Modifier)
                .padding(horizontal = design.spacing.gutter, vertical = 4.dp)
        ) {
            // `scripture`, not `reading`: readers override this slot with the
            // user's reader font (BibleScreen's Aa choice).
            Text(annotated, style = styles.scripture, color = p.textPrimary, modifier = Modifier.weight(1f))
            if (hasCommentary) {
                Spacer(Modifier.width(8.dp))
                Box(Modifier.padding(top = 12.dp).size(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
            }
        }
    }

    @Composable
    override fun MetricTile(value: String, caption: String, icon: ImageVector?, modifier: Modifier) {
        val design = LocalAppDesign.current
        val p = design.palette
        val styles = LocalAppTextStyles.current
        Column(
            modifier
                .appContentSurface(design.shapes.listGroup)
                .clip(design.shapes.listGroup)
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            if (icon != null) {
                Icon(icon, null, tint = p.textSecondary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.height(10.dp))
            }
            Text(value, style = styles.metric, color = p.textPrimary, maxLines = appMaxLines(1))
            Spacer(Modifier.height(2.dp))
            Text(caption, style = styles.footnote, color = p.textSecondary, maxLines = appMaxLines(2))
        }
    }

    @Composable
    override fun EmptyState(
        title: String,
        body: String?,
        icon: ImageVector?,
        modifier: Modifier,
        illustration: Int?,
        action: (@Composable () -> Unit)?
    ) {
        val design = LocalAppDesign.current
        val p = design.palette
        val styles = LocalAppTextStyles.current
        Column(
            modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter * 2, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (illustration != null) {
                AppStateIllustration(illustration)
            } else {
                Box(Modifier.size(64.dp).lumenGlass(CircleShape), contentAlignment = Alignment.Center) {
                    Icon(icon ?: Icons.Outlined.Inbox, null, tint = p.textSecondary, modifier = Modifier.size(28.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(title, style = styles.headline, color = p.textPrimary, textAlign = TextAlign.Center)
            if (body != null) {
                Spacer(Modifier.height(6.dp))
                Text(body, style = styles.subhead, color = p.textSecondary, textAlign = TextAlign.Center)
            }
            if (action != null) {
                Spacer(Modifier.height(16.dp))
                action()
            }
        }
    }

    @Composable
    override fun Banner(title: String, body: String?, accentColorHex: Long?, onClick: (() -> Unit)?, modifier: Modifier) {
        val design = LocalAppDesign.current
        val p = design.palette
        val styles = LocalAppTextStyles.current
        val dot = accentColorHex?.let { Color(it) } ?: MaterialTheme.colorScheme.primary
        AppGlassSurface(
            modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter),
            shape = design.shapes.listGroup,
            onClick = onClick,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppSeasonDot(dot, size = 12.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, style = styles.headline, color = p.textPrimary)
                    if (body != null) {
                        Spacer(Modifier.height(2.dp))
                        Text(body, style = styles.subhead, color = p.textSecondary)
                    }
                }
                if (onClick != null) {
                    Spacer(Modifier.width(12.dp))
                    AppChevron()
                }
            }
        }
    }
}

/**
 * The compact bar's title in Catholic1: the symbol and the wordmark, about 20 dp
 * tall, then the screen title. On the ivory canvas by day the symbol is the full
 * colour mark and the light wordmark is tinted to the text colour; at night both
 * stay light on navy.
 */
@Composable
private fun Catholic1CompactTitle(title: String, startPad: Dp, endPad: Dp, modifier: Modifier) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val night = design.isDark
    val symbol = rememberAssetBitmap(if (night) "brand/logo_symbol_light.png" else "brand/logo_symbol.png", 96)
    // Navy logotype with its gold "1" by day; the light one on the night canvas. No tint.
    val wordmark = rememberAssetBitmap(if (night) "brand/logo_wordmark_light.png" else "brand/logo_wordmark_navy.png", 240)
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val density = androidx.compose.ui.platform.LocalDensity.current
    androidx.compose.foundation.layout.BoxWithConstraints(modifier) {
        // Owner, 30-nov: the lockup stays at the leading edge and the title is centred on the bar.
        // The title has priority: the logotype steps back when the centred title would touch it
        // (critic, T-071 round 3); if even the symbol is in the way, the title centres in the
        // space that is left rather than overlap anything.
        val titleWidth = remember(title, styles.headline, density) {
            with(density) { measurer.measure(title, styles.headline).size.width.toDp() }
        }
        val gap = 12.dp
        val fullLockup = 24.dp + 4.dp + 56.dp
        val symbolOnly = 24.dp
        fun side(lockup: Dp) = maxOf(startPad + lockup + gap, endPad)
        fun centredFits(lockup: Dp) = titleWidth <= maxWidth - side(lockup) * 2
        val showWordmark = centredFits(fullLockup)
        val centred = showWordmark || centredFits(symbolOnly)
        Row(Modifier.align(Alignment.CenterStart).padding(start = startPad).clearAndSetSemantics {},
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (symbol != null) androidx.compose.foundation.Image(symbol, null, Modifier.size(24.dp))
            if (wordmark != null && showWordmark) androidx.compose.foundation.Image(wordmark, null,
                Modifier.height(12.dp).width(56.dp), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
        }
        val titleSpace = if (centred) Modifier.padding(horizontal = side(if (showWordmark) fullLockup else symbolOnly))
            else Modifier.padding(start = startPad + symbolOnly + gap, end = endPad)
        Text(
            text = title,
            style = styles.headline,
            color = p.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.Center).fillMaxWidth().then(titleSpace).testTag("app_bar_title")
        )
    }
}

/** A scrolling segment track fades out at the edge it can still scroll towards. */
private fun Modifier.segmentScrollFades(scroll: androidx.compose.foundation.ScrollState): Modifier = drawWithContent {
    // Read while drawing, so the edges follow every scroll without a recomposition.
    val back = scroll.value > 0
    val forward = scroll.value < scroll.maxValue
    if (!back && !forward) { drawContent(); return@drawWithContent }
    val fade = 28.dp.toPx().coerceAtMost(size.width / 3f)
    val span = (fade / size.width.coerceAtLeast(1f)).coerceIn(0f, 0.5f)
    drawContext.canvas.saveLayer(androidx.compose.ui.geometry.Rect(Offset.Zero, size), androidx.compose.ui.graphics.Paint())
    drawContent()
    drawRect(
        Brush.horizontalGradient(
            0f to (if (back) Color.Transparent else Color.Black), span to Color.Black,
            (1f - span) to Color.Black, 1f to (if (forward) Color.Transparent else Color.Black)
        ),
        blendMode = androidx.compose.ui.graphics.BlendMode.DstIn
    )
    drawContext.canvas.restore()
}
