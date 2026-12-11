# Babil — Canlı Arka Plan Sistemi Planı

**Tarih:** 2026-12-11
**Durum:** Onay bekliyor
**Kapsam:** Sadece oynanış ekranının arka planı. Oyun mekaniği, skor, ayarlar değişmez.

---

## 1. ChatGPT planının doğru ve eksik yanları

**Doğru:**
- Parallax + katmanlı hareket yaklaşımı doğru
- Kule yükseldikçe dünyanın değişmesi (bant sistemi) zaten var
- Compose Canvas ile yapılabilir, motor değişikliği gerekmez
- Animasyonlar duraklatılabilir olmalı (mevcut `motor.duraklatildi` kullanılır)

**Eksik / düzeltilmesi gereken:**

| ChatGPT diyor | Gerçek |
|---|---|
| "Arka plan görsellerini ayrı katmanlar olarak üretelim" | **Elimizdeki görsel tek parça.** Katmanlara ayrılamaz — AI birleşik üretti. 5 katman × 5 bant = **25 yeni görsel** gerekir. |
| "Meşale alevleri, duman" | Meşale görselin **içinde** pişmiş. Ayrı animasyon için ayrı PNG gerekir. |
| "Palmiye yaprakları sallanır" | Yaprak görselin içinde. Sallanması için ya ayrı katman ya da bölgesel shader gerekir. |
| AGSL shader | `RuntimeShader` **API 33+**. minSdk 24 → eski cihazlarda çalışmaz, fallback şart. |
| Performans | Frame döngüsü şu an **tüm ekranı yeniden compose ediyor**. Bu düzeltilmeli. |

---

## 2. Önerilen mimari: iki aşamalı

### Aşama 1 — "Yaşıyor hissi" (YENİ GÖRSEL GEREKMEZ)

Mevcut tek görseli kullanır, üstüne kodla canlılık ekler:

| Katman | Tür | Hareket |
|---|---|---|
| Arka plan görseli | Görsel | 1.08× ölçek + yavaş sürüklenme (sahte derinlik) |
| Su yansıması parıltısı | Kod | Yatay sinüs dalgası, bölgesel maske |
| Yıldızlar + kayan yıldız | Kod | Titreşim + ara sıra çizgi |
| Bulutlar | Kod | Yavaş yatay kayma, düşük opaklık |
| Ateş böcekleri / toz | Kod | Mevcut `ParcacikSistemi` |
| Mangal kıvılcımı | Kod | Alt köşelerden yukarı, turuncu |
| Işık nefesi | Kod | Ufuk parlaması 4 sn döngü |

**Sonuç:** Görsel canlı hisseder, hiçbir yeni asset gerekmez. ~1 gün kod.

**Sınırı:** Gerçek derinlik yok — görsel düz kalır, sadece üstünde efektler oynar.

### Aşama 2 — Gerçek parallax (10 yeni görsel)

Görsel ikiye bölünür, farklı hızda hareket eder:

```
┌─────────────────────────────────┐
│ gökyüzü (kod, gradyan)   0.02×  │
│ bulutlar (kod)           0.08×  │
│ yıldızlar (kod)          0.05×  │
├─────────────────────────────────┤
│ ORTA KATMAN (görsel)     0.30×  │  uzak şehir + nehir
├─────────────────────────────────┤
│ KULE (oynanış)           1.00×  │
├─────────────────────────────────┤
│ ÖN PLAN (görsel)         0.85×  │  palmiye/duvar, köşelerde
└─────────────────────────────────┘
```

**Gereken görseller: 2 katman × 5 bant = 10 PNG**

| Dosya | İçerik | Şeffaflık |
|---|---|---|
| `orta_bant0..4.png` | Uzak şehir + nehir. Üst kısım **tamamen saydam** (gökyüzü kodla çizilecek) | Üst bölge saydam |
| `on_bant0..4.png` | Sol/sağ köşe palmiyeleri + alt duvar. **Merkez tamamen saydam** (kule görünsün) | Merkez saydam |

**Sonuç:** Gerçek derinlik — kule yükselirken şehir yavaş, ön plan hızlı kayar. ~1 gün kod + görsel üretimi.

---

## 3. Katman yığını (Aşama 2 sonrası)

Çizim sırası (alttan üste):

| # | Katman | Kaynak | Parallax | Not |
|---|---|---|---|---|
| 0 | Gökyüzü gradyanı | `BantPaleti` | 0.02× | Bant renkleri |
| 1 | Bulutlar | Kod | 0.08× | Sadece üst bantlar |
| 2 | Yıldızlar | Kod | 0.05× | 10. kattan sonra |
| 3 | Kayan yıldız | Kod | 0.05× | 8-15 sn'de bir |
| 4 | Uzak şehir + nehir | **Görsel** | 0.30× | Bant başına 1 dosya |
| 5 | Su parıltısı | Kod | 0.30× | Nehir bölgesine maskeli |
| 6 | **Kule + bloklar** | Oynanış | 1.00× | Mevcut kod |
| 7 | Ön plan köşeler | **Görsel** | 0.85× | Bant başına 1 dosya |
| 8 | Ateş/duman | Kod | 0.85× | Mangal konumlarında |
| 9 | Toz/ateş böceği | Kod | 1.00× | Ekran uzayı |
| 10 | Lanet vinyeti | Kod | — | Mevcut |

**Önemli:** Ön plan **sadece köşelerde** — merkez saydam. Aksi halde kuleyi kapatır.

---

## 4. Bant geçişi (kule yükseldikçe dünya değişir)

Mevcut `BantPaleti` zaten 5 bant tanımlıyor (0–9, 10–19, ... 40+).

**Yeni davranış:**
- Bant değişince görsel katmanlar **değişir** (orta + ön plan)
- Geçiş **ani değil**: son 3 katta iki bant görseli üst üste, alfa interpolasyonu
- Kamera kayması zaten var (`motor.kameraSatir`)

**Bellek yönetimi:** 10 görselin hepsi belleğe alınmaz.
- Geçerli bant + komşu bant = **4 görsel** aynı anda bellekte (~2 MB)
- Bant değişince eski ikisi bırakılır

---

## 5. Performans mimarisi

**Mevcut sorun:** Frame döngüsü `kare.intValue++` ile state değiştiriyor → **her karede tüm `OyunEkrani` yeniden compose ediliyor**. Bu, 10 katman eklendiğinde pahalıya patlar.

**Çözümler:**

| # | Önlem | Kazanç |
|---|---|---|
| 1 | Animasyon zamanı `mutableFloatStateOf` olarak tutulur ve **sadece `Canvas` draw lambda'sında okunur** | Recomposition değil, sadece redraw |
| 2 | Bitmap'ler `remember` ile bir kez decode edilir, kare başına decode yok | CPU %90 azalır |
| 3 | Görsel katmanlar `FilterQuality.Low` | GPU yükü |
| 4 | `motor.duraklatildi` ise animasyon zamanı **donar** | Pil + CPU |
| 5 | Yıldız/bulut sadece görünür bantlarda çizilir | Overdraw azalır |
| 6 | Toplam katman **10'u geçmez** | GPU fill-rate |
| 7 | Arka plan WebP (kayıplı), saydam katmanlar WebP alfa | APK + bellek |
| 8 | `Sendirim` (reduced motion) sistem ayarına saygı — animasyonlar %30'a düşer | Erişilebilirlik |

**Hedef:** 60 FPS, orta segment cihazda. Telefonda (Redmi Note 13 Pro) rahat.

---

## 6. AGSL shader — ne zaman, nasıl

| Konu | Karar |
|---|---|
| Kullanım | Su yansıması dalgalanması, ışık kırılması |
| API | `RuntimeShader` **API 33+** |
| Fallback | API < 33 → aynı bölgeye basit animasyonlu gradyan |
| Yükleme | Aşama 2'den sonra, opsiyonel cila |

**Şimdilik erteleyelim.** Parallax + parçacık + su parıltısı (kodla sinüs) yeterli canlılık verir. Shader sonradan eklenecek süs.

---

## 7. Dosya yapısı

```
ui/cizim/
├── ArkaPlan.kt           (yeni) katman yığını + parallax çizimi
├── KatmanGorselleri.kt   (yeni) bant → orta/ön plan bitmap eşlemesi
├── Gokyuzu.kt            (yeni) gradyan + bulut + yıldız + kayan yıldız
├── SuParlti.kt           (yeni) nehir bölgesi animasyonu
├── BantPaleti.kt         (mevcut) renk bantları
├── BantGorselleri.kt     (mevcut) tekil görsel — Aşama 2'de KatmanGorselleri'ne devrolur
├── Parcacik.kt           (mevcut) toz/ateş böceği
├── BlokCizimi.kt         (mevcut) değişmez
└── Derinklik.kt          (mevcut) değişmez

ui/ekran/OyunEkrani.kt    (mevcut) SahneCizimi sadeleşir, ArkaPlan'a devreder
```

---

## 8. Test planı

Birim testi yazılabilir (saf matematik):

| Test | Ne doğrular |
|---|---|
| `ParallaxTest` | Katman hızları doğru oranda; kamera 0'da katman ofseti 0 |
| `KatmanGorselleriTest` | Bant 0–4 eşlemesi, bant yoksa null döner |
| `GokyuzuTest` | Yıldız konumları deterministik, kayan yıldız zamanlaması |
| `SuParltiTest` | Dalga fazı süreyle ilerler, ekran dışına taşmaz |
| `BantGecisTest` | 3 kat geçiş alfa değerleri 0→1, bant sınırında atlama yok |

Görsel doğrulama: CI emülatör + telefon.

---

## 9. Yapım sırası

### Aşama 1 (yeni görsel yok)
1. `ParallaxTest` + parallax matematiği (görsel tek, hafif sürüklenme)
2. Performans düzeltmesi (frame state ayrımı)
3. `Gokyuzu.kt` — bulut, yıldız, kayan yıldız
4. `SuParlti.kt` — nehir parıltısı (bölgesel, görselin su alanına)
5. Parçacık genişletmesi — ateş böceği, mangal kıvılcımı, toz
6. Duraklatma + reduced-motion bağlantısı
7. Telefonda test, ekran görüntüsü

### Aşama 2 (10 yeni görsel gelince)
8. `KatmanGorselleri.kt` — 2 katman × 5 bant
9. `ArkaPlan.kt` — gerçek parallax yığını
10. Bant geçiş interpolasyonu
11. Bellek yönetimi (4 görsel sınırı)
12. Telefonda test

---

## 10. Senden gerekenler

**Aşama 1 için:** Hiçbir şey. Mevcut görselle başlarım.

**Aşama 2 için:** 10 görsel. Promptları `magaza/gelen/arkaplan/` için ayrı liste olarak yazacağım; özet:

| Katman | Bant | Prompt anahtarı |
|---|---|---|
| `orta` | 0–4 | "distant Babylon city and river only, **transparent sky above the horizon line**, no foreground objects" |
| `on` | 0–4 | "foreground only: palm fronds on the **left and right edges** and a low wall at the bottom, **fully transparent centre and top**, PNG alpha" |

**Kritik uyarı:** ChatGPT saydam PNG'de zorlanır. Merkez/üst bölgenin gerçekten saydam olduğunu kontrol edeceğim; değilse Pillow ile maske çıkarırım (mümkün ama görsel kaybı olur).

---

## 11. Riskler

| Risk | Etki | Önlem |
|---|---|---|
| ChatGPT saydam PNG veremez | Aşama 2 gecikir | Pillow ile arka planı sil (bant rengine göre maske) |
| 5 bant × 2 katman tutarlı çıkmaz | Dünya tutarsız görünür | Bant 0'ı referans ver, diğerlerinde "same scene, change lighting" |
| Overdraw → FPS düşer | Oyun ağırlaşır | Katman sınırı 10, `FilterQuality.Low`, sadece görünen bantlar |
| Ön plan kuleyi kapatır | Oyun oynanamaz | Ön plan merkezi **saydam**, köşe testi |
| Animasyon oyuncuyu yorar | Dikkat dağılır | Sakin hızlar: bulut 40 sn'de bir ekran, yıldız titreşimi ±%15 opaklık |

---

## 12. Yapıcıya bırakılanlar

- Katman hızlarının kesin değerleri (öneri tabloda var, testte ayarlanır)
- Bulut sayısı ve şekli
- Su parıltısının dalga periyodu
- Mangal kıvılcım yoğunluğu
- Bant geçişinin kaç katta tamamlanacağı (öneri: 3)
