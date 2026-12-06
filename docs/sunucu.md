# Sunucu tarafı kurulumu (Firebase)

Uygulama kodu hazır, ama aşağıdaki adımlar senin Firebase projende **bir kez** yapılmalı.
Bunlar yapılmadan önce uygulama yine çalışır; yalnızca hava durumu ve rota ekranlarında
"servis henüz kurulmamış" uyarısı çıkar.

Gerekenler: Node.js 22 ve Firebase CLI (`npm install -g firebase-tools`), ardından `firebase login`.

## 1. Projeyi seç ve Blaze planına geç

```
firebase use --add        # gercek proje kimligini sec
```

Cloud Functions, Firebase'in kullandıkça öde (Blaze) planını ister. Bu projenin trafiğinde
ücretsiz kota genellikle yeter. Konsolda **Kullanım ve faturalandırma** bölümünden bütçe uyarısı (örneğin 5 $) kurmanı öneririm.

## 2. API anahtarları (artık uygulamanın içinde değil)

Anahtarlar Google Secret Manager'da durur; uygulama yalnızca `havaDurumu` ve `rota` fonksiyonlarını çağırır.

```
firebase functions:secrets:set OPENWEATHER_ANAHTARI   # openweathermap.org anahtari
firebase functions:secrets:set YOL_TARIFI_ANAHTARI    # Google Directions API anahtari
```

**Yol tarifi anahtarı ayrı olsun.** Google Cloud konsolunda **API'ler ve Hizmetler → Kimlik bilgileri**
bölümünden yeni bir anahtar oluştur ve şöyle ayarla:
- **API kısıtlaması:** yalnızca *Directions API*.
- **Uygulama kısıtlaması:** yok, çünkü anahtar sunucuda çalışıyor.

**Haritalar anahtarı (`google_maps_key`) uygulamada kalmak zorunda**, çünkü Maps SDK onu istiyor. Bu yüzden onu kısıtla:
- **Uygulama kısıtlaması:** *Android uygulamaları*. İki paket ekle (`com.ocak.firebaseordu`, `com.ocak.adminapp`) ve imza
  SHA-1'lerini gir (`./gradlew signingReport`).
- **API kısıtlaması:** yalnızca *Maps SDK for Android*.

Eski OpenWeather anahtarı APK'larda açıkta kaldığı için openweathermap.org'da onu iptal edip yenisini oluştur.
Eski Directions anahtarı da eski sürümlerin kodunda açıktaydı; onu da iptal et.

## 3. Yayınla (deploy)

```
cd functions && npm ci && cd ..
firebase deploy --only functions,firestore,storage
```

İlk deploy'da CLI `YONETICI_EPOSTALARI` değerini sorar. Yönetici hesaplarının e-postalarını
virgülle ayırarak yaz. Cevap `functions/.env.<proje-kimligi>` dosyasına kaydedilir; bu dosyayı repoya ekleme.

## 4. Yönetici yetkisi

Kurallar artık e-posta yerine token'daki `yonetici` özelliğine bakıyor. Yönetici uygulamasına giriş yapan hesap
listede varsa ve e-postası doğrulanmışsa yetkiyi otomatik alır. Bunu `yoneticiOl` fonksiyonu yapar.
Bir yöneticiyi çıkarmak için:
1. Listeden sil ve yeniden deploy et.
2. Kişi bir sonraki girişinde yetkisini kaybeder.

Hemen kesmek için hesabın oturumunu konsoldan kapat (**Authentication → kullanıcı → Devre dışı bırak**).

## 5. Puan özetleri

Mekan belgelerindeki `puanSayisi` ve `puanToplami` alanlarını, her yorumda sunucu günceller.
Deploy'dan önce eklenmiş mekanlar için bu özet bir kez hesaplanmalı:
**Yönetici uygulaması → ⋮ → Mekan puanlarını yeniden hesapla.** Özeti olmayan mekanlar o zamana kadar
eski yöntemle, yani tüm yorumlarını okuyarak gösterilir.

## 6. App Check

1. Konsolda **App Check** bölümüne gir ve iki Android uygulamasını *Play Integrity* ile kaydet.
2. Hata ayıklama sürümü için: uygulamayı çalıştır, Logcat'te `DebugAppCheckProvider` satırındaki
   token'ı kopyala ve **App Check → Uygulamalar → ⋮ → Debug token'larını yönet** bölümüne ekle.
3. Konsoldaki metriklerde isteklerin çoğu "doğrulanmış" görününce:
   - **Firestore**, **Storage** ve **Authentication** için *Zorunlu kıl*'a bas.
   - `functions/.env` dosyasında `APP_CHECK_ZORUNLU=true` yap ve `firebase deploy --only functions` çalıştır.

Eski sürümleri kullananlar varken zorunlu kılarsan onların istekleri reddedilir. Bu yüzden önce yeni sürümün yayılmasını bekle.

## 7. Crashlytics

Konsolda **Crashlytics** sekmesini aç. Yayın sürümü kendiliğinden rapor gönderir; hata ayıklama sürümü göndermez.
R8 eşleme dosyası yayın derlemesinde otomatik yüklenir, böylece raporlar okunur kalır.

## Yerelde deneme (emülatör)

```
cd functions && npm ci
printf 'OPENWEATHER_ANAHTARI=\nYOL_TARIFI_ANAHTARI=\n' > .secret.local
npm test                 # saf birim testleri
npm run test:emulator    # kurallar + fonksiyonlar, Firebase emulatorunde
```
