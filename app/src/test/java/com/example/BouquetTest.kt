package com.example

import com.example.data.bouquet.BouquetCodec
import com.example.data.bouquet.BouquetGift
import com.example.data.bouquet.GiftKind
import com.example.data.bouquet.SpiritualBouquet
import com.example.data.models.AppLanguage
import com.example.ui.screens.cardText
import com.example.ui.screens.giftLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BouquetTest {
    private val base = SpiritualBouquet("a-1", "mamá", "en su cumpleaños", "Ana", 1, 10,
        listOf(BouquetGift("g1", "MASS"), BouquetGift("g2", "ROSARY", 3), BouquetGift("g3", "OTHER", 1, "Ayudar en casa")))
    private val key = BouquetCodec.key("a-1")

    @Test fun roundTripAndRejection() {
        assertEquals(base, BouquetCodec.decode(key, BouquetCodec.encode(base)))
        assertNull(BouquetCodec.decode("bouquet_other", BouquetCodec.encode(base)))
        assertNull(BouquetCodec.decode(key, "{broken"))
        assertNull(BouquetCodec.decode(key, "{}"))
        assertNull(BouquetCodec.decode(key, BouquetCodec.encode(base.copy(person = " "))))
    }

    @Test fun mergeKeepsEveryOfferingAndNeverUndoesOne() {
        val local = base.copy(updatedAt = 20, person = "Mamá", gifts = listOf(base.gifts[0], base.gifts[1].copy(offeredOn = 9)))
        val incoming = base.copy(gifts = listOf(base.gifts[0].copy(offeredOn = 5), base.gifts[1].copy(offeredOn = 7), base.gifts[2]))
        val one = BouquetCodec.decode(key, BouquetCodec.merge(key, BouquetCodec.encode(local), BouquetCodec.encode(incoming)))!!
        val two = BouquetCodec.decode(key, BouquetCodec.merge(key, BouquetCodec.encode(incoming), BouquetCodec.encode(local)))!!
        assertEquals(one, two)
        assertEquals("Mamá", one.person)
        assertEquals(listOf(5L, 7L, null), one.gifts.map { it.offeredOn })
        val raw = BouquetCodec.encode(one)
        assertEquals(raw, BouquetCodec.merge(key, raw, raw))
        assertEquals(raw, BouquetCodec.merge(key, raw, "{broken"))
    }

    @Test fun wordsInEveryLanguage() {
        AppLanguage.entries.forEach { language ->
            GiftKind.entries.filter { it != GiftKind.OTHER }.forEach { kind ->
                assertTrue(giftLabel(BouquetGift("x", kind.name), language).isNotBlank())
                val many = giftLabel(BouquetGift("x", kind.name, 12), language)
                assertTrue(many, many.startsWith("12 "))
            }
        }
        val card = cardText(base.copy(gifts = base.gifts.mapIndexed { i, g -> if (i == 1) g.copy(offeredOn = 1) else g }), AppLanguage.ES)
        assertTrue(card, "He ofrecido por ti:\n• 3 Rosarios" in card && "Voy a ofrecer:\n• Una Misa\n• Ayudar en casa" in card && card.endsWith("Ana"))
        assertFalse("null" in card)
    }
}
