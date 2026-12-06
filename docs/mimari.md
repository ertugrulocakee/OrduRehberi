# Mimari (MVVM)

Her iki uygulama (`app` – ziyaretçi, `adminapp` – yönetici) aynı yapıyı izler:
**ViewBinding + Hilt + ViewModel (StateFlow) + Repository**. Ekranlar Firebase'i
doğrudan bilmez; tüm veri erişimi repository arayüzleri üzerinden yapılır.

```
ui (Activity / Fragment / Adapter)
   │  durum: StateFlow   olay: Channel (tek seferlik)
   ▼
ViewModel (@HiltViewModel)
   │  suspend fonksiyonlar / Flow
   ▼
Repository arayüzü (data/repository)  ──►  Firebase uygulaması (FirebaseXRepository)
   ▲
domain (saf Kotlin modelleri ve kurallar – Android/Firebase yok)
```

## Modüller

İki uygulamanın ortak kodu Gradle modüllerindedir; uygulamalar yalnızca kendilerine özgü ekranları taşır.

```
app (ziyaretçi)          adminapp (yönetici)
   │                         │
   ├── feature:hesap    giriş, kayıt, hesap ayarları
   ├── feature:rehber   katalog detayları, oteller/restoranlar/gezi yerleri, ulaşım, harita
   ├── feature:hava     hava durumu
   ├── feature:yarisma  "Ne Kadar Ordulusun?" sınavı
   │        │
   ├── core:ui          taban sınıflar, Yonlendirici, ortak tasarım kaynakları (renk, stil, görsel)
   ├── core:data        Firebase repository'leri, KonumSaglayici, Hilt modülleri
   └── core:domain      saf Kotlin modeller ve kurallar (Android yok, JVM modülü)

core:testing             testler için sahte repository'ler ve AnaDispatcherKurali
```

| Modül | İçerik |
|---|---|
| `core:domain` | `Katalog`, `Sinav`, `HavaDurumu`, `Kullanici` modelleri, `MetinArama`. Kotlin/JVM modülüdür; Android'e bağımlılık derleme düzeyinde engellenir. |
| `core:data` | Ortak repository arayüzleri + Firebase uygulamaları (`KatalogRepository`, `OturumRepository`, `ZiyaretciYorumRepository`, `YarismaRepository`, `HavaRepository`), `KonumSaglayici`, `FirebaseModule`, `CekirdekVeriModulu`. |
| `core:ui` | `TemelActivity`, `TemelViewModel`, `topla`/`toplaGorunum`, `gorselYukle`/`profilResmiYukle`, `WebActivity`, `Yonlendirici`. |
| `feature:*` | İki uygulamada da bulunan ekranlar, ViewModel'leri ve yerleşimleri. |
| `app`, `adminapp` | Uygulamaya özel ekranlar (`ui/<özellik>/`), uygulamaya özel repository'ler (`data/repository`), `RepositoryModule` ve `Yonlendirici` uygulaması (`di/`). |

Uygulama içindeki paketler de aynı ayrımı izler: `domain/` (saf Kotlin), `data/repository/`
(arayüz + `FirebaseXRepository` aynı dosyada), `di/` (Hilt), `ui/<özellik>/` (ekran, ViewModel,
adapter yan yana), `ui/ortak/`.

### Yonlendirici

Ortak ekranlar uygulamaya göre farklı yerlere gider (girişten sonra ziyaretçide ana sayfa,
yöneticide deneyim listesi; yöneticide ulaşım/test için "Güncelle" menüsü; ziyaretçide
detay sayfasının altında puanlı yorum bölümü). Ortak modüller bu ekranları bilmez;
`core:ui` içindeki `Yonlendirici` arayüzünü kullanır, her uygulama kendi uygulamasını
Hilt ile bağlar (`UygulamaYonlendirici`, `YoneticiYonlendirici`). Enjeksiyon olmayan
yerlerden `context.yonlendirici` ile erişilir.

### Konum

Cihaz konumu ve adres bulma `core:data` içindeki `KonumSaglayici`'dadır. Ekran yalnızca
izni ister; konumu ViewModel alır (`KesfetViewModel.konumuAl`, `KatalogDetayViewModel.rotaHazirla`).
Testlerde `SahteKonumSaglayici` verilir.

## Desenler

### ViewModel

```kotlin
@HiltViewModel
class OrnekViewModel @Inject constructor(
    private val repo: KatalogRepository,
    kayit: SavedStateHandle,              // Intent extra'ları buradan okunur
) : TemelViewModel<EkranOlayi>() {

    private val _durum = MutableStateFlow(Durum())
    val durum: StateFlow<Durum> = _durum   // ekranda gösterilecek her şey

    fun kaydet() = calistir(hataOlayi = { EkranOlayi.Mesaj(it.kullaniciMesaji()) }) {
        repo.kaydet(...)
        olay(EkranOlayi.Kapat)             // tek seferlik olay (Toast, kapanma, gezinme)
    }
}
```

- **Durum** (`StateFlow`): yükleniyor bilgisi, listeler, form durumu. Ekran döndürülünce korunur.
- **Olay** (`TemelViewModel.olaylar`, `Channel`): mesaj, ekranı kapat, başka ekrana git. Bir kez tüketilir.
- `calistir { }` coroutine'i `viewModelScope`'ta başlatır ve hatayı olaya çevirir.
- Intent extra'ları `SavedStateHandle` ile okunur. `Uri` metin olarak, konum `DoubleArray` olarak saklanır.

### Ekran

```kotlin
@AndroidEntryPoint
class OrnekActivity : TemelActivity() {
    private val vm: OrnekViewModel by viewModels()
    override fun onCreate(...) {
        ...
        topla(vm.durum) { d -> b.liste.isVisible = d.yuklendi; adapter.submitList(d.ogeler) }
        topla(vm.olaylar) { ortakOlay(it) }
    }
}
```

- `topla` / `toplaGorunum`, `repeatOnLifecycle(STARTED)` ile toplar; ekran arka plandayken dinleme durur.
- Listeler her yerde `ListAdapter` + `DiffUtil` kullanır.
- Görseller `ImageView.gorselYukle(url)` ile yüklenir.

### Compose ekranları

Ekranlar parça parça Jetpack Compose'a taşınıyor. İlk taşınan `feature:hava` (`HavaEkrani.kt`).

- Compose kullanan modül `alias(libs.plugins.kotlin.compose)` eklentisini ve `buildFeatures { compose true }` ayarını açar.
  Compose kütüphaneleri `core:ui` üzerinden (`libs.bundles.compose`) gelir.
- Ortak tema `core:ui`'deki `OrduTema`. Renkleri View ekranlarıyla aynı `colors_tema.xml` kaynaklarından alır.
- Ekran iki parçadır. Biri ViewModel'i alıp durumu `collectAsStateWithLifecycle` ile toplar.
  Öteki yalnızca durumu ve olay lambdalarını alır; önizleme ve testler bunu kullanır.
- Activity `setContent { OrduTema { ... } }` ile ekranı kurar. ViewModel ve testleri değişmez.
- UI testleri Robolectric ile çalışır (`createComposeRule`, bkz. `HavaEkraniTest`).

### Repository

Her repository bir arayüzdür. Firebase uygulaması `RepositoryModule` içinde bağlanır.
Testlerde arayüzün sahte (in-memory) bir sürümü verilir; ViewModel'ler Firebase'siz test edilir.

## Yönetici uygulamasına özel ortak bileşenler

- **`IcerikOlusturActivity`** + `IcerikOlusturViewModel`: tüm "yeni içerik ekle" formlarının tabanı.
  Her form yalnızca alanlarını ve `IcerikSablonu`'nu (zorunlu dosyalar, konum gerekip gerekmediği) tanımlar.
  Görsel/dosya seçme, konum seçme, doğrulama ve Storage'a yükleme tabandadır
  (`BasitFormlar.kt`, `SecenekliFormlar.kt`).
- **`KonumSecActivity`**: eski 7 ayrı harita ekranının yerini alan tek konum seçici (`ActivityResultContract`).
- **`KatalogListesiActivity`**: her katalog türü için arama + listeleme + silme + "yeni ekle".
- `ui/ortak/KatalogGezinme.kt`: türe göre detay/liste/oluşturma ekranını açar.

## Dil desteği (Türkçe / İngilizce)

Ziyaretçi uygulaması Türkçe (varsayılan) ve İngilizce çalışır. Cihaz dili İngilizceyse ya da Android 13+
ayarlarında uygulamaya özel dil İngilizce seçilirse ekranlar İngilizce açılır.

- Ekranlarda ve ViewModel'lerde görünen metinler `core/ui/src/main/res/values/metinler.xml` dosyasındadır;
  İngilizceleri `values-en/metinler.xml`. Veri katmanının hata mesajları `core/data/.../metinler_veri.xml`.
- Kodda `metin(MR.string.anahtar, argumanlar...)` kullanılır (`import com.ocak.ordu.core.ui.R as MR`).
  Context istemediği için ViewModel ve UI durum sınıflarında da çalışır; dil değişince yeniden okunur.
- Enum'lar (`Siralama`, `ListeSiralamasi`, `MekanKategorisi`) metni değil kaynak kimliğini tutar;
  `KatalogTuru.baslikMetni` ve `sinavUnvani()` gibi uzantılar `core:ui/AlanMetinleri.kt` içindedir.
- **Firestore'daki içerik çevrilmez**: mekan adları, açıklamalar, deneyim türü değerleri ("Otel", "Restorant"…)
  ve kullanıcı yazıları Türkçe kalır. Sorgular bu değerlerle yapıldığı için koleksiyon adları da Türkçedir.
- **Yönetici uygulaması yalnızca Türkçedir** (`resourceConfigurations += ['tr']`).
- Yeni metin eklerken iki dosyaya da ekleyin; `YerellestirmeTest` eksik anahtarı ya da farklı argüman
  sayısını yakalar. Robolectric testleri varsayılan olarak Türkçe çalışır (`robolectric.properties`);
  İngilizce için testte `@Config(qualifiers = "en")`.

## Yeni bir ekran eklemek

1. Ekran iki uygulamada da olacaksa ilgili `feature:*` modülüne, tek uygulamadaysa o uygulamanın
   `ui/<özellik>/` paketine koyun. Ortak model `core:domain`'e, ortak repository `core:data`'ya
   (bağlama: `CekirdekVeriModulu`), uygulamaya özel olanlar uygulamanın `RepositoryModule`'una gider.
2. `ui/<özellik>/` altında `@HiltViewModel` yazın: durum için `StateFlow`, tek seferlik işler için `olay()`.
3. Activity/Fragment'ı `@AndroidEntryPoint` yapın, ViewBinding ile şişirin, `topla` ile durumu ve olayları bağlayın.
4. Manifest'e ekleyin. Duman testleri (`TumEkranlarTest`, `YoneticiEkranDumanTesti`) yeni ekranı otomatik açar.
5. ViewModel için `core:testing`'deki sahte repository'lerle, ViewModel'in bulunduğu modülde bir
   birim testi yazın (`RehberViewModelTest`, `SosyalViewModelTest`, `YoneticiViewModelTest` örnektir).

## Testler

```bash
./gradlew testDebugUnitTest :core:domain:test
```

- `core:domain`: saf JVM testleri (Android'siz, çok hızlı).
- ViewModel testleri: her modül kendi ViewModel'lerini test eder (`feature:*`, `app`, `adminapp`);
  `core:testing`'deki `SahteOturumRepository`, `SahteKatalogRepository`, `SahteKonumSaglayici`…
  ve `AnaDispatcherKurali` kullanılır.
- Ekran duman testleri: iki uygulamanın manifest'indeki her ekran (ortak modüllerden gelenler dahil)
  açılır, butonlara basılır, kapatılır.
- Emülatörlü testler: Firebase emülatörü çalışmıyorsa atlanır (bkz. README).

## Neden Firebase (Spring Boot değil)?

Uygulama gerçek zamanlı akış, kimlik doğrulama, görsel depolama ve bildirimlere dayanıyor.
Firebase bunları sunucu yönetmeden sağlıyor. Repository katmanı sayesinde ileride bir REST
arka uca geçmek gerekirse yalnızca `FirebaseXRepository` sınıflarının yerine yenileri yazılır;
ViewModel ve ekranlar değişmez. Sunucu tarafı mantık (sayaçlar, bildirim gönderme, denetim)
gerektiğinde önce **Cloud Functions** eklenmesi önerilir.
