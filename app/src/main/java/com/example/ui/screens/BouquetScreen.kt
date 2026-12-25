package com.example.ui.screens

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.data.bouquet.BouquetCodec
import com.example.data.bouquet.BouquetGift
import com.example.data.bouquet.GiftKind
import com.example.data.bouquet.SpiritualBouquet
import com.example.data.liturgy.saintDateLabel
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferencesStore
import com.example.ui.components.SaveFailureNotice
import com.example.ui.design.AppBackHandler
import com.example.ui.design.AppCard
import com.example.ui.design.AppCheckRow
import com.example.ui.design.AppConfirmDialog
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppEmptyState
import com.example.ui.design.AppGlassIconButton
import com.example.ui.design.AppKitChip
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppPrimaryCapsule
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.design.AppSheet
import com.example.ui.design.AppTextButton
import com.example.ui.design.appIsLandscapePhone
import com.example.ui.design.appScreenInsets
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import java.io.File
import java.time.LocalDate
import java.util.UUID
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun AppLanguage.pick(es: String, en: String, pt: String) = when (this) {
    AppLanguage.ES -> es
    AppLanguage.EN -> en
    AppLanguage.PT -> pt
}

internal fun giftLabel(gift: BouquetGift, language: AppLanguage): String = when {
    gift.gift == GiftKind.OTHER -> gift.text
    gift.count == 1 -> gift.gift.one.get(language)
    else -> gift.gift.many.get(language).format(gift.count)
}

/** In portrait the sheet's footer reaches the screen edges; beside the page in landscape it already has its margin. */
@Composable
private fun Modifier.footerEdges(): Modifier =
    if (appIsLandscapePhone()) padding(top = 8.dp) else padding(horizontal = LocalAppDesign.current.spacing.gutter)

/** «Para mamá, en su cumpleaños». The occasion is the person's own words, after a comma. */
internal fun bouquetFor(bouquet: SpiritualBouquet, language: AppLanguage): String =
    listOf(language.pick("Para ", "For ", "Para ") + bouquet.person.trim(), bouquet.occasion.trim()).filter { it.isNotEmpty() }.joinToString(", ")

private fun progress(bouquet: SpiritualBouquet, language: AppLanguage): String =
    if (bouquet.gifts.isEmpty()) language.pick("Sin ofrendas todavía", "No offerings yet", "Ainda sem oferendas")
    else language.pick("${bouquet.offered} de ${bouquet.gifts.size} ofrecidas", "${bouquet.offered} of ${bouquet.gifts.size} offered", "${bouquet.offered} de ${bouquet.gifts.size} oferecidas")

/**
 * Prayers and works offered for one person, each a flower that opens when it is done, and a card to send. Nothing
 * leaves the phone unless the card is sent.
 */
@Composable
internal fun SpiritualBouquetScreen(
    store: UserPreferencesStore, language: AppLanguage, today: LocalDate,
    /** The app's centred column for lists in landscape. An open bouquet uses the whole width instead. */
    listFrame: @Composable (@Composable () -> Unit) -> Unit
) {
    val saved by store.bouquets.collectAsState(initial = null)
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    var editing by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val bouquets = saved ?: return
    val open = bouquets.firstOrNull { it.id == openId }
    if (open != null) {
        AppBackHandler { openId = null }
        BouquetPage(open, store, language, today, onEdit = { editing = true }) { openId = null }
    } else listFrame { BouquetList(bouquets, language, onNew = { editing = true }) { openId = it } }

    if (editing) BouquetWordsSheet(open, language, onDismiss = { editing = false }) { person, occasion, from ->
        editing = false
        val now = System.currentTimeMillis()
        val next = open?.copy(person = person, occasion = occasion, from = from)
            ?: SpiritualBouquet(UUID.randomUUID().toString(), person, occasion, from, createdAt = now)
        scope.launch { store.saveBouquet(next); openId = next.id }
    }
}

@Composable
private fun BouquetList(bouquets: List<SpiritualBouquet>, language: AppLanguage, onNew: () -> Unit, onOpen: (String) -> Unit) {
    val gutter = Modifier.padding(horizontal = LocalAppDesign.current.spacing.gutter)
    val create = language.pick("Crear un ramillete", "Create a bouquet", "Criar um ramalhete")
    BouquetColumn("bouquet_list") {
        item(key = "head") {
            AppDetailHeader(
                language.pick("Ramillete espiritual", "Spiritual bouquet", "Ramalhete espiritual"),
                meta = language.pick("Oraciones y obras por alguien", "Prayers and works for someone", "Orações e obras por alguém")
            )
        }
        if (bouquets.isEmpty()) item(key = "empty") {
            AppEmptyState(
                title = language.pick("Regala tu oración", "Give your prayer", "Dê a sua oração"),
                body = language.pick(
                    "Ofrece Misas, Rosarios o sacrificios por una persona. Cuando quieras, envíale una tarjeta.",
                    "Offer Masses, Rosaries or sacrifices for someone. Whenever you like, send them a card.",
                    "Ofereça Missas, Rosários ou sacrifícios por uma pessoa. Quando quiser, envie um cartão a ela."
                ),
                icon = Icons.Outlined.VolunteerActivism,
                action = { AppPrimaryCapsule(create, onNew, fillWidth = false, tag = "bouquet_new") }
            )
        } else {
            item(key = "list") {
                AppListGroup {
                    bouquets.forEach { b ->
                        AppListRow(bouquetFor(b, language), subtitle = progress(b, language), leadingIcon = Icons.Outlined.VolunteerActivism,
                            onClick = { onOpen(b.id) }, modifier = Modifier.testTag("bouquet_row"))
                    }
                }
            }
            item(key = "new") { Box(gutter) { AppPrimaryCapsule(create, onNew, tag = "bouquet_new") } }
        }
    }
}

@Composable
private fun BouquetColumn(tag: String, content: LazyListScope.() -> Unit) = LazyColumn(
    Modifier.fillMaxSize().testTag(tag), contentPadding = PaddingValues(bottom = appScreenInsets().calculateBottomPadding() + 32.dp),
    verticalArrangement = Arrangement.spacedBy(LocalAppDesign.current.spacing.cardGap), content = content
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BouquetPage(
    bouquet: SpiritualBouquet, store: UserPreferencesStore, language: AppLanguage, today: LocalDate, onEdit: () -> Unit, onGone: () -> Unit
) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val palette = design.palette
    val gutter = Modifier.padding(horizontal = design.spacing.gutter)
    val scope = rememberCoroutineScope()
    var giftId by rememberSaveable { mutableStateOf<String?>(null) }
    var card by rememberSaveable { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf(false) }
    fun change(edit: (SpiritualBouquet) -> SpiritualBouquet) { scope.launch { store.updateBouquet(bouquet.id, edit) } }

    val flowers: @Composable (Modifier) -> Unit = { modifier ->
        AppCard(modifier.fillMaxWidth().testTag("bouquet_flowers")) {
            BouquetDrawing(bouquet, palette.textPrimary, palette.textSecondary, Modifier.fillMaxWidth().height(150.dp))
            Spacer(Modifier.height(8.dp))
            Text(progress(bouquet, language), style = styles.headline, color = palette.textPrimary, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite })
        }
    }
    val actions: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppPrimaryCapsule(language.pick("Añadir una ofrenda", "Add an offering", "Adicionar uma oferenda"), { giftId = "" },
                    enabled = bouquet.gifts.size < BouquetCodec.MAX_GIFTS, fillWidth = false, tag = "bouquet_add")
                if (bouquet.gifts.isNotEmpty()) AppSecondaryCapsule(language.pick("Ver tarjeta", "See card", "Ver cartão"), { card = true }, tag = "bouquet_card")
            }
            Text(
                language.pick("Solo sale del teléfono si envías la tarjeta.", "It only leaves the phone if you send the card.", "Só sai do telefone se você enviar o cartão."),
                style = styles.footnote, color = palette.textSecondary, modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
    val gifts: @Composable (Modifier) -> Unit = { modifier ->
        if (bouquet.gifts.isNotEmpty()) AppListGroup(modifier.testTag("bouquet_gifts")) {
            bouquet.gifts.forEachIndexed { index, gift ->
                AppCheckRow(
                    giftLabel(gift, language), gift.offeredOn != null,
                    onToggle = {
                        val day = if (gift.offeredOn == null) today.toEpochDay() else null
                        change { b -> b.copy(gifts = b.gifts.map { if (it.id == gift.id) it.copy(offeredOn = day) else it }) }
                    },
                    subtitle = gift.offeredOn?.let {
                        val date = LocalDate.ofEpochDay(it)
                        val label = saintDateLabel(date.monthValue, date.dayOfMonth, language)
                        language.pick("Ofrecida el $label", "Offered on $label", "Oferecida em $label")
                    } ?: language.pick("Pendiente", "Pending", "Pendente"),
                    onOpen = { giftId = gift.id }, showDivider = index < bouquet.gifts.lastIndex,
                    tag = "bouquet_gift_$index", checkTag = "bouquet_check_$index"
                )
            }
        }
    }
    val manage: @Composable (Modifier) -> Unit = { modifier ->
        FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppTextButton(language.pick("Cambiar los datos", "Edit details", "Alterar os dados"), onEdit, Modifier.testTag("bouquet_edit"))
            AppTextButton(language.pick("Eliminar ramillete", "Delete bouquet", "Excluir ramalhete"), { deleting = true }, Modifier.testTag("bouquet_delete"))
        }
    }

    val wide = appIsLandscapePhone()
    BouquetColumn("bouquet_page") {
        item(key = "head") {
            AppDetailHeader(language.pick("Ramillete espiritual", "Spiritual bouquet", "Ramalhete espiritual"), meta = bouquetFor(bouquet, language))
        }
        item(key = "failure") { SaveFailureNotice("preferences:${BouquetCodec.key(bouquet.id)}", language) }
        if (wide) item(key = "wide") {
            // The list brings its own side margins.
            Row(Modifier.padding(start = LocalAppDesign.current.spacing.gutter)) {
                Column(Modifier.weight(0.42f), verticalArrangement = Arrangement.spacedBy(12.dp)) { flowers(Modifier); manage(Modifier) }
                Column(Modifier.weight(0.58f), verticalArrangement = Arrangement.spacedBy(12.dp)) { gifts(Modifier); actions(gutter) }
            }
        } else {
            item(key = "flowers") { flowers(gutter) }
            item(key = "gifts") { gifts(Modifier) }
            item(key = "actions") { actions(gutter) }
            item(key = "manage") { manage(gutter) }
        }
    }

    giftId?.let { id ->
        val current = bouquet.gifts.firstOrNull { it.id == id }
        GiftSheet(current, language, onDismiss = { giftId = null }, onRemove = {
            giftId = null
            change { b -> b.copy(gifts = b.gifts.filterNot { it.id == id }) }
        }) { kind, count, text ->
            giftId = null
            change { b ->
                if (current != null) b.copy(gifts = b.gifts.map { if (it.id == id) it.copy(kind = kind.name, count = count, text = text) else it })
                else b.copy(gifts = b.gifts + BouquetGift(UUID.randomUUID().toString(), kind.name, count, text))
            }
        }
    }
    if (card) CardSheet(bouquet, language) { card = false }
    if (deleting) AppConfirmDialog(
        title = language.pick("¿Eliminar este ramillete?", "Delete this bouquet?", "Excluir este ramalhete?"),
        message = language.pick("Se borrarán sus ofrendas de este teléfono.", "Its offerings will be erased from this phone.", "Suas oferendas serão apagadas deste telefone."),
        confirmLabel = language.pick("Eliminar", "Delete", "Excluir"), dismissLabel = language.pick("Cancelar", "Cancel", "Cancelar"),
        onConfirm = { deleting = false; onGone(); scope.launch { store.deleteBouquet(bouquet.id) } }, onDismiss = { deleting = false },
        destructive = true, tag = "bouquet_delete_dialog"
    )
}

// ------------------------------------------------------------------ sheets

@Composable
private fun SheetColumn(content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.padding(horizontal = LocalAppDesign.current.spacing.gutter).padding(bottom = 16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp), content = content
)

@Composable
private fun BouquetWordsSheet(bouquet: SpiritualBouquet?, language: AppLanguage, onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var person by rememberSaveable { mutableStateOf(bouquet?.person.orEmpty()) }
    var occasion by rememberSaveable { mutableStateOf(bouquet?.occasion.orEmpty()) }
    var from by rememberSaveable { mutableStateOf(bouquet?.from.orEmpty()) }
    @Composable
    fun Field(label: String, value: String, example: String, tag: String, set: (String) -> Unit) = Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = LocalAppTextStyles.current.subhead, color = LocalAppDesign.current.palette.textPrimary, modifier = Modifier.clearAndSetSemantics { })
        GlassField(value, { set(it.take(BouquetCodec.MAX_TEXT)) }, example, tag, singleLine = true, spokenLabel = label)
    }
    AppSheet(
        onDismiss = onDismiss, tag = "bouquet_words",
        title = if (bouquet == null) language.pick("Nuevo ramillete", "New bouquet", "Novo ramalhete") else language.pick("Datos del ramillete", "Bouquet details", "Dados do ramalhete"),
        footer = {
            AppPrimaryCapsule(if (bouquet == null) language.pick("Crear", "Create", "Criar") else language.pick("Guardar", "Save", "Salvar"),
                { onSave(person.trim(), occasion.trim(), from.trim()) }, Modifier.weight(1f).footerEdges(), enabled = person.isNotBlank(), tag = "bouquet_save")
        }
    ) {
        SheetColumn {
            Field(language.pick("Para quién", "For whom", "Para quem"), person, language.pick("mamá", "Mum", "mamãe"), "bouquet_person") { person = it }
            Field(language.pick("Ocasión (opcional)", "Occasion (optional)", "Ocasião (opcional)"), occasion, language.pick("en su cumpleaños", "on her birthday", "no aniversário dela"), "bouquet_occasion") { occasion = it }
            Field(language.pick("De parte de (opcional)", "From (optional)", "Da parte de (opcional)"), from, language.pick("Tu nombre", "Your name", "Seu nome"), "bouquet_from") { from = it }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GiftSheet(gift: BouquetGift?, language: AppLanguage, onDismiss: () -> Unit, onRemove: () -> Unit, onSave: (GiftKind, Int, String) -> Unit) {
    val styles = LocalAppTextStyles.current
    val palette = LocalAppDesign.current.palette
    var kindName by rememberSaveable { mutableStateOf((gift?.gift ?: GiftKind.MASS).name) }
    var count by rememberSaveable { mutableIntStateOf(gift?.count ?: 1) }
    var text by rememberSaveable { mutableStateOf(gift?.text.orEmpty()) }
    val kind = GiftKind.valueOf(kindName)
    AppSheet(
        onDismiss = onDismiss, tag = "bouquet_gift_sheet",
        title = if (gift == null) language.pick("Añadir una ofrenda", "Add an offering", "Adicionar uma oferenda") else language.pick("Cambiar la ofrenda", "Edit the offering", "Alterar a oferenda"),
        footer = {
            AppPrimaryCapsule(if (gift == null) language.pick("Añadir", "Add", "Adicionar") else language.pick("Guardar", "Save", "Salvar"),
                { if (kind == GiftKind.OTHER) onSave(kind, 1, text.trim()) else onSave(kind, count, "") },
                Modifier.weight(1f).footerEdges(), enabled = kind != GiftKind.OTHER || text.isNotBlank(), tag = "bouquet_gift_save")
        }
    ) {
        SheetColumn {
            // How many comes first: in landscape the kinds would push it under the button.
            if (kind == GiftKind.OTHER) GlassField(text, { text = it.take(BouquetCodec.MAX_TEXT) },
                language.pick("Escribe tu ofrenda", "Write your offering", "Escreva sua oferenda"), "gift_text", singleLine = true)
            else Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(giftLabel(BouquetGift("x", kind.name, count), language), style = styles.headline, color = palette.textPrimary,
                    modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite })
                AppGlassIconButton(Icons.Outlined.Remove, language.pick("Una menos", "One fewer", "Uma a menos"), { if (count > 1) count-- }, tag = "gift_less")
                AppGlassIconButton(Icons.Outlined.Add, language.pick("Una más", "One more", "Mais uma"), { if (count < 99) count++ }, tag = "gift_more")
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GiftKind.entries.forEach { AppKitChip(it.chip.get(language), it == kind, { kindName = it.name }, Modifier.testTag("gift_kind_${it.name.lowercase()}")) }
            }
            if (gift != null) AppTextButton(language.pick("Quitar esta ofrenda", "Remove this offering", "Remover esta oferenda"), onRemove, Modifier.testTag("gift_remove"))
        }
    }
}

// ------------------------------------------------------------------ the card

private val CardPaper = Color(0xFFFBF7EC)
private val CardInk = Color(0xFF10294F)
private val CardQuiet = Color(0xFF5B6475)
private val CardGold = Color(0xFFC79A3B)

@Composable
private fun CardSheet(bouquet: SpiritualBouquet, language: AppLanguage, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val layer = rememberGraphicsLayer()
    var failed by rememberSaveable { mutableStateOf(false) }
    AppSheet(
        onDismiss = onDismiss, title = language.pick("Tarjeta", "Card", "Cartão"), tag = "bouquet_card_sheet",
        footer = {
            AppPrimaryCapsule(language.pick("Enviar tarjeta", "Send card", "Enviar cartão"), {
                scope.launch {
                    failed = runCatching {
                        val picture = layer.toImageBitmap().asAndroidBitmap()
                        val file = withContext(Dispatchers.IO) { writeCard(context, picture) }
                        context.startActivity(cardIntent(context, file, cardText(bouquet, language), language))
                    }.isFailure
                }
            }, Modifier.weight(1f).footerEdges(), tag = "bouquet_send")
        }
    ) {
        SheetColumn {
            BouquetCard(bouquet, language, Modifier.align(Alignment.CenterHorizontally).widthIn(max = 420.dp).drawWithContent {
                drawContent()
                layer.record { this@drawWithContent.drawContent() }
            })
            if (failed) Text(language.pick("No se pudo preparar la tarjeta. Inténtalo de nuevo.", "The card could not be prepared. Try again.", "Não foi possível preparar o cartão. Tente novamente."),
                style = LocalAppTextStyles.current.footnote, color = LocalAppDesign.current.palette.textPrimary, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        }
    }
}

/** Always by day: the card is a picture that travels, not a screen that follows the theme. */
@Composable
private fun BouquetCard(bouquet: SpiritualBouquet, language: AppLanguage, modifier: Modifier) {
    val styles = LocalAppTextStyles.current
    val done = bouquet.gifts.filter { it.offeredOn != null }
    val pending = bouquet.gifts - done.toSet()
    @Composable
    fun Lines(title: String, gifts: List<BouquetGift>) {
        if (gifts.isEmpty()) return
        Text(title, style = styles.footnote, color = CardQuiet, modifier = Modifier.padding(top = 14.dp, bottom = 2.dp))
        gifts.forEach { Text(giftLabel(it, language), style = styles.reading, color = CardInk, textAlign = TextAlign.Center) }
    }
    Column(
        modifier.fillMaxWidth().background(CardPaper).padding(12.dp).border(1.dp, CardGold, RoundedCornerShape(4.dp)).padding(horizontal = 20.dp, vertical = 24.dp)
            .testTag("bouquet_card_picture"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BouquetDrawing(bouquet, CardInk, CardQuiet, Modifier.fillMaxWidth().height(140.dp))
        Spacer(Modifier.height(12.dp))
        Text(language.pick("Ramillete espiritual", "Spiritual bouquet", "Ramalhete espiritual"), style = styles.title2, color = CardInk,
            textAlign = TextAlign.Center, modifier = Modifier.semantics { heading() })
        Text(bouquetFor(bouquet, language), style = styles.body, color = CardInk, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
        Lines(language.pick("He ofrecido por ti", "I have offered for you", "Ofereci por você"), done)
        Lines(language.pick("Y voy a ofrecer", "And I will offer", "E vou oferecer").let { if (done.isEmpty()) language.pick("Voy a ofrecer por ti", "I will offer for you", "Vou oferecer por você") else it }, pending)
        if (bouquet.from.isNotBlank()) Text(bouquet.from, style = styles.headline, color = CardInk, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 18.dp))
    }
}

internal fun cardText(bouquet: SpiritualBouquet, language: AppLanguage): String = buildString {
    append(language.pick("Ramillete espiritual", "Spiritual bouquet", "Ramalhete espiritual")).append('\n').append(bouquetFor(bouquet, language)).append('\n')
    val done = bouquet.gifts.filter { it.offeredOn != null }
    fun lines(title: String, gifts: List<BouquetGift>) { if (gifts.isNotEmpty()) { append('\n').append(title).append(":\n"); gifts.forEach { append("• ").append(giftLabel(it, language)).append('\n') } } }
    lines(language.pick("He ofrecido por ti", "I have offered for you", "Ofereci por você"), done)
    lines(language.pick("Voy a ofrecer", "I will offer", "Vou oferecer"), bouquet.gifts - done.toSet())
    if (bouquet.from.isNotBlank()) append('\n').append(bouquet.from)
}.trim()

/** One file, replaced each time: the last card, in the cache, readable only by the app it is sent to. */
private fun writeCard(context: Context, picture: Bitmap): File {
    val file = File(context.cacheDir, "bouquet-card/card.png").also { it.parentFile?.mkdirs() }
    // A hardware bitmap cannot be compressed on every version.
    val plain = if (picture.config == Bitmap.Config.ARGB_8888) picture else picture.copy(Bitmap.Config.ARGB_8888, false)
    file.outputStream().use { check(plain.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    return file
}

private fun cardIntent(context: Context, file: File, text: String, language: AppLanguage): Intent {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.errorreports", file)
    val title = language.pick("Enviar tarjeta", "Send card", "Enviar cartão")
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, text)
        clipData = ClipData.newRawUri(title, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    return Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}

// ------------------------------------------------------------------ the drawing

private val Stem = Color(0xFF4F7D54)
private val Petal = Color(0xFFFFFDF6)
private val Heart = Color(0xFFDDA83A)
private const val MaxFlowers = 9

/** One flower per offering, open when it is done and dotted while it is pending. Beyond nine the count speaks. */
@Composable
private fun BouquetDrawing(bouquet: SpiritualBouquet, ink: Color, quiet: Color, modifier: Modifier) {
    val done = bouquet.offered.coerceAtMost(MaxFlowers)
    val total = bouquet.gifts.size.coerceIn(1, MaxFlowers)
    Canvas(modifier.clearAndSetSemantics { }) {
        val tie = Offset(size.width / 2, size.height * 0.88f)
        val radius = size.height * if (total <= 5) 0.125f else 0.105f
        val spread = when (total) { 1 -> 0f; 2 -> 34f; 3 -> 62f; 4 -> 88f; 5 -> 108f; else -> 128f }
        val heads = List(total) { i ->
            val angle = (-spread / 2 + if (total == 1) 0f else spread * i / (total - 1)) * PI.toFloat() / 180f
            // With many flowers every other one stands lower, so their petals do not touch.
            val length = size.height * if (total > 5 && i % 2 == 1) 0.50f else 0.72f
            Offset(tie.x + sin(angle) * length * 1.15f, tie.y - cos(angle) * length)
        }
        heads.forEachIndexed { i, head ->
            val bend = Offset(tie.x + (head.x - tie.x) * 0.25f, tie.y - (tie.y - head.y) * 0.55f)
            drawPath(Path().apply { moveTo(tie.x, tie.y); quadraticTo(bend.x, bend.y, head.x, head.y) }, Stem, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
            val side = if (head.x < tie.x || (total == 1 && i == 0)) -1 else 1
            rotate(side * 50f, bend) { drawOval(Stem, Offset(bend.x - radius * 0.22f, bend.y - radius * 0.95f), Size(radius * 0.44f, radius * 0.95f)) }
        }
        heads.forEachIndexed { i, head -> flower(head, radius, open = i < done, ink = ink, quiet = quiet) }
        val bow = Size(radius * 1.7f, radius * 0.6f)
        drawRoundRect(ink, Offset(tie.x - bow.width / 2, tie.y - bow.height / 2), bow, CornerRadius(bow.height / 2))
    }
}

private fun DrawScope.flower(centre: Offset, radius: Float, open: Boolean, ink: Color, quiet: Color) {
    val petal = Size(radius * 0.92f, radius * 1.06f)
    val stroke = if (open) Stroke(1.5.dp.toPx()) else Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx())))
    repeat(5) { n ->
        rotate(n * 72f, centre) {
            val at = Offset(centre.x - petal.width / 2, centre.y - petal.height - radius * 0.08f)
            if (open) drawOval(Petal, at, petal)
            drawOval(if (open) CardInk.takeIf { ink == CardInk } ?: ink.copy(alpha = 0.85f) else quiet, at, petal, style = stroke)
        }
    }
    if (open) drawCircle(Heart, radius * 0.34f, centre) else drawCircle(quiet, radius * 0.24f, centre, style = stroke)
}
