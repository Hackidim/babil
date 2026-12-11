# Babil — Konsept ve Ekran Tasarımı

**Tarih:** 2026-12-11
**Durum:** Onay bekliyor
**Stüdyo:** YSF Works · **Paket:** `com.ysfworks.babil`

---

## 1. Amaç ve neden

Tek dokunuşlu bir kule dizme oyunu. Oyuncu bloğu tam üstüne oturtmaya
çalışır; ıskalarsa taşan kısım kesilir, kule daralır. 25. kattan sonra
**Babil'in Laneti** devreye girer ve kule çökmeye başlar.

Amaç sadece "çalışan bir oyun" değil: **mağazada bakınca farklı duran,
oynanırken adaletsiz hissettirmeyen, yükseldikçe görsel olarak değişen**
bir oyun.

Neden şimdi: oyun mekaniği zaten çalışıyor (motor, çizim, ses, ikon hazır).
Eksik olan **tutarlı bir görsel kimlik**. Şu an menü "antik Babil", oyun içi
ise "pastel yuvarlak bloklar" — iki ayrı oyun gibi duruyor.

### Referans analizi: City Bloxx (`com.zeek.citybloxx`)

Nokia'nın 2005 oyununun remake'i, 1M+ indirme, 4.7 puan. İnceledik.

**Alınacaklar:**
- Piksel/retro sanat küçük ekranda net okunuyor, üretimi ucuz
- Mükemmel vuruşta **yıldız parıltısı** geri bildirimi
- Vinç: blok havada "asılı", nereden geldiği belli
- Birden fazla mod → uzun ömür

**Alınmayacaklar:**
- Kullanıcı yorumu: *"binalar çok sallanıyor, ne kadar düzeltirsem
  düzelteyim en ufak hatada eski salınıma dönüyor"* → **lanet
  öngörülemez olursa oyuncu siler**
- Aşırı reklam
- Ekran altında letterbox siyah bant
- Piksel detayın aşırı incelmesi (900px'te kayboluyor)

---

## 2. Hedefler

1. Menü, oyun, durakla, bitiş — **tek görsel dünya**, tek palet mantığı
2. **Yükselme hissi görsel olsun**: 40. kata çıkan oyuncu "burası başka
   bir yer" demeli
3. Mağaza ekran görüntüsü **sıcak ve parlak** olsun (koyu tema CPI'yı
   yükseltiyor — ölçülmüş sektör bulgusu)
4. Lanet **öngörülebilir** olsun: oyuncu ne zaman çökeceğini görsün
5. Her ekran 2 saniyede anlaşılsın (hyper-casual 8 saniye kuralı)
6. Tüm varlıklar **kodla üretilebilir** olsun (harici sanatçı yok)

## 3. Hedef olmayanlar

- Bulmaca modu (v2)
- Online liderlik tablosu
- Reklam / uygulama içi satın alma
- Çoklu dil (v1: TR + EN metinler hazır, arayüz TR)
- Müzik bestecisi / harici ses dosyası

## 4. Anti-hedefler (teknik olarak çalışsa da başarısız sayılır)

- Menü ile oyun içi paletin uyuşmaması
- Lanetin rastgele cezalandırması
- Ekran görüntüsünün koyu/tekdüze çıkması
- Piksel dilin tipografiyi de ele geçirip okunaksız hale getirmesi
- 15 MB üstü APK

## 5. Kısıtlar

- Kotlin + Jetpack Compose + Canvas, minSdk 24
- Sadece `google()` + `mavenCentral()` bağımlılıkları
- Varlıklar prosedürel üretilir: `Pillow` (sprite), `numpy/scipy` (ses)
- Tek elle, dikey oynanır
- 60 FPS hedefi (düşük segment dahil)

---

## 6. Yaklaşımlar

| | Yaklaşım | Ne yapar | Neden elendi / seçildi |
|---|---|---|---|
| A | **Yükseliş** | Sıcak çölden yıldızlı geceye gradyan; blok rengi katla değişir | İlerleme hissi mükemmel, ama tek başına fazla "genel vektör" |
| B | **Kil Tablet** | Her şey antik kil, çivi yazısı doku | Çok özgün ama tekdüze, ilerleme hissi zayıf, ikonda koyu |
| C | **Gece Nöbeti** | Şu anki hâli: mor-altın, karanlık | CPI riski, menü/oyun paleti çelişiyor |
| D | **Piksel Retro** | Piksel bloklar, retro dil | Üretimi ucuz, farklılaşma yüksek, ama tipografiye uygulanırsa okunaksız |

**Seçilen: A + D melezi — "Yükseliş Taşları"**

A'nın yükseklik evrimini alıyoruz (ilerleme hissi + parlak mağaza görseli),
D'nin piksel/doku dilini bloklara ve efeklere uyguluyoruz (farklılaşma).
B'nin kil dokusunu bloklara gömüyoruz. C'nin lanet atmosferini en üst
bantta koruyoruz.

**Kritik ayrım:** piksel dil **varlıklarda** (blok, arka plan, parçacık,
çerçeve), tipografide **değil**. Tipografi antik/kazınmış kalır. Bu, "antik
eserler piksel mozaikle işlenmiş" hissi verir — Papers, Please'in ciddi
tipografi + piksel sanat kombinasyonu gibi.

**Reddedilen fontlar:**
- Silkscreen — Türkçe karakterlerin 6'sı yok (`ğ ı İ ş Ğ Ş`), kullanılamaz
- VT323 — Türkçe tam, ama monospace terminal fontu; Cinzel ile çelişir

---

## 7. Görsel dil

### 7.1 Palet: yükseklik evrimi

Arka plan her 10 katta bir bant değiştirir. Geçiş 3 kat boyunca yumuşak
interpolasyonla yapılır (ani sıçrama yok).

| Bant | Katlar | Zemin | Ufuk | Gökyüzü | His |
|---|---|---|---|---|---|
| 0 | 0–9 | `#6B3410` | `#C2703A` | `#E8A857` | Çöl gün batımı |
| 1 | 10–19 | `#5A2A1E` | `#A34A34` | `#D97E4E` | Alacakaranlık |
| 2 | 20–29 | `#3E1E2C` | `#7A3A45` | `#B85A66` | Gün batımı sonu |
| 3 | 30–39 | `#221338` | `#45225A` | `#6B3A72` | Gece çöküyor |
| 4 | 40+ | `#0B0616` | `#1B1033` | `#2A1137` | Yıldızlı gece |

### 7.2 Bloklar: koyudan aydınlığa

Gökyüzü koyulaşırken bloklar **aydınlanır** — "taş yıldıza dönüşüyor"
metaforu, aynı zamanda kontrast garantisi.

| Bant | Blok tonları | Malzeme |
|---|---|---|
| 0 | `#8B4513` `#A0522D` `#7A3B10` | Koyu kil |
| 1 | `#B87333` `#C98A45` | Bakır |
| 2 | `#A87A8C` `#B88A9C` | Gül taş |
| 3 | `#8FA0D0` `#A8B8E0` | Lacivert taş |
| 4 | `#D8E0F0` `#F0F4FF` | Yıldız taşı |

**Altın blok:** `#FFC542` — her bantta sabit, hep en parlak öğe.

Her blok sprite'ı kil tuğla dokusu taşır: ince yatay derz çizgisi, köşe
aşınması, 2–3 tonluk mozaik gölgeleme. Piksel kenar ama **yuvarlatılmış
köşe** (tam 90° retro değil — daha yumuşak, daha modern).

### 7.3 Tipografi

| Rol | Font | Boyut | Not |
|---|---|---|---|
| Oyun adı, büyük skor, kart başlığı | **Cinzel** 700/900 | 26–60sp | Kazınmış taş; harf aralığı geniş |
| Gövde, etiket, buton | **Outfit** 400/700 | 13–18sp | Temiz, yüksek okunurluk |
| Skor rakamları | Cinzel + sabit genişlik | — | Rakam değişince zıplamasın diye tabular hizalama |

### 7.4 VFX dili

| Olay | Efekt | Ses |
|---|---|---|
| Normal vuruş | Kil tozu (3–5 piksel parçacık, aşağı düşer) | `sfx_vurus` |
| Mükemmel vuruş | **Altın yıldız parıltısı** (5 nokta, dışa saçılır) + 60ms beyaz flash | `sfx_mukemmel` |
| Kombo ≥2 | Rozet belirir, her komboda büyür; yıldız sayısı artar | `sfx_kombo` (perde yükselir) |
| Altın blok | Altın ışın sütunu + nabız | `sfx_altin` |
| Kesme | Kırık kil parçası yana savrulur | `sfx_vurus` |
| Lanet başlar | Ekran kenarı kızarır, toz düşer, çatlak yayılır | `sfx_uyari` |
| Çöküş | Bloklar tek tek kopar, moloz | `sfx_cokus` |

Tüm parçacıklar tek bir "efekt dili" kullanır: **2–3 piksel kare, aşağı
yerçekimi, 300–600ms ömür**. Karışık efekt türü yok.

---

## 8. Lanet adaleti (City Bloxx dersinin uygulanışı)

Bu bölüm oyunun en riskli parçası. Kurallar:

1. **Öngörülebilirlik:** Çatlak her zaman **en alttan yukarı** yayılır.
   Oyuncu hangi katın önce çökeceğini görür.
2. **Görünür çubuk:** Lanet çubuğu ekran altında, dolarken rengi
   sarı → turuncu → kırmızı.
3. **Oyuncu kontrolü:** Her doğru vuruş çubuğu **%11 boşaltır**. Yani
   iyi oynayan oyuncu laneti yavaşlatabilir.
4. **Rastgelelik yok:** Çökme sadece zamanlama ile gelir. Zar atılmaz.
5. **Uyarı eşiği:** Çubuk %70'i geçince ses ve vinyet uyarı verir.
6. **Adalet tabanı:** Lanet, blok genişliğini etkilemez — sadece süre
   baskısı yaratır. Oyuncunun isabet becerisi cezalandırılmaz.

---

## 9. Ekran envanteri (yapım sırası)

### 9.1 Açılış ekranı (~900 ms)
Siyah zemin → altın ziggurat silüeti piksel piksel çizilir → "YSF WORKS"
altta belirir → menüye fade. Dokunma ile atlanabilir.

### 9.2 Ana menü
- Arka plan: Bant 0 paleti + ziggurat silüeti + yavaş süzülen toz
- **BABİL** — Cinzel 900, altın, kazınmış gölge, hafif nabız
- "Kule çökmeden ne kadar yükseğe?" — Outfit, `%62` beyaz
- **BAŞLA** — altın gradyan pill, piksel kenarlı çerçeve
- Kil tablet kartı: *En iyi skor* / *En yüksek kule* (piksel 9-slice çerçeve)
- Alt ipucu: "Dokun ve bloğu bırak…" — `%42` beyaz, 2 satır
- Sağ üst: ayarlar (piksel dişli, 48dp dokunma alanı)
- Sol üst: ses aç/kapa (piksel hoparlör)

### 9.3 Oyun ekranı (HUD)
- Üst orta: **skor** (Cinzel, 54sp, tabular) + altında "12. KAT"
- Sol üst: "REKOR 340" küçük, soluk
- Sağ üst: **duraklat** butonu (48dp)
- Orta: kombo rozeti (yalnızca kombo ≥2)
- Alt: lanet çubuğu (yalnızca lanet aktifken)
- Gezinen blok: altında **gölge önizleme** + kesikli kılavuz çizgiler
- Kenar vinyeti: lanet arttıkça kırmızıya döner

### 9.4 Duraklatma menüsü
- Oyun donar, arka plan `%85` karartılır + hafif blur
- Kart: **DURAKLATILDI** (Cinzel), skor + kat
- Butonlar: **DEVAM** (altın) / **YENİDEN** (çizgili) / **ANA MENÜ** (çizgili)
- İki anahtar: Ses, Titreşim

### 9.5 Oyun sonu
- Arka plan karartılır, çökmüş kule silüeti
- Kart başlığı sebebe göre: *Kule çöktü* / *Boşluğa düştü* / *Blok bitti*
- Büyük skor + "29 kat"
- **YENİ REKOR!** altın rozet, yoksa "Rekor: 892"
- Küçük istatistik: en iyi kombo, oyun süresi
- Butonlar: **TEKRAR OYNA** (altın) / **ANA MENÜ** (çizgili)

### 9.6 Ayarlar
- Ses anahtarı + % kaydırıcı
- Titreşim anahtarı
- İstatistikleri sıfırla (onay diyaloğu)
- Hakkında / sürüm

### 9.7 İstatistik ekranı
- Toplam oyun, toplam kat, en iyi skor, en iyi kombo, ortalama kat
- Son 10 oyunun küçük çubuk grafiği (piksel)

---

## 10. Teknik kararlar

| Konu | Karar | Gerekçe |
|---|---|---|
| Blok çizimi | Pillow ile üretilen PNG sprite + `FilterQuality.None` | Piksel kenar keskin kalır; kod sadeleşir |
| Arka plan | Canvas gradyan + üretilmiş doku bandı (overlay) | Bant geçişi kodla yumuşak yapılır |
| Parçacıklar | Canvas `drawRect` (sprite yok) | 2–3 piksel kare için asset gereksiz |
| Palet geçişi | `lerp` ile bant interpolasyonu, 3 kat süre | Ani sıçrama olmaz |
| Skor zıplaması | Tabular hizalama (sabit genişlik) | Okunurluk |
| Müzik | 30 sn döngü, mono 22050 Hz WAV (~1.3 MB) | Encoder yok; boyut kabul edilebilir |
| Durum | `Faz` enum'una `DURAKLATILDI` eklenir | Mevcut mimari korunur |
| Ayar saklama | `SkorKaydi` sınıfı genişletilir | Yeni sınıf açmaya gerek yok |

### Dosya yapısı (hedef)

```
com/ysfworks/babil/
├── MainActivity.kt
├── OyunMotoru.kt          (mantık — değişmez)
├── Ses.kt                 (efekt + müzik)
├── SkorKaydi.kt           (+ ayarlar, istatistik)
├── cizim/
│   ├── Sprite.kt          (PNG yükleme, piksel ölçekleme)
│   ├── SahneCizimi.kt     (kule + blok + parçacık)
│   ├── Palet.kt           (bant paleti + lerp)
│   └── Parcacik.kt        (efekt sistemi)
└── ekran/
    ├── AcilisEkrani.kt
    ├── MenuEkrani.kt
    ├── OyunEkrani.kt      (HUD)
    ├── DuraklatmaEkrani.kt
    ├── BitisEkrani.kt
    ├── AyarlarEkrani.kt
    └── IstatistikEkrani.kt
```

`OyunEkrani.kt` (802 satır) parçalanır — tek dosyada 7 ekran olmaz.

---

## 11. Yapım sırası

1. **Varlık üretimi** — Pillow: 9 blok sprite × 5 bant, altın varyant,
   çatlak katmanları, piksel çerçeve (9-slice), ziggurat silüeti
2. **Palet + token revizyonu** — `Palet.kt`, `Tasarim.kt` güncelleme
3. **Ortak bileşenler** — piksel panel, piksel buton, rozet
4. **Oyun ekranı HUD** — skor, kat, kombo, lanet çubuğu, duraklat butonu
5. **Ana menü**
6. **Oyun sonu**
7. **Duraklatma**
8. **Ayarlar + istatistik**
9. **Müzik + ses miksajı**

Her adım sonunda: derle → emülatör/telefon → ekran görüntüsü → düzelt.

---

## 12. Yapıcıya bırakılanlar

- Blok sprite'ının tam piksel çözünürlüğü (öneri: 32×20)
- Ziggurat silüetinin kule ile görsel ilişkisi
- Parçacık sayısı ve hızı (performans testine göre)
- Bant geçiş süresi (3 kat önerildi, ayarlanabilir)
- Müzik tonu (öneri: düşük drone + ara sıra nefes sesi)
