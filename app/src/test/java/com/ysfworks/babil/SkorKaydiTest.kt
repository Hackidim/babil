package com.ysfworks.babil

import org.junit.Assert.assertEquals
import org.junit.Test

class SkorKaydiTest {

    @Test
    fun `ses seviyesi sifir ile bir arasina kirpilir`() {
        assertEquals(1f, SkorKaydi.seviyeKirp(2.5f), 0.001f)
        assertEquals(0f, SkorKaydi.seviyeKirp(-0.4f), 0.001f)
        assertEquals(0.5f, SkorKaydi.seviyeKirp(0.5f), 0.001f)
    }

    @Test
    fun `toplam kat birikimi dogru`() {
        assertEquals(30, SkorKaydi.katEkle(20, 10))
        assertEquals(0, SkorKaydi.katEkle(0, 0))
    }

    @Test
    fun `en iyi kombo sadece artar`() {
        assertEquals(12, SkorKaydi.komboGuncelle(10, 12))
        assertEquals(10, SkorKaydi.komboGuncelle(10, 5))
    }
}
