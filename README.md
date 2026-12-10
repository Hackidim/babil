# Babil — Kule Çökmeden Yüksel

**Paket:** `com.ysfworks.babil`
**Stüdyo:** YSF Works
**Sürüm:** 1.0
**minSdk:** 24 · **targetSdk:** 34

Hiçbir görsel/ses dosyası içermeyen, tamamen kodla çizilen tek dokunuşlu kule
oyunu. Tüm grafikler Jetpack Compose `Canvas` ile, sesler sistem tonlarıyla
üretilir — bu yüzden APK küçük ve derleme hızlıdır.

---

## Oynanış

Ekrana dokun, bloğu bırak. Üstteki bloğun **tam üstüne** oturtursan bloğun
genişliği korunur. Azıcık kayarsan taşan kısım kesilir, sonraki blok daha dar
olur. Hiç oturtamazsan kule devrilir.

**Mükemmel vuruş toleransı:** ±14 sanal birim (blok genişliğinin ~%3'ü).

### İki mekanik

| Mekanik | Ne zaman devreye girer | Etkisi |
|---|---|---|
| **Babil'in Laneti** | 25. kattan sonra | Alt katmanlar çatlar, ekran altındaki çubuk dolar ve kubbe çöker. Acele etmen gerekir. Başarılı bir vuruş çubuğu biraz boşaltır. |
| **Altın Blok** | Her 9–14 blokta bir | Altın bloğu tam oturtursan blok **+80 birim genişler** ve bonus puan kazanırsın. Lanetin panzehiri. |

### Puanlama

- Normal vuruş: **+10**
- Mükemmel vuruş: **+10 + (kombo × 5)**
- Kombo her mükemmel vuruşta artar, bir ıskada sıfırlanır

### Zorluk eğrisi

Blok hızı `300ms + (kat × 14)` ile artar, en fazla `980`. Her blokta %12'lik
rastgele hız sapması vardır, bu yüzden ritmi ezberlemek işe yaramaz.

---

## Klasör yapısı

```
app/src/main/java/com/ysfworks/babil/
├── MainActivity.kt      # giriş, tema
├── OyunMotoru.kt        # tüm oyun mantığı (Compose'dan bağımsız)
├── OyunEkrani.kt        # Canvas çizim + UI katmanı
├── SkorKaydi.kt         # SharedPreferences (rekor, en iyi kat)
└── Ses.kt               # ToneGenerator ile efektler

araclar/
├── gorseller.sh         # vektör ikon üretimi (ImageMagick)
├── ikon-uret.py         # saf Python PNG üretimi (yedek)
└── ikon-uygula.sh       # AI ikonunu tüm boyutlara dönüştürür
```

Motor bilinçli olarak Compose'dan ayrı tutuldu: `OyunMotoru` saf Kotlin,
hiçbir Android sınıfı kullanmıyor. Bu sayede birim testi yazılabilir ve çizim
katmanı değişse bile mantık bozulmaz.

---

## Derleme

```bash
ms-derle projeler/Babil          # debug APK
ms-surum projeler/Babil          # imzalı release
ms-kur                           # son APK'yı kur
```

## İkon değiştirme

AI ile yeni ikon üretirsen:

```bash
cp yeni-ikon.png magaza/gelen/ikon.png
bash araclar/ikon-uygula.sh magaza/gelen/ikon.png magaza/gelen/feature.png
ms-derle projeler/Babil
```

Betik tek kareden yola çıkıp şunları üretir: 5 mipmap boyutu, adaptive icon
katmanları, `mipmap-anydpi-v26` XML'leri ve mağaza ikonu (512×512).

---

## Yayın notları

### Nereye yüklenecek

| Mağaza | Ücret | AdMob desteği |
|---|---|---|
| Samsung Galaxy Store | Ücretsiz | ✅ |
| Amazon Appstore | Ücretsiz | ✅ |
| Huawei AppGallery | Ücretsiz | ❌ (reklam sınırlı) |
| itch.io | Ücretsiz | ❌ (APK/web satışı için) |

> AdMob yalnızca Google Play, App Store, Amazon, Samsung, Xiaomi GetApps,
> OPPO ve VIVO mağazalarını tanıyor. APKPure/Aptoide/itch.io üzerinden
> yayınlanan sürümlerde reklam geliri neredeyse sıfır olur.

### Reklam eklemek için gerekenler

1. AdMob hesabı + uygulama kaydı (`com.ysfworks.babil`)
2. Reklam birimi kimlikleri
3. `build.gradle.kts`'e `play-services-ads` bağımlılığı
4. Manifest'e `APPLICATION_ID` meta verisi
5. Gizlilik politikası URL'si (reklam varsa **zorunlu**)

Kod buna hazır: `OyunMotoru.faz` alanı `BITTI` olduğunda geçiş reklamı,
"devam et" için ödüllü reklam tetiklenecek tek yer burası.

### Play Store'a giriş şartları (2026)

- Tek seferlik **25 USD**
- **Ön ödemeli kart kabul edilmiyor** (Papara, İninal, Tosla, Paycell, TROY)
  → gerçek banka Visa/Mastercard gerekir
- Kişisel hesap: **12 tester × 14 gün kesintisiz** kapalı test
- Kişisel hesapta geliştiricinin **gerçek adı ve adresi** uygulama sayfasında
  görünür (kapatılamaz)
