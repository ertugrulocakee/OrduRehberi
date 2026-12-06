# Ordu Rehberi

Ordu ilini tanıtan, gezilecek yerleri, otelleri, restoranları, yöresel lezzetleri,
türküleri, etkinlikleri ve kullanıcı deneyimlerini bir araya getiren Android uygulaması.
Veriler Firebase (Firestore, Authentication, Storage) üzerinde tutulur.

Depoda iki uygulama bulunur:

| Modül      | Açıklama |
|------------|----------|
| `app`      | Ziyaretçilere yönelik Ordu Rehberi uygulaması |
| `adminapp` | İçerikleri ekleyip güncelleyen yönetici uygulaması |

## Özellikler

Ordu Rehberi, Ordu için **kültürel bir sosyal ağ** ile **TripAdvisor tarzı bir gezi rehberini**
birleştirir. Giriş yaptıktan sonra alt menüde beş sekme bulunur:

### Akış — Ordu deneyimleri
- Gezginlerin fotoğraflı, puanlı deneyim paylaşımları (isteğe bağlı mekan adıyla)
- **Beğeni** (fotoğrafa çift dokunarak da beğenilebilir), **yorumlar** ve dışarıya **paylaşım**
- Filtreler: Hepsi · **Takip Ettiklerim** · Gezilecek Yerler · Restoran · Otel · İstasyon
- Paylaşan kişiye dokununca profiline gidilir

### Keşfet — Ordu'nun en iyi yerleri
- Gezilecek yerler, restoranlar, oteller ve istasyonlar tek listede
- Her mekan için gezgin yorumlarından hesaplanan **ortalama puan** ve **yorum sayısı**
- **"Ordu'nun En İyileri"** vitrini; az yorumlu mekanların sırayı bozmaması için
  Bayes ortalamasıyla sıralama
- Sıralama: En yüksek puan · En çok yorumlanan · **Yakınımda** (konuma göre mesafe) · A–Z
- Türkçe karakter duyarsız arama ve kategori filtreleri
- Mekanları **favorilere** kaydetme

### Her içeriğe yorum ve puan
- Yemek tarifleri, türküler, hayvancılık, tarım ürünleri, medya, spor, yetkililer, sanayi
  firmaları, okullar ve kültür-sanat etkinliklerinin detay ekranlarında **Yorumlar ve Puanlar** bölümü
- Ortalama puan, 5'ten 1 yıldıza **puan dağılımı**, son yorumlar ve **Tüm yorumlar** ekranı
- Herkesin bir içeriğe tek değerlendirmesi olur; yeniden yazınca güncellenir, istenirse silinir
- Yoruma **fotoğraf** eklenebilir; yorumlar **"Faydalı"** oylanabilir ve "En faydalı"ya göre sıralanabilir
- Uygunsuz yorumlar **şikâyet** edilir; yönetici uygulamasındaki **Yorum Denetimi** ekranından silinir
- Liste satırlarında **★ puan rozeti**; "En yüksek puan / En çok yorumlanan / A–Z" sıralaması
- Kültür sekmesinde **Topluluğun Favorileri** vitrini (Bayes ortalamasıyla)
- Profilde **Değerlendirmeleri** ekranı ve yeni rozetler (Eleştirmen, Usta Eleştirmen, Faydalı Kalem)

### Instagram tarzı: hikâyeler, Keşfet ve etiketler
- Akışın üstünde **24 saatlik hikâyeler**: renkli halka izlenmemiş, gri halka izlenmiş; tam ekran izleyici
  (dokun: ileri/geri, basılı tut: duraklat), kendi hikâyende görüntülenme sayısı ve silme
- **#etiketler**: açıklamadaki etiketlere dokununca o etiketin gönderileri açılır
- **Keşfet ızgarası** (üstteki 🔍): fotoğraflı deneyimler popülerliğe göre 3'lü ızgarada,
  gündemdeki etiketler ve #etiket / mekan / kullanıcı araması; dokununca gönderi tam kartla açılır

### Bildirimler
- Beğeni, yorum, takip ve "faydalı" oyları için uygulama içi bildirimler; ana sayfadaki zilde okunmamış sayısı

### Orduspor — taraftar merkezi
- **Sıradaki maç** ve canlı geri sayım
- **Skor tahmini**: taraftarlar maç başlayana kadar tahmin yapar; topluluğun galibiyet /
  beraberlik / mağlubiyet dağılımı ve en çok tahmin edilen skor gösterilir
- **Tahmin Kralları**: tam skor 3, doğru sonuç 1 puan
- Son 5 maç formu, sezon özeti (O-G-B-M, averaj, puan) ve son sonuçlar
- Kulüp tarihçesi ve **Taraftar Tribünü** (mesaj + beğeni)
- Maçlar, skorlar ve tarihçe **yönetici uygulamasındaki "Orduspor Yönetimi"** ekranından girilir

### Kültür — Ordu'yu tanı
- Her gün değişen **"Günün Ordu Bilgisi"**
- "Ne Kadar Ordulusun?" bilgi yarışması
- Yöresel lezzetler, türküler, kültür-sanat etkinlikleri, fındık ve tarım, hayvancılık,
  yerel medya, spor, eğitim, sanayi, yönetim, hava durumu ve ulaşım

### Profil — gezgin kimliği
- Paylaşım, alınan beğeni, takipçi ve takip sayıları
- Katkıya göre **gezgin unvanı** (Yeni Gezgin → Ordu Elçisi) ve **7 rozet**
  (İlk Adım, Ordu Gezgini, Kâşif, Sevilen Kalem, Fındık Yıldızı, Hemşehri, Ordu Elçisi)
- Diğer gezginleri **takip etme**, paylaşım ızgarası ve favori mekanlar

### Diğer
- Tüm eski liste ekranlarında anlık arama, hava durumu ekranı
- **Türkçe ve İngilizce** arayüz (cihaz diline ya da Android 13+ uygulama dili ayarına göre); içerikler Türkçe kalır.
  Yönetici uygulaması yalnızca Türkçedir. Ayrıntılar: [docs/mimari.md](docs/mimari.md) → "Dil desteği"
- Android 13+ uyumlu fotoğraf seçici (depolama izni gerekmez)

> **Önemli:** Beğeni, yorum, takip ve favoriler için Firestore güvenlik kurallarının bu
> yazmalara izin vermesi gerekir. Ayrıntılar: [docs/firestore-kurallari.md](docs/firestore-kurallari.md)

## Gereksinimler

- Android Studio Ladybug (2024.2) veya daha yenisi
- JDK 17
- Android SDK 34

## Kurulum

1. Depoyu klonlayın ve Android Studio ile açın.
2. Hava durumu ve yol tarifi anahtarları uygulamada değil, Cloud Functions'ta (Secret Manager) durur.
   Sunucu tarafının kurulumu (anahtarlar, deploy, yönetici yetkisi, App Check, Crashlytics):
   [docs/sunucu.md](docs/sunucu.md). Sunucu kurulmadan da uygulama çalışır; yalnızca hava ve rota
   ekranları "servis henüz kurulmamış" der.
3. Google Maps anahtarı `app/src/debug/res/values/google_maps_api.xml` ve
   `app/src/release/res/values/google_maps_api.xml` dosyalarındadır. Anahtarı Google
   Cloud Console'da paket adı + SHA-1 ile kısıtlamanız önerilir.

## Derleme ve test

```bash
./gradlew :app:assembleDebug          # ziyaretçi uygulaması
./gradlew :adminapp:assembleDebug     # yönetici uygulaması
./gradlew testDebugUnitTest :core:domain:test   # tüm modüllerin testleri
./gradlew :app:assembleRelease        # R8 ile küçültülmüş yayın derlemesi
(cd functions && npm test && npm run test:emulator)   # sunucu fonksiyonları ve güvenlik kuralları
```

Her push ve pull request'te GitHub Actions aynı adımları otomatik çalıştırır.

## Teknik altyapı

- Kotlin 2.0, Android Gradle Plugin 8.7, Gradle 8.11
- `compileSdk` / `targetSdk` 34, `minSdk` 23
- **MVVM**: Hilt (KSP) + `@HiltViewModel` + `StateFlow` durum + tek seferlik olay kanalı,
  `repeatOnLifecycle` ile toplama, repository arayüzleri + Firebase uygulamaları,
  çok modüllü yapı: `core:domain` (saf Kotlin), `core:data`, `core:ui`, `core:testing` ve iki uygulamanın
  ortak ekranları için `feature:hesap`, `feature:rehber`, `feature:hava`, `feature:yarisma`.
  Ayrıntılar: [docs/mimari.md](docs/mimari.md)
- ViewBinding, `ListAdapter` + `DiffUtil`
- Coroutines + Flow (eskimiş `AsyncTask` yerine)
- Firebase BoM 33 (Auth, Firestore, Storage, Functions, App Check, Crashlytics), Material Components 1.12, Picasso
- Jetpack Compose (Material 3) ile yazılan ekranlar: hava durumu
- Cloud Functions (Node 22): `functions/`

## Ekran testleri

- `./gradlew testDebugUnitTest` tüm modüllerin birim ve ekran testlerini çalıştırır.
- `TumEkranlarTest`: manifest'teki her ekran oturum kapalıyken açılır, üzerindeki her butona basılır ve kapatılır (çökme testi).
- `EmulatorluEkranlarTest`: aynı işlemi Firebase emülatöründeki örnek verilerle, giriş yapmış kullanıcıyla yapar; yorum formlarını doldurup gönderir.
  Emülatör çalışmıyorsa atlanır. Çalıştırmak için:

  ```
  firebase emulators:start --only firestore,auth,storage,functions --project demo-ordu
  python3 test-verisi/emulatoru_doldur.py
  ./gradlew :app:testDebugUnitTest
  ```

  Ekran görüntüleri `app/build/ekranlar/` altına, ekranda çıkan uyarılar `app/build/ekranlar/emulator/uyarilar.txt` dosyasına yazılır.

## Örnek veriler

Uygulamayı tanımak için yönetici uygulamasında **⋮ → Örnek Verileri Yükle**'ye dokunun. Bu işlem:

- yemek, türkü, gezi yeri, otel, restoran, okul, etkinlik gibi bölümlere `ornek_` kimlikli kayıtlar ekler,
- 6 örnek gezgin hesabı (`…ornek@example.com`) açar. Bu hesaplar gönderi, #etiket, hikâye, puan, yorum, beğeni ve takip ekler. Hepsi yöneticiyi de takip eder.
- Orduspor bölümüne bir oynanmış ve bir gelecek maç, skor tahminleri ve tribün mesajları ekler.

Görseller `test-verisi/ornek_veri_uret.py` ile üretilen tanıtım görselleridir. Türkü kayıtlarında kısa bir sentez ezgi çalar. İşletme, medya ve yetkili kayıtları kurgusaldır ve "(örnek)" diye etiketlidir. **⋮ → Örnek verileri kaldır** hepsini siler: örnek hesapları, görselleri ve örnek içeriklere yazılmış yorumları.
Hikâyeler ve puanlı yorumlar sunucu saatiyle yazıldığı için "az önce" görünür; hikâyeler 24 saat sonra kaybolur.
