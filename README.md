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

- **Ordu Tanıtım:** yemekler, türküler, hayvancılık, tarım ürünleri, medya, spor,
  yetkililer, sanayi, okullar ve etkinlikler
- **Ordu Seyahat:** gezi kitabı, oteller, restoranlar, istasyonlar; harita üzerinde
  yol tarifi, arama ve yorumlar
- **Tüm listelerde anlık arama** – Türkçe karakter ve büyük/küçük harf duyarsız
  ("cambasi" yazmak "Çambaşı Yaylası"nı bulur)
- **Ordu hava durumu** – Türkçe açıklama, hissedilen sıcaklık, km/sa rüzgâr,
  24 saat biçimi, dokunarak yeniden deneme
- **Ordu Deneyimleri** – kullanıcıların fotoğraflı deneyim paylaşımı
  (Android 13+ uyumlu sistem fotoğraf seçici; depolama izni gerekmez)
- "Ne kadar Ordulusun?" bilgi yarışması, kullanıcı hesabı yönetimi

## Gereksinimler

- Android Studio Ladybug (2024.2) veya daha yenisi
- JDK 17
- Android SDK 34

## Kurulum

1. Depoyu klonlayın ve Android Studio ile açın.
2. Proje kökündeki `local.properties` dosyasına (repoya eklenmez) hava durumu
   anahtarını ekleyin:

   ```properties
   OPENWEATHER_API_KEY=openweathermap_api_anahtariniz
   ```

   Anahtar tanımlı değilse uygulama çalışır, yalnızca hava durumu ekranı bunu bildirir.
   Ücretsiz anahtar: <https://openweathermap.org/api>
3. Google Maps anahtarı `app/src/debug/res/values/google_maps_api.xml` ve
   `app/src/release/res/values/google_maps_api.xml` dosyalarındadır. Anahtarı Google
   Cloud Console'da paket adı + SHA-1 ile kısıtlamanız önerilir.

## Derleme ve test

```bash
./gradlew :app:assembleDebug          # ziyaretçi uygulaması
./gradlew :adminapp:assembleDebug     # yönetici uygulaması
./gradlew :app:testDebugUnitTest      # birim testleri
```

Her push ve pull request'te GitHub Actions aynı adımları otomatik çalıştırır.

## Teknik altyapı

- Kotlin 2.0, Android Gradle Plugin 8.7, Gradle 8.11
- `compileSdk` / `targetSdk` 34, `minSdk` 23
- ViewBinding (kaldırılan `kotlin-android-extensions` yerine)
- Coroutines + `lifecycleScope` (eskimiş `AsyncTask` yerine)
- Firebase BoM 33, Material Components 1.12, Picasso, OkHttp 4
