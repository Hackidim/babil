# Babil — Animasyon Yetenek Raporu

**Tarih:** 2026-12-11
**Kapsam:** Mevcut motorun 8 animasyon özelliği açısından incelenmesi. Kod değiştirilmedi.

---

## Mevcut mimari (özet)

| Katman | Dosya | Sorumluluk |
|---|---|---|
| Oyun mantığı | `OyunMotoru.kt` (323 s.) | Saf Kotlin. Kule, lanet, skor. Android bağımlılığı yok. |
| Sahne çizimi | `ui/cizim/Sahne.kt` (470 s.) | 8 katmanlı çizim. Compose Canvas. |
| Koordinat | `ui/cizim/SahneGeometri.kt` | Tek kaynak: tüm dikey ölçüler `bh`'den. |
| Parçacık | `ui/cizim/Parcacik.kt` | 3 tür (kil/altın/moloz), 120 üst sınır. |
| Ortam | `ui/cizim/Ortam.kt` | Kıvılcım, ateş böceği, toz, ışık nefesi. |
| Gökyüzü | `ui/cizim/Gokyuzu.kt` | Yıldız titreşimi, kayan yıldız. |
| Çerçeve | `ui/Cerceveler.kt` + `DokuzBolme.kt` | 9-slice altın çerçeveler. |
| Ekran akışı | `MainActivity.kt` + `ui/Ekran.kt` | `sealed class` + `AnimatedContent`. |

**Toplam:** 34 Kotlin dosyası, ~4.300 satır, 80 birim testi.

---

## 8 özellik — durum tablosu

| # | Özellik | Durum | Kanıt |
|---|---|---|---|
| **1** | **PNG / şeffaf PNG desteği** | ✅ **VAR** | `Gorsel.kt:gorselYukle()` → `BitmapFactory.decodeResource` + `asImageBitmap()`. Alpha korunuyor. 7 şeffaf buton + 7 blok dokusu + 8 ikon bu yolla yükleniyor. |
| **2** | **Sprite Sheet animasyonu** | ❌ **YOK** | Kodda `sprite`, `spriteSheet`, `frame`, `kareDilimi` araması sonuç vermedi. `Izgara.kt`'de "sprite" kelimesi geçiyor ama **piksel ızgarası** anlamında, animasyonla ilgisi yok. |
| **3** | **FPS kontrollü animasyon** | ⚠️ **KISMİ** | `withFrameNanos` ekran yenileme hızına bağlı (60/90/120 Hz). Sabit FPS kilidi yok. `kare.intValue++` sayacı var ama FPS limitlemesi yapmıyor. |
| **4** | **Alpha blending / katmanlı çizim** | ✅ **VAR** | `Sahne.kt` 8 katman sırayla çiziyor (arka plan → ufuk → gökyüzü → ortam → kule → gezinen → efekt → lanet). Çizim kodunda 30+ `copy(alpha = …)` kullanımı. |
| **5** | **Parçacık sistemi** | ✅ **VAR** | `Parcacik.kt`: `kil()`, `altin()`, `moloz()`. Yer çekimi (`YERCEKIMI=1400`), ömür, üst sınır 120. `Ortam.kt`: kıvılcım, ateş böceği, toz. |
| **6** | **Su dalgalanması (shader/deformasyon)** | ⚠️ **SHADER YOK, ALTERNATİF VAR** | `RuntimeShader`/`AGSL` hiç kullanılmıyor. Ancak `Ortam.nefes()` sinüs tabanlı ışık animasyonu yapıyor; su dalgası için aynı yöntem (bölgesel `translationY` + sinüs) uygulanabilir. |
| **7** | **Delta time tabanlı animasyon** | ✅ **KISMİ VAR** | `OyunEkrani.kt:96` → `dt = (simdi - onceki) / 1e9`. `OyunMotoru.guncelle(dt)` ve `ParcacikSistemi.guncelle(dt)` dt alıyor. **Ama `Ortam`, `Gokyuzu` fonksiyonları mutlak zaman alıyor** — bu da doğru çalışıyor (sinüs tabanlı). |
| **8** | **Kesintisiz loop animasyonu** | ✅ **VAR** | `OyunEkrani.kt:94` → `while (true) { withFrameNanos { … } }`. Kesintisiz. `Ortam` ve `Gokyuzu` fonksiyonları `%` (mod) ile döngüsel. |

### Özet

| Durum | Sayı |
|---|---|
| ✅ Tam var | 4 (1, 4, 5, 8) |
| ✅ Kısmen var | 2 (3, 7) |
| ⚠️ Alternatif var, eksik | 1 (6) |
| ❌ Yok | 1 (2) |

---

## Kritik bulgu: menü tamamen statik

**Menüde hiçbir animasyon yok.** Tek `Image()` çağrısıyla arka plan gösteriliyor:

```kotlin
// MenuEkrani.kt — şu an
ArkaPlanGorsel(R.drawable.arkaplan_menu, karartma = 0f)
```

`withFrameNanos` döngüsü yok, `LaunchedEffect` yok, zaman değişkeni yok.

**Oysa oyun ekranında tam donanım hazır:** döngü, dt, parçacık sistemi, ortam efektleri. Menüye bağlanmamış.

---

## Hedef efektler için gereken

Senin istediğin 5 efekt:

| Efekt | Motor destekliyor mu | Ne gerekiyor |
|---|---|---|
| **Ateşlerin yanması** | ✅ Parçacık var | Arka plan görselinde alev bölgeleri tespit edildi (aşağıda). O bölgelere kıvılcım + alev parlaması. |
| **Kıvılcımların yükselmesi** | ✅ `Ortam.kivilcim()` hazır | Sadece menüde çağrılması + konumların görselden okunması. |
| **Nehrin dalgalanması** | ⚠️ Shader yok | Bölgesel aydınlatma animasyonu (sinüs) — shader gerekmez. |
| **Yıldızların parlaması** | ✅ `Gokyuzu.titresim()` hazır | Yıldız konumları görselden tespit edilmeli + menüde döngü. |
| **Şehir ışıklarının titreşimi** | ⚠️ Yeni | Arka plan görselinin ziggurat bölgesine rastgele parlaklık noktaları. |

---

## Görsel analizi: efekt konumları

`arkaplan_menu.webp` (1080×2400) üzerinde alev yoğunluğu ölçüldü:

```
Alev piksel oranı: %7.9 (204.703 piksel)

SOL mangal   : x=%14  y=%63
ORTA ateş    : x=%52  y=%67
SAĞ mangal   : x=%85  y=%65

Yoğunluk haritası (satır = ekranın 1/12'si):
  y0-2  : üst gökyüzü — ateş yok
  y3-5  : SURLAR — alev %33 (sol sütun), %21 (sağ)
  y6-9  : ORTA ŞEHİR — dağınık ışıklar
  y10-11: ALT MANGALLAR — %34 (orta), %25 (sağ)
```

**Yani 6 ateş bölgesi var:** 2 üst sütun (y4), 2 alt mangal (y10-11), 2 orta şehir ışığı.

---

## Entegrasyon planı (kod değişikliği yok, sadece plan)

### Adım 1 — Menü animasyon döngüsü
`MenuEkrani`'ye `OyunEkrani`'deki döngünün aynısını ekle:
```kotlin
LaunchedEffect(Unit) {
    var onceki = 0L
    while (true) {
        withFrameNanos { simdi ->
            val dt = if (onceki == 0L) 0f else (simdi - onceki) / 1e9f
            onceki = simdi
            zaman += dt
        }
    }
}
```
Zaman `mutableFloatStateOf` olarak tutulur, sadece `Canvas` draw lambda'sında okunur → recomposition değil, redraw.

### Adım 2 — Efekt katmanı (mevcut fonksiyonları kullan)
Menüye bir `Canvas` üst katmanı ekle; **hiç yeni sistem yazma**, mevcut `Ortam` ve `Gokyuzu` fonksiyonlarını çağır:

| Efekt | Çağrılacak mevcut fonksiyon |
|---|---|
| Kıvılcım | `Ortam.kivilcim(dogumY, yas, tohum)` + `Ortam.kivilcimAlfa()` |
| Ateş böceği | `Ortam.bocekParlaklik()`, `Ortam.bocekX()` |
| Toz | `Ortam.tozYogunlugu()` |
| Işık nefesi | `Ortam.nefes()` |
| Yıldız titreşimi | `Gokyuzu.titresim()` |
| Kayan yıldız | `Gokyuzu.kayanYildiz()` |

**Hiçbiri yeni kod gerektirmiyor.** Hepsi test edilmiş, hazır.

### Adım 3 — Görsele özel konumlar
Yeni bir sabit dosyası: `ui/cizim/MenuEfektleri.kt`
```kotlin
object MenuEfektleri {
    /** Alev bölgeleri (görselden ölçüldü, 0..1 normalize). */
    val ALEVLER = listOf(
        Alev(0.14f, 0.63f, 0.55f),   // sol mangal, güç
        Alev(0.52f, 0.67f, 1.00f),   // orta ateş
        Alev(0.85f, 0.65f, 0.55f),   // sağ mangal
    )
    val SEHIR_ISIKLARI = listOf(...)  // ziggurat bölgesi
    val SU_BOLGESI = Bolge(ust = 0.55f, alt = 0.72f, parlaklik = 0.6f)
}
```

### Adım 4 — Su dalgalanması (shader'sız)
Nehir bölgesi `y=%55..72` arası. Yöntem: aynı görselin **aynalanmış ve hafif kaydırılmış** bir kopyasını su bölgesine çiz + üstüne sinüs dalgasıyla değişen opaklık.

```kotlin
// Sözde kod
val suKesit = ... // görselin su bölgesi
drawImage(suKesit, translateY = sin(zaman*0.8f) * 3f, alpha = 0.25f)
```
Shader gerekmez. GPU maliyeti: 1 ek görsel çizimi (kabul edilebilir).

### Adım 5 — Performans koruması
- `ctor`: 60 FPS hedefi. Menüde ağır iş yok.
- Parçacık üst sınırı: menü için **40** (oyun 120).
- Düşük güç modu: `Ortam.nefes()` yavaşlatılabilir.
- Ekran kapanınca döngü durmalı (`DisposableEffect`).

---

## Riskler

| Risk | Etki | Önlem |
|---|---|---|
| Recomposition her karede | CPU %30+ | Zamanı yalnızca `Canvas` içinde oku |
| Çok parçacık → FPS düşer | Telefonda takılma | Menüde üst sınır 40 |
| Ateş bölgeleri yanlış | Efekt görselin dışında | Ölçülen koordinatlar (yukarıda) |
| Su efekti "ucuz" görünür | Kalite düşer | Opaklık %25 ile sınırla, gerçekçi olmayı denemez |
| Arka plan her yeniden çizimde decode | Aşırı bellek | `remember` ile bir kez decode (zaten var) |

---

## Sonuç

**Motor değişikliği GEREKMİYOR.** İhtiyacın olan 8 özellikten 4'ü tam, 2'si kısmi var; eksik olan sprite sheet ve shader **bu iş için gerekli değil**.

Asıl eksik: **menüde döngü yok.** Oyun ekranındaki döngü ve efekt fonksiyonlarının tamamı hazır — sadece menüye bağlanması gerekiyor.

**Tahmini iş:** 1 gün. Yeni kütüphane yok, yeni motor yok, mevcut test edilmiş fonksiyonların kullanımı.
