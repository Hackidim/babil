# Babil "Yükseliş Taşları" — Uygulama Planı

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Babil kule oyununu tek bir görsel dünyada yeniden inşa etmek — yükseklikle değişen palet bantları, piksel doku dili, ve adil bir lanet sistemiyle.

**Architecture:** Saf Kotlin oyun motoru (test edilebilir) + Compose Canvas çizim katmanı + token tabanlı tasarım sistemi. Ekran geçişi `sealed class Ekran` ile elle yönetilir, navigation kütüphanesi yok. Bloklar sprite değil, sanal piksel ızgarasına oturtulmuş Canvas çizimi.

**Tech Stack:** Kotlin 2.1.20, Jetpack Compose (BOM 2024.09.03), Material 3, JUnit 4, Pillow/numpy (varlık üretimi)

**Spec:** `docs/superpowers/specs/2026-12-11-babil-konsept-design.md`

---

## Global Constraints

- Kotlin 2.1.20, Compose BOM **2024.09.03**, AGP 8.6.1, Gradle 8.11.1
- compileSdk/targetSdk **34**, minSdk **24**, buildToolsVersion **34.0.4**
- Sadece `google()` + `mavenCentral()` bağımlılıkları — yeni kütüphane eklenmez
- `gradle.properties` içinde `android.aapt2FromMavenOverride` **korunur** (cihaz aarch64)
- Varlıklar prosedürel üretilir: Pillow (görsel), numpy/scipy (ses) — harici sanatçı yok
- APK **15 MB altında** kalır
- Tüm kullanıcıya görünen metin **Türkçe**; Türkçe karakterler doğru (`ç ğ ı İ ö ş ü`)
- Piksel dil **varlıklarda** (blok, arka plan, parçacık, çerçeve); tipografide **değil**
- Renk, boşluk, tipografi **tek kaynaktan** (`ui/theme/`) — başka dosyada ham hex yok
- Dokunma hedefi en az **48dp**
- Metin kontrastı en az **4.5:1**

## Review Focus

Bu sınıflar hiçbir görev testinde doğrudan görünmez ama kullanıcıyı ilk onlar ısırır. Her biri sahibi olan görevde teste bağlanmıştır.

1. **Blok pikselden dar kalırsa** — genişlik `PIKSEL` biriminden küçük olduğunda çizim negatif/sıfır boyut üretmemeli, blok görünmez olmamalı (oyun zaten `KUCUK` ile bitmeli).
2. **Kat 50 ve üstü** — palet bant sayısı 5; `kat=137` gibi değerlerde taşma/crash olmamalı, son bant clamp'lenmeli.
3. **Duraklatma sırasında ekrana dokunma** — oyun donmuşken blok bırakılmamalı; duraklat menüsü yalnızca kendi butonlarını dinlemeli.
4. **Çöküş sahnelemesi sırasında dokunma** — `BITTI` fazında sahneleme oynarken tekrar dokunma yeni oyun başlatmamalı, kart açıldıktan sonra çalışmalı.
5. **Açılış → menü geçişinde motor durumu** — menüye dönüldüğünde önceki oyunun blokları ekranda kalmamalı (`hazirla()` çağrılmış olmalı).

---

## Dosya Yapısı

| Dosya | Sorumluluk |
|---|---|
| `app/src/test/java/com/ysfworks/babil/BantPaletiTest.kt` | Palet bant sınırları |
| `app/src/test/java/com/ysfworks/babil/IzgaraTest.kt` | Piksel ızgara matematiği |
| `app/src/test/java/com/ysfworks/babil/ParcacikTest.kt` | Parçacık ömrü/yerçekimi |
| `app/src/test/java/com/ysfworks/babil/OyunMotoruDuraklatmaTest.kt` | Duraklatma + çöküş zamanı |
| `app/src/main/java/com/ysfworks/babil/ui/cizim/BantPaleti.kt` | 5 bant + geçiş interpolasyonu |
| `app/src/main/java/com/ysfworks/babil/ui/cizim/Izgara.kt` | Sanal piksel ızgarası (saf) |
| `app/src/main/java/com/ysfworks/babil/ui/cizim/BlokCizimi.kt` | Blok dokusu (Canvas) |
| `app/src/main/java/com/ysfworks/babil/ui/cizim/Parcacik.kt` | Parçacık sistemi |
| `app/src/main/java/com/ysfworks/babil/ui/cizim/SahneCizimi.kt` | Kule + gezinen blok + efekt |
| `app/src/main/java/com/ysfworks/babil/ui/Ekran.kt` | `sealed class Ekran` |
| `app/src/main/java/com/ysfworks/babil/ui/Bilesenler.kt` | Piksel panel/buton/rozet (mevcut dosya güncellenir) |
| `app/src/main/java/com/ysfworks/babil/ui/ekran/AcilisEkrani.kt` | Açılış |
| `app/src/main/java/com/ysfworks/babil/ui/ekran/MenuEkrani.kt` | Ana menü |
| `app/src/main/java/com/ysfworks/babil/ui/ekran/OyunEkrani.kt` | Oyun HUD |
| `app/src/main/java/com/ysfworks/babil/ui/ekran/DuraklatmaEkrani.kt` | Duraklatma |
| `app/src/main/java/com/ysfworks/babil/ui/ekran/BitisEkrani.kt` | Oyun sonu |
| `app/src/main/java/com/ysfworks/babil/ui/ekran/AyarlarEkrani.kt` | Ayarlar |
| `app/src/main/java/com/ysfworks/babil/ui/ekran/IstatistikEkrani.kt` | İstatistik |
| `app/src/main/java/com/ysfworks/babil/MainActivity.kt` | Ekran yönlendirme |
| `app/src/main/java/com/ysfworks/babil/OyunMotoru.kt` | + duraklat/devamEt/çöküş zamanı |
| `app/src/main/java/com/ysfworks/babil/SkorKaydi.kt` | + ayarlar/istatistik |
| `araclar/varlik-uret.py` | Arka plan bantları, piksel çerçeve, ikon |

**Silinecek:** `ui/theme/Color.kt` (Tasarim.kt'ye taşındı), `ui/theme/Theme.kt` (MainActivity'deki `BabilTema` kullanılıyor), `ui/theme/Type.kt` (Fontlar.kt var).

---

### Task 1: BantPaleti — yükseklik evrimi

**Files:**
- Create: `app/src/main/java/com/ysfworks/babil/ui/cizim/BantPaleti.kt`
- Test: `app/src/test/java/com/ysfworks/babil/BantPaletiTest.kt`

**Interfaces:**
- Consumes: `androidx.compose.ui.graphics.Color` (sadece veri taşır, Canvas gerekmez)
- Produces:
  - `data class Bant(val zemin: Color, val ufuk: Color, val gokyuzu: Color, val blokTonlari: List<Color>)`
  - `object BantPaleti { const val KAT_SAYISI = 10; val bantlar: List<Bant>; fun index(kat: Int): Int; fun bant(kat: Int): Bant; fun gecisli(kat: Int): Bant }`

- [ ] **Step 1: Test altyapısını kur ve başarısız testi yaz**

`app/src/test/java/com/ysfworks/babil/BantPaletiTest.kt`:

```kotlin
package com.ysfworks.babil

import com.ysfworks.babil.ui.cizim.BantPaleti
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BantPaletiTest {

    @Test
    fun `kat 0 ile 9 arasi birinci bantta`() {
        assertEquals(0, BantPaleti.index(0))
        assertEquals(0, BantPaleti.index(9))
    }

    @Test
    fun `her 10 katta bant degisir`() {
        assertEquals(1, BantPaleti.index(10))
        assertEquals(2, BantPaleti.index(20))
        assertEquals(3, BantPaleti.index(30))
        assertEquals(4, BantPaleti.index(40))
    }

    @Test
    fun `cok yuksek katlar son bantta kalir`() {
        assertEquals(4, BantPaleti.index(50))
        assertEquals(4, BantPaleti.index(137))
        assertEquals(4, BantPaleti.index(9999))
    }

    @Test
    fun `negatif kat cokmemeli`() {
        assertEquals(0, BantPaleti.index(-1))
        assertEquals(0, BantPaleti.index(-500))
    }

    @Test
    fun `bes bant var ve her birinde en az uc blok tonu`() {
        assertEquals(5, BantPaleti.bantlar.size)
        BantPaleti.bantlar.forEach { bant ->
            assertTrue("blok tonu yetersiz", bant.blokTonlari.size >= 3)
        }
    }

    @Test
    fun `blok tonu kat ile dongusel secilir ve tasmaz`() {
        val bant = BantPaleti.bant(0)
        assertTrue(BantPaleti.blokTonu(0, 0) in bant.blokTonlari)
        // Kat arttikca liste disina cikmamali
        assertTrue(BantPaleti.blokTonu(0, 999) in bant.blokTonlari)
    }
}
```

- [ ] **Step 2: Testin başarısız olduğunu doğrula**

Run: `cd projeler/Babil && ./gradlew :app:testDebugUnitTest --tests "*BantPaletiTest*"`
Expected: FAIL — `Unresolved reference: BantPaleti`

- [ ] **Step 3: `BantPaleti.kt` yaz**

`ui/cizim/BantPaleti.kt` — spec §7.1 ve §7.2'deki hex değerlerini **birebir** kullan:

```kotlin
package com.ysfworks.babil.ui.cizim

import androidx.compose.ui.graphics.Color

data class Bant(
    val zemin: Color,
    val ufuk: Color,
    val gokyuzu: Color,
    val blokTonlari: List<Color>,
)

object BantPaleti {
    /** Kac katta bir bant degisir. */
    const val KAT_SAYISI = 10

    /** Kac kat boyunca yumusak gecis yapilir. */
    const val GECIS_KAT = 3

    val bantlar: List<Bant> = listOf(...)

    fun index(kat: Int): Int = ...

    fun bant(kat: Int): Bant = bantlar[index(kat)]

    fun gecisli(kat: Int): Bant = ...

    fun blokTonu(bant: Int, kat: Int): Color = ...
}
```

Beş bant, spec §7.1 tablosundan:

| Bant | zemin | ufuk | gokyuzu |
|---|---|---|---|
| 0 | `#6B3410` | `#C2703A` | `#E8A857` |
| 1 | `#5A2A1E` | `#A34A34` | `#D97E4E` |
| 2 | `#3E1E2C` | `#7A3A45` | `#B85A66` |
| 3 | `#221338` | `#45225A` | `#6B3A72` |
| 4 | `#0B0616` | `#1B1033` | `#2A1137` |

Blok tonları (§7.2):

| Bant | tonlar |
|---|---|
| 0 | `#8B4513`, `#A0522D`, `#7A3B10` |
| 1 | `#B87333`, `#C98A45`, `#9E6028` |
| 2 | `#A87A8C`, `#B88A9C`, `#8E6478` |
| 3 | `#8FA0D0`, `#A8B8E0`, `#7888B8` |
| 4 | `#D8E0F0`, `#F0F4FF`, `#B8C4DC` |

- `index(kat)`: `(kat / KAT_SAYISI).coerceIn(0, bantlar.size - 1)`, negatif kat `coerceAtLeast(0)` önce.
- `gecisli(kat)`: bant içi son `GECIS_KAT` katta bir sonraki bantla `lerp`. Son bantta geçiş yok.
- `blokTonu(bantIndex, kat)`: `tonlar[kat % tonlar.size]` — negatif kat için `((kat % n) + n) % n`.

- [ ] **Step 4: Testlerin geçtiğini doğrula**

Run: `./gradlew :app:testDebugUnitTest --tests "*BantPaletiTest*"`
Expected: PASS (6 test)

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/ysfworks/babil/ui/cizim/BantPaleti.kt app/src/test/java/com/ysfworks/babil/BantPaletiTest.kt
git commit -m "feat: yükseklik evrimi palet bantları"
```

---

### Task 2: Izgara — sanal piksel ızgarası

**Files:**
- Create: `app/src/main/java/com/ysfworks/babil/ui/cizim/Izgara.kt`
- Test: `app/src/test/java/com/ysfworks/babil/IzgaraTest.kt`

**Interfaces:**
- Produces:
  - `object Izgara { fun otur(deger: Float, piksel: Float): Float; fun oturGenislik(genislik: Float, piksel: Float): Float; fun pikselSayisi(genislik: Float, piksel: Float): Int }`

**Neden:** spec §10.1 — blok genişliği float değişiyor; sabit sprite "dev piksel" üretir. Izgara oyun birimine sabitlenir.

- [ ] **Step 1: Başarısız testi yaz**

`app/src/test/java/com/ysfworks/babil/IzgaraTest.kt`:

```kotlin
package com.ysfworks.babil

import com.ysfworks.babil.ui.cizim.Izgara
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IzgaraTest {

    @Test
    fun `otur asagi yuvarlar`() {
        assertEquals(12f, Izgara.otur(15f, 4f), 0.001f)
        assertEquals(12f, Izgara.otur(12f, 4f), 0.001f)
        assertEquals(0f, Izgara.otur(3.9f, 4f), 0.001f)
    }

    @Test
    fun `otur negatif degeri de dogru yuvarlar`() {
        assertEquals(-4f, Izgara.otur(-2f, 4f), 0.001f)
        assertEquals(-8f, Izgara.otur(-5f, 4f), 0.001f)
    }

    @Test
    fun `genislik en yakin piksel katina oturur`() {
        assertEquals(16f, Izgara.oturGenislik(15f, 4f), 0.001f)
        assertEquals(16f, Izgara.oturGenislik(17f, 4f), 0.001f)
        assertEquals(152f, Izgara.oturGenislik(150f, 4f), 0.001f)
    }

    @Test
    fun `genislik en az bir piksel kalir`() {
        assertEquals(4f, Izgara.oturGenislik(0.5f, 4f), 0.001f)
        assertEquals(4f, Izgara.oturGenislik(0f, 4f), 0.001f)
        assertEquals(4f, Izgara.oturGenislik(-10f, 4f), 0.001f)
    }

    @Test
    fun `piksel sayisi sifirdan kucuk olmaz`() {
        assertTrue(Izgara.pikselSayisi(0f, 4f) >= 0)
        assertTrue(Izgara.pikselSayisi(-5f, 4f) >= 0)
        assertEquals(10, Izgara.pikselSayisi(40f, 4f))
    }

    @Test
    fun `piksel sifir veya negatifse cokme yok`() {
        // Savunmaci: yanlis parametre gelirse sonsuz dongu/crash olmamali
        assertEquals(15f, Izgara.otur(15f, 0f), 0.001f)
        assertEquals(4f, Izgara.oturGenislik(4f, -1f), 0.001f)
    }
}
```

- [ ] **Step 2: Başarısız olduğunu doğrula**

Run: `./gradlew :app:testDebugUnitTest --tests "*IzgaraTest*"`
Expected: FAIL — `Unresolved reference: Izgara`

- [ ] **Step 3: `Izgara.kt` yaz**

Kurallar:
- `otur`: `floor(deger / piksel) * piksel`; `piksel <= 0` ise `deger` döner (savunmacı)
- `oturGenislik`: `round(genislik / piksel)` ama en az 1 piksel; `piksel <= 0` ise `genislik.coerceAtLeast(1f)`
- `pikselSayisi`: `(genislik / piksel).toInt().coerceAtLeast(0)`; `piksel <= 0` ise 0

- [ ] **Step 4: Geçtiğini doğrula**

Run: `./gradlew :app:testDebugUnitTest --tests "*IzgaraTest*"`
Expected: PASS (6 test)

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/ysfworks/babil/ui/cizim/Izgara.kt app/src/test/java/com/ysfworks/babil/IzgaraTest.kt
git commit -m "feat: sanal piksel ızgarası"
```

---

### Task 3: ParcacikSistemi

**Files:**
- Create: `app/src/main/java/com/ysfworks/babil/ui/cizim/Parcacik.kt`
- Test: `app/src/test/java/com/ysfworks/babil/ParcacikTest.kt`

**Interfaces:**
- Produces:
  - `enum class ParcacikTuru { KIL, ALTIN, MOLOZ }`
  - `class Parcacik(var x: Float, var y: Float, var vx: Float, var vy: Float, val omur: Float, val boy: Float, val tur: ParcacikTuru) { var yas: Float }`
  - `class ParcacikSistemi { val parcalar: List<Parcacik>; fun kil(x: Float, y: Float, adet: Int); fun altin(x: Float, y: Float, adet: Int); fun moloz(x: Float, y: Float, adet: Int); fun guncelle(dt: Float); fun temizle(); fun sayi(): Int }`
  - Yerçekimi sabiti: `const val YERCEKIMI = 1400f` (birim/sn²)

- [ ] **Step 1: Başarısız testi yaz**

`app/src/test/java/com/ysfworks/babil/ParcacikTest.kt`:

```kotlin
package com.ysfworks.babil

import com.ysfworks.babil.ui.cizim.ParcacikSistemi
import com.ysfworks.babil.ui.cizim.ParcacikTuru
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ParcacikTest {

    @Test
    fun `kil efekti istenen sayida parca uretir`() {
        val s = ParcacikSistemi()
        s.kil(100f, 200f, 5)
        assertEquals(5, s.sayi())
    }

    @Test
    fun `parcaciklar omru dolunca silinir`() {
        val s = ParcacikSistemi()
        s.kil(100f, 200f, 5)
        // Kil omru 0.6 sn; 1 sn gecince hepsi olmeli
        s.guncelle(1.0f)
        assertEquals(0, s.sayi())
    }

    @Test
    fun `parcaciklar asagi duser`() {
        val s = ParcacikSistemi()
        s.kil(100f, 0f, 1)
        val ilkY = s.parcalar[0].y
        s.guncelle(0.1f)
        assertTrue("parcacik asagi dusmeli", s.parcalar[0].y > ilkY)
    }

    @Test
    fun `altin parcacik turu ALTIN olur`() {
        val s = ParcacikSistemi()
        s.altin(0f, 0f, 3)
        assertTrue(s.parcalar.all { it.tur == ParcacikTuru.ALTIN })
    }

    @Test
    fun `temizle hepsini siler`() {
        val s = ParcacikSistemi()
        s.moloz(0f, 0f, 10)
        s.temizle()
        assertEquals(0, s.sayi())
    }

    @Test
    fun `buyuk dt parcacik firlatmasina yol acmaz`() {
        val s = ParcacikSistemi()
        s.kil(100f, 100f, 1)
        s.guncelle(10f)   // 10 saniyelik tek kare
        assertTrue(s.sayi() <= 1)
        assertTrue(s.parcalar.all { it.y.isFinite() })
    }

    @Test
    fun `adet ust siniri asmaz`() {
        val s = ParcacikSistemi()
        repeat(50) { s.kil(0f, 0f, 20) }
        assertTrue("parcacik sayisi sinirsiz buyumemeli", s.sayi() <= ParcacikSistemi.UST_SINIR)
    }
}
```

- [ ] **Step 2: Başarısız olduğunu doğrula**

Run: `./gradlew :app:testDebugUnitTest --tests "*ParcacikTest*"`
Expected: FAIL — `Unresolved reference: ParcacikSistemi`

- [ ] **Step 3: `Parcacik.kt` yaz**

Kurallar:
- `UST_SINIR = 120` — liste bu sayıyı geçmez, yeni ekleme yapılmaz
- Ömürler: KIL `0.6f`, ALTIN `0.75f`, MOLOZ `0.9f`
- Boylar: KIL `2f..3f`, ALTIN `2f..4f`, MOLOZ `3f..5f` (rastgele)
- Başlangıç hızları: KIL `x ±120`, `y -80..-20` (hafif yukarı sıçrar); ALTIN her yöne `±220`; MOLOZ `x ±60`, `y -40..0`
- `guncelle(dt)`: `dt` `0.05f` ile sınırlanır; `vy += YERCEKIMI * dt`; `x += vx*dt`; `y += vy*dt`; `yas += dt`; `yas >= omur` olanları sil
- `Random` tohumu yapıcıdan alınamaz — sınıf içinde `Random.Default` kullanılır (test deterministik değil, bu yüzden testler sayı/ömür üzerinden değil davranış üzerinden yazıldı)

- [ ] **Step 4: Geçtiğini doğrula**

Run: `./gradlew :app:testDebugUnitTest --tests "*ParcacikTest*"`
Expected: PASS (7 test)

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/ysfworks/babil/ui/cizim/Parcacik.kt app/src/test/java/com/ysfworks/babil/ParcacikTest.kt
git commit -m "feat: parçacık sistemi"
```

---

### Task 4: OyunMotoru — duraklatma ve çöküş zamanı

**Files:**
- Modify: `app/src/main/java/com/ysfworks/babil/OyunMotoru.kt`
- Test: `app/src/test/java/com/ysfworks/babil/OyunMotoruDuraklatmaTest.kt`

**Interfaces:**
- Consumes: mevcut `OyunMotoru` API (`faz`, `guncelle`, `basla`, `dokun`, `bloklar`, `lanet`, `bitisSebebi`)
- Produces:
  - `var duraklatildi: Boolean` (private set)
  - `fun duraklat()`
  - `fun devamEt()`
  - `var cokusBaslangicZamani: Long` (0 = çöküş yok)

**Sözleşme:** `Faz` enum'u **değişmez**. Duraklatma `Faz`'ı etkilemez.

- [ ] **Step 1: Başarısız testi yaz**

`app/src/test/java/com/ysfworks/babil/OyunMotoruDuraklatmaTest.kt`:

```kotlin
package com.ysfworks.babil

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OyunMotoruDuraklatmaTest {

    @Test
    fun `duraklatinca zaman ilerlemez`() {
        val m = OyunMotoru()
        m.basla()
        m.duraklat()
        val oncekiSure = m.gecenSure
        val oncekiX = m.aktifX
        repeat(10) { m.guncelle(0.016f) }
        assertEquals(oncekiSure, m.gecenSure, 0.0001f)
        assertEquals(oncekiX, m.aktifX, 0.0001f)
    }

    @Test
    fun `duraklatma fazi degistirmez`() {
        val m = OyunMotoru()
        m.basla()
        val oncekiFaz = m.faz
        m.duraklat()
        assertEquals(oncekiFaz, m.faz)
        assertTrue(m.duraklatildi)
    }

    @Test
    fun `devam edince zaman yeniden akar`() {
        val m = OyunMotoru()
        m.basla()
        m.duraklat()
        repeat(5) { m.guncelle(0.016f) }
        m.devamEt()
        assertFalse(m.duraklatildi)
        repeat(5) { m.guncelle(0.016f) }
        assertTrue("zaman akmali", m.gecenSure > 0f)
    }

    @Test
    fun `duraklatmada dokunma blok birakmaz`() {
        val m = OyunMotoru()
        m.basla()
        repeat(6) { m.guncelle(0.016f) }
        m.duraklat()
        val blokSayisi = m.bloklar.size
        m.dokun()
        m.dokun()
        assertEquals("duraklatmada blok eklenmemeli", blokSayisi, m.bloklar.size)
    }

    @Test
    fun `hazir fazinda duraklatma etkisiz`() {
        val m = OyunMotoru()
        // HAZIR durumda
        m.duraklat()
        assertFalse("menude duraklatma anlamsiz", m.duraklatildi)
    }

    @Test
    fun `cokus zaman damgasi baslangicta sifir`() {
        val m = OyunMotoru()
        m.basla()
        assertEquals(0L, m.cokusBaslangicZamani)
    }

    @Test
    fun `cokus ile bitince zaman damgasi yazilir`() {
        val m = OyunMotoru()
        m.basla()
        // Laneti doldur: her karede ilerlet, blok birakmadan
        var adim = 0
        while (m.faz == Faz.OYNANIYOR && adim < 20_000) {
            m.guncelle(0.016f)
            adim++
        }
        if (m.bitisSebebi == BitisSebebi.COKUS) {
            assertTrue("cokus zamani yazilmali", m.cokusBaslangicZamani > 0L)
        }
    }
}
```

- [ ] **Step 2: Başarısız olduğunu doğrula**

Run: `./gradlew :app:testDebugUnitTest --tests "*OyunMotoruDuraklatmaTest*"`
Expected: FAIL — `Unresolved reference: duraklatildi` / `duraklat` / `cokusBaslangicZamani`

- [ ] **Step 3: `OyunMotoru.kt` düzenle**

Eklemeler:
1. Alanlar: `var duraklatildi: Boolean = false; private set` ve `var cokusBaslangicZamani: Long = 0L; private set`
2. `hazirla()` içinde ikisini de sıfırla
3. `fun duraklat()` — sadece `faz == Faz.OYNANIYOR` ise `duraklatildi = true`
4. `fun devamEt()` — `duraklatildi = false`
5. `fun guncelle(dt)` — durum kontrolünden **sonra**, zaman ilerletmeden önce `if (duraklatildi) return`
6. `fun dokun()` — `if (duraklatildi) return` (en başta)
7. `BitisSebebi.COKUS` atanan yerde `cokusBaslangicZamani = System.currentTimeMillis()` da yaz

**Dikkat:** `guncelle` içinde efekt yaşlarının ilerlemesi de durmalı — `duraklatildi` kontrolü fonksiyonun **en başında** olmalı (efekt döngüsünden önce).

- [ ] **Step 4: Geçtiğini doğrula**

Run: `./gradlew :app:testDebugUnitTest --tests "*OyunMotoruDuraklatmaTest*"`
Expected: PASS (7 test)

- [ ] **Step 5: Mevcut testlerin bozulmadığını doğrula**

Run: `./gradlew :app:testDebugUnitTest`
Expected: PASS (tüm testler)

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/ysfworks/babil/OyunMotoru.kt app/src/test/java/com/ysfworks/babil/OyunMotoruDuraklatmaTest.kt
git commit -m "feat: motor duraklatma ve çöküş zamanı"
```

---

### Task 5: SkorKaydi — ayarlar ve istatistik

**Files:**
- Modify: `app/src/main/java/com/ysfworks/babil/SkorKaydi.kt`
- Test: `app/src/test/java/com/ysfworks/babil/SkorKaydiTest.kt`

**Interfaces:**
- Produces (mevcut `rekor`, `enIyiKat`, `oynananOyun`, `kaydet` üstüne):
  - `var sesAcik: Boolean` (varsayılan `true`)
  - `var titresimAcik: Boolean` (varsayılan `true`)
  - `var sesSeviyesi: Float` (varsayılan `0.85f`, 0..1 clamp)
  - `var toplamKat: Int`
  - `var enIyiKombo: Int`
  - `fun sifirla()`

**Not:** `SkorKaydi` Android `Context` istiyor; birim testi için `Context` soyutlaması gerekir. Bu yüzden test **davranışı** değil **kuralı** test eder: saf yardımcı fonksiyonları ayır.

- [ ] **Step 1: Başarısız testi yaz**

`SkorKaydi`'ye saf yardımcılar ekleyip onları test et:

`app/src/test/java/com/ysfworks/babil/SkorKaydiTest.kt`:

```kotlin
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
```

- [ ] **Step 2: Başarısız olduğunu doğrula**

Run: `./gradlew :app:testDebugUnitTest --tests "*SkorKaydiTest*"`
Expected: FAIL — `Unresolved reference: seviyeKirp`

- [ ] **Step 3: `SkorKaydi.kt` düzenle**

1. `companion object` ekle, saf yardımcılar:
   - `fun seviyeKirp(v: Float): Float = v.coerceIn(0f, 1f)`
   - `fun katEkle(mevcut: Int, yeni: Int): Int = mevcut + yeni`
   - `fun komboGuncelle(mevcut: Int, yeni: Int): Int = maxOf(mevcut, yeni)`
2. Yeni özellikler (`sesAcik`, `titresimAcik`, `sesSeviyesi`, `toplamKat`, `enIyiKombo`) — anahtarlar `ses_acik`, `titresim_acik`, `ses_seviyesi`, `toplam_kat`, `en_iyi_kombo`
3. `sesSeviyesi` setter'ı `seviyeKirp` kullanır
4. `kaydet(skor, kat)` mevcut imzayı korur; ayrıca `toplamKat = katEkle(toplamKat, kat)`
5. `fun sifirla()` — `rekor`, `enIyiKat`, `oynananOyun`, `toplamKat`, `enIyiKombo` sıfırlanır; **ayarlar korunur**

- [ ] **Step 4: Geçtiğini doğrula**

Run: `./gradlew :app:testDebugUnitTest --tests "*SkorKaydiTest*"`
Expected: PASS (3 test)

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/ysfworks/babil/SkorKaydi.kt app/src/test/java/com/ysfworks/babil/SkorKaydiTest.kt
git commit -m "feat: ayarlar ve istatistik kaydı"
```

---

### Task 6: Varlık üretimi — arka plan, çerçeve, ikon

**Files:**
- Create: `araclar/varlik-uret.py`
- Create (üretilen): `app/src/main/res/drawable-nodpi/doku_bant0.png` … `doku_bant4.png`
- Create (üretilen): `app/src/main/res/drawable-nodpi/piksel_cerceve.png`
- Modify (üretilen): `app/src/main/res/mipmap-*/ic_launcher.png`, `magaza/ikon-512.png`, `magaza/feature-1024x500.png`

**Interfaces:**
- Consumes: spec §7.1 paleti, mevcut `araclar/ikon-uygula.sh`
- Produces: PNG dosyaları — kod tarafı bunları `R.drawable.doku_bant0` … olarak okur

- [ ] **Step 1: `varlik-uret.py` yaz**

Bölümler:
1. `doku_bant(n)` — 128×128, bant renginde dikey gradyan + %4 opaklıkta piksel gürültü (tohumlu). 5 dosya.
2. `piksel_cerceve()` — 24×24, 9-slice kaynak: 8px kenar, 3px kalınlık, koyu dış çizgi + açık iç çizgi + dolgu.
3. `ziggurat(n)` — 5 kademeli, Bant 0 paletiyle (`#C2703A` gövde, `#E8A857` ışık).
4. `ikon_bant0()` — ziggurat + sıcak gökyüzü gradyanı (`#E8A857` → `#C2703A` → `#6B3410`).

Yeniden kullan: mevcut `araclar/ikon-uret.py`'deki `png_yaz` ve `sdf_rrect` yardımcıları kopyalanır (varlık üretimi tek dosyada toplanır).

- [ ] **Step 2: Çalıştır**

Run: `python3 araclar/varlik-uret.py`
Expected: `doku_bant0..4.png`, `piksel_cerceve.png` üretilir; ikonlar `mipmap-*` altına yazılır

- [ ] **Step 3: İkonu tüm boyutlara uygula**

Run: `bash araclar/ikon-uygula.sh <üretilen-ikon> magaza/gelen/feature.png`
Expected: 5 mipmap + adaptive + `magaza/ikon-512.png` güncellenir

- [ ] **Step 4: Görsel doğrulama**

Run: `magick magaza/ikon-512.png -resize 400x /tmp/ikon-kontrol.png`
Aç ve bak: ziggurat tanınır, sıcak tonlu, 48px'te okunur.

- [ ] **Step 5: Derleme doğrula**

Run: `ms-derle projeler/Babil`
Expected: BUILD SUCCESSFUL

- [ ] **Step 6: Commit**

```bash
git add araclar/varlik-uret.py app/src/main/res/ mipmap-*/ magaza/
git commit -m "feat: bant dokuları, piksel çerçeve, sıcak paletli ikon"
```

---

### Task 7: BlokCizimi — doku katmanları

**Files:**
- Create: `app/src/main/java/com/ysfworks/babil/ui/cizim/BlokCizimi.kt`
- Modify: `app/src/main/java/com/ysfworks/babil/OyunEkrani.kt` (`blok()` fonksiyonunu buraya taşı)

**Interfaces:**
- Consumes: `Izgara`, `BantPaleti.blokTonu`
- Produces:
  - `fun DrawScope.blokCiz(sol: Float, ust: Float, gen: Float, yuk: Float, renk: Color, piksel: Float, tohum: Int, catlak: Float, altin: Boolean)`

- [ ] **Step 1: Dokuyu yaz**

Katmanlar (spec §10.1), hepsi ızgaraya oturtulmuş:
1. Gövde: `drawRect(renk)`
2. Alt şerit: `yuk` alt %25'inde koyulaştırılmış renk
3. Üst şerit: üst `piksel` yüksekliğinde açıklaştırılmış renk
4. Yatay derz: `yuk / piksel` sayısına göre 1–3 çizgi, `piksel` kalınlığında, %18 koyu
5. Köşe aşınması: `tohum` ile deterministik 1–2 piksel koyu nokta
6. Altın varyantı: %20 parlaklık artışı + %30 opaklıkta dış parıltı
7. Çatlak `> 0.02f` ise mevcut `Path` deseni korunur

**Review Focus #1:** `gen < piksel` ise gövde çizimi atlanmaz — `oturGenislik` zaten en az 1 piksel döndürür, ama yine de `if (gen <= 0f) return` savunması konur.

- [ ] **Step 2: Derle ve görsel doğrula**

Run: `ms-derle projeler/Babil && bash araclar/cihaz.sh kur && bash araclar/cihaz.sh ekran`
Expected: BUILD SUCCESSFUL, oyun açılır, bloklar keskin piksel kenarlı

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/ysfworks/babil/ui/cizim/BlokCizimi.kt app/src/main/java/com/ysfworks/babil/OyunEkrani.kt
git commit -m "feat: piksel ızgaralı blok dokusu"
```

---

### Task 8: Piksel bileşenler

**Files:**
- Modify: `app/src/main/java/com/ysfworks/babil/ui/Bilesenler.kt`

**Interfaces:**
- Produces:
  - `@Composable fun PikselPanel(modifier, dolgu, icerik)`
  - `@Composable fun PikselButon(metin, onClick, modifier, birincil: Boolean = true)`
  - `@Composable fun PikselRozet(metin, modifier)`
  - Mevcut `AltinButon`, `CizgiliButon`, `CamYuzey`, `AltinRozet` **korunur** (geçiş dönemi)

- [ ] **Step 1: `PikselPanel` yaz**

`piksel_cerceve.png` 9-slice yerine — daha basit ve keskin: `drawBehind` ile 3 katman çizgi (dış koyu 2dp, iç açık 1dp, dolgu). Köşeler 4dp dikdörtgen kesim (`CutCornerShape(4.dp)`), yuvarlatma yok.

- [ ] **Step 2: `PikselButon` yaz**

Birincil: altın gradyan + `CutCornerShape(6.dp)` + üst açık şerit + basılınca 2dp aşağı kayma. İkincil: şeffaf + 2dp çerçeve.

- [ ] **Step 3: Derle**

Run: `ms-derle projeler/Babil`
Expected: BUILD SUCCESSFUL

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/ysfworks/babil/ui/Bilesenler.kt
git commit -m "feat: piksel panel, buton, rozet"
```

---

### Task 9: OyunEkrani — HUD

**Files:**
- Create: `app/src/main/java/com/ysfworks/babil/ui/ekran/OyunEkrani.kt`
- Modify: `app/src/main/java/com/ysfworks/babil/OyunEkrani.kt` (eski dosya silinir)

**Interfaces:**
- Consumes: `OyunMotoru`, `Ses`, `SkorKaydi`, `SahneCizimi`, `ParcacikSistemi`, `BantPaleti`
- Produces: `@Composable fun OyunEkrani(motor: OyunMotoru, ses: Ses, kayit: SkorKaydi, onDuraklat: () -> Unit, onBitis: (skor: Int, kat: Int, sebep: BitisSebebi) -> Unit)`

- [ ] **Step 1: HUD katmanını yaz**

Spec §9.3:
- Üst orta: skor (Cinzel 54sp, tabular `FontFeatureSettings("tnum")`) + `${kat+1}. KAT`
- Sol üst: `REKOR 340` küçük, `%42` beyaz
- Sağ üst: duraklat butonu 48dp (`PikselPanel` + iki dikey çubuk ikonu)
- Orta: kombo rozeti (yalnızca `kombo >= 2`)
- Alt: lanet çubuğu (yalnızca `lanetAktif`)
- Kenar vinyeti: `lanet` arttıkça kırmızı

- [ ] **Step 2: Oyun döngüsünü taşı**

Mevcut `LaunchedEffect` + `withFrameNanos` döngüsü buraya taşınır. Bitiş tespiti `onBitis` çağırır.

**Review Focus #4:** `Faz.BITTI` olduğunda dokunma yutulur; `onBitis` yalnızca bir kez çağrılır (`var bildirildi` bayrağı).

- [ ] **Step 3: Derle ve oyna**

Run: `ms-derle projeler/Babil && bash araclar/cihaz.sh kur`
Expected: Oyun açılır, HUD görünür, blok bırakılabilir, 3. katta bitiş `onBitis` tetikler

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/ysfworks/babil/ui/ekran/OyunEkrani.kt
git rm app/src/main/java/com/ysfworks/babil/OyunEkrani.kt
git commit -m "feat: oyun HUD ekranı"
```

---

### Task 10: Ana menü

**Files:**
- Create: `app/src/main/java/com/ysfworks/babil/ui/ekran/MenuEkrani.kt`

**Interfaces:**
- Produces: `@Composable fun MenuEkrani(kayit: SkorKaydi, onBasla: () -> Unit, onAyarlar: () -> Unit)`

- [ ] **Step 1: Ekranı yaz**

Spec §9.2. Ziggurat `Canvas` ile çizilir (mevcut `MenuIcerik`'ten taşınır), Bant 0 paleti kullanılır. Başlık Cinzel 900 + nabız animasyonu (`Anim.NABIZ_MS`).

**Review Focus #5:** `onBasla` çağrılmadan önce `motor.hazirla()` çağrılmalı — menüye dönüşte eski bloklar görünmemeli.

- [ ] **Step 2: Derle ve doğrula**

Run: `ms-derle projeler/Babil && bash araclar/cihaz.sh kur && bash araclar/cihaz.sh ekran`
Expected: Menü görünür, "0" skor görünmez, altın buton sıcak tonlu

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/ysfworks/babil/ui/ekran/MenuEkrani.kt
git commit -m "feat: ana menü ekranı"
```

---

### Task 11: Bitiş ekranı + çöküş sahnelemesi

**Files:**
- Create: `app/src/main/java/com/ysfworks/babil/ui/ekran/BitisEkrani.kt`
- Modify: `app/src/main/java/com/ysfworks/babil/ui/cizim/SahneCizimi.kt` (çöküş sahnelemesi)

**Interfaces:**
- Produces: `@Composable fun BitisEkrani(skor, kat, rekor, yeniRekor, sebep, onTekrar, onMenu)`
- `SahneCizimi` çöküş parametresi: `fun ciz(..., cokusIlerleme: Float)` (0..1)

- [ ] **Step 1: Çöküş sahnelemesini yaz**

Spec §8.1 + §9.5. `cokusBaslangicZamani`'ndan geçen süre 900ms'ye bölünür → `cokusIlerleme`. Bloklar alttan yukarı `i / toplam` sırasına göre kaybolur; her blok kaybolurken `ParcacikSistemi.moloz()` çağrılır.

- [ ] **Step 2: Bitiş kartını yaz**

Spec §9.5. Sebebe göre başlık: `Kule çöktü` / `Boşluğa düştü` / `Blok bitti`.

- [ ] **Step 3: Derle ve doğrula**

Run: `ms-derle projeler/Babil && bash araclar/cihaz.sh kur`
Expected: Kule çöktüğünde 900ms sahneleme, sonra kart

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/ysfworks/babil/ui/ekran/BitisEkrani.kt app/src/main/java/com/ysfworks/babil/ui/cizim/SahneCizimi.kt
git commit -m "feat: bitiş ekranı ve çöküş sahnelemesi"
```

---

### Task 12: Ekran yönlendirme

**Files:**
- Create: `app/src/main/java/com/ysfworks/babil/ui/Ekran.kt`
- Create: `app/src/main/java/com/ysfworks/babil/ui/ekran/AcilisEkrani.kt`
- Create: `app/src/main/java/com/ysfworks/babil/ui/ekran/DuraklatmaEkrani.kt`
- Modify: `app/src/main/java/com/ysfworks/babil/MainActivity.kt`

**Interfaces:**
- Produces: `sealed interface Ekran { data object Acilis; data object Menu; data object Oyun; data object Duraklatma; data class Bitis(...); data object Ayarlar; data class Istatistik }`
- `@Composable fun BabilUygulama(kayit: SkorKaydi)`

- [ ] **Step 1: `Ekran.kt` yaz**

Spec §10.2. `Ayarlar` ve `Istatistik` için geri dönüş hedefi taşınır.

- [ ] **Step 2: Açılış ekranını yaz**

Spec §9.1. 900ms, dokunma ile atlanır.

- [ ] **Step 3: Duraklatma ekranını yaz**

Spec §9.4. `motor.duraklat()` / `motor.devamEt()` bağlanır.

**Review Focus #3:** Duraklatma ekranı açıkken altındaki oyun dokunma almamalı — `Box` üstünde tam kaplayan `clickable(indication=null){}` tüketici.

- [ ] **Step 4: `MainActivity`'i yeniden yaz**

`when (ekran)` ile 7 ekran. Motor `remember { OyunMotoru() }` olarak tek örnek.

- [ ] **Step 5: Derle ve tam akışı test et**

Run: `ms-derle projeler/Babil && bash araclar/cihaz.sh kur`
Akış: açılış → menü → başla → oyna → duraklat → devam → bitiş → tekrar → menü

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/ysfworks/babil/ui/Ekran.kt app/src/main/java/com/ysfworks/babil/ui/ekran/ app/src/main/java/com/ysfworks/babil/MainActivity.kt
git commit -m "feat: ekran yönlendirme ve duraklatma"
```

---

### Task 13: Ayarlar ve istatistik ekranları

**Files:**
- Create: `app/src/main/java/com/ysfworks/babil/ui/ekran/AyarlarEkrani.kt`
- Create: `app/src/main/java/com/ysfworks/babil/ui/ekran/IstatistikEkrani.kt`

**Interfaces:**
- Consumes: `SkorKaydi` yeni alanları (Task 5), `Ses.sessizeAl`
- Produces: `@Composable fun AyarlarEkrani(kayit, onGeri)` / `@Composable fun IstatistikEkrani(kayit, onGeri)`

- [ ] **Step 1: Ayarlar ekranını yaz**

Spec §9.6. Ses anahtarı + kaydırıcı, titreşim anahtarı, sıfırlama (onay diyaloğu), sürüm.

- [ ] **Step 2: İstatistik ekranını yaz**

Spec §9.7. Toplam oyun, toplam kat, en iyi skor, en iyi kombo, ortalama kat + son 10 oyun çubuk grafiği (piksel `drawRect`).

- [ ] **Step 3: Derle ve doğrula**

Run: `ms-derle projeler/Babil && bash araclar/cihaz.sh kur`
Expected: Ayarlar açılır, anahtar değişir, geri döner

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/ysfworks/babil/ui/ekran/AyarlarEkrani.kt app/src/main/java/com/ysfworks/babil/ui/ekran/IstatistikEkrani.kt
git commit -m "feat: ayarlar ve istatistik ekranları"
```

---

### Task 14: Müzik ve ses miksajı

**Files:**
- Modify: `araclar/ses-motoru.py` (müzik üretimi)
- Modify: `app/src/main/java/com/ysfworks/babil/Ses.kt` (müzik çalma)

**Interfaces:**
- Produces: `Ses.muzikBaslat()`, `Ses.muzikDurdur()`

- [ ] **Step 1: Döngü müziğini üret**

30 sn, mono, 22050 Hz. Düşük drone (55 Hz + 82.5 Hz), her 8 saniyede bir yumuşak arpej (A minor pentatonik), döngü başı/sonu eşleşmeli (ilk ve son 0.5 sn fade).

- [ ] **Step 2: `Ses.kt`'ye müzik ekle**

`MediaPlayer` ile `R.raw.muzik_dongu`, `isLooping = true`, ses seviyesi `sesSeviyesi * 0.35f`. Duraklatmada `pause()`, devamda `start()`.

- [ ] **Step 3: APK boyutunu kontrol et**

Run: `ls -lh apk/Babil-debug-*.apk | tail -1`
Expected: **15 MB altında**

- [ ] **Step 4: Commit**

```bash
git add araclar/ses-motoru.py app/src/main/java/com/ysfworks/babil/Ses.kt app/src/main/res/raw/
git commit -m "feat: döngü müziği ve ses miksajı"
```

---

### Task 15: Mağaza görselleri

**Files:**
- Modify: `araclar/ekran-goruntuleri.py`
- Create (üretilen): `magaza/ekranlar/01..05.png`

- [ ] **Step 1: Betiği Bant 0 paletine güncelle**

Mevcut `ekran-goruntuleri.py` mor-gece paletinde. Bant 0 (`#6B3410` / `#C2703A` / `#E8A857`) + yeni blok tonlarıyla yeniden üret. 5 ekran: menü, oyun, kombo, altın blok, rekor.

- [ ] **Step 2: Üret ve incele**

Run: `python3 araclar/ekran-goruntuleri.py`
Aç ve bak: sıcak, parlak, okunur mu?

- [ ] **Step 3: Commit**

```bash
git add araclar/ekran-goruntuleri.py magaza/ekranlar/
git commit -m "feat: sıcak paletli mağaza görselleri"
```

---

## Self-Review Notları

**Spec kapsamı:** §7.1→T1, §7.2→T1+T7, §7.3→mevcut (Fontlar), §7.4→T3+T7, §8→T4 (motor) + T11 (sahneleme), §9.1→T12, §9.2→T10, §9.3→T9, §9.4→T12, §9.5→T11, §9.6→T13, §9.7→T13, §10.1→T2+T7, §10.2→T12, §11 adım 11 (ikon)→T6, mağaza görselleri→T15.

**Tip tutarlılığı:** `BantPaleti.index/bant/gecisli/blokTonu`, `Izgara.otur/oturGenislik/pikselSayisi`, `ParcacikSistemi.kil/altin/moloz/guncelle/temizle/sayi/UST_SINIR` — tüm görevlerde aynı adlar kullanıldı.

**Kapsam dışı bırakılanlar:** mod seçimi, bulmaca, liderlik tablosu, reklam, dil seçici (spec §3.1).
