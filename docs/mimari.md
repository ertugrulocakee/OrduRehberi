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

## Paketler

| Paket | İçerik |
|---|---|
| `domain/` | Saf Kotlin: modeller (`domain/model`), hesaplamalar, arama, doğrulama kuralları (`IcerikSablonlari`, `Hesaplamalar`, `Etiketler`…). Android ve Firebase import edilmez; JVM'de hızlıca test edilir. |
| `data/repository/` | `XRepository` arayüzü + `FirebaseXRepository` uygulaması aynı dosyada. |
| `data/firebase/` | Firestore anlık dinlemelerini `Flow`'a çeviren yardımcılar (`FirestoreAkislari`). |
| `data/medya/` | Storage'a görsel/dosya yükleme (`GorselDeposu`). |
| `di/` | Hilt modülleri: `FirebaseModule` (Auth, Firestore, Storage tekilleri), `RepositoryModule` (`@Binds` ile arayüz → uygulama). |
| `ui/<özellik>/` | Özellik başına paket: ekran, ViewModel'i ve adapter'ı yan yana (`ui/akis`, `ui/katalog`, `ui/hesap`…). |
| `ui/ortak/` | Ortak taban sınıflar ve uzantılar (aşağıda). |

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

## Yeni bir ekran eklemek

1. Gerekirse `domain/model`'e modeli, `data/repository`'ye arayüz + Firebase uygulamasını ekleyin
   ve `RepositoryModule`'da `@Binds` ile bağlayın.
2. `ui/<özellik>/` altında `@HiltViewModel` yazın: durum için `StateFlow`, tek seferlik işler için `olay()`.
3. Activity/Fragment'ı `@AndroidEntryPoint` yapın, ViewBinding ile şişirin, `topla` ile durumu ve olayları bağlayın.
4. Manifest'e ekleyin. Duman testleri (`TumEkranlarTest`, `YoneticiEkranDumanTesti`) yeni ekranı otomatik açar.
5. ViewModel için sahte repository ile bir birim testi yazın (`HesapViewModelTest`, `YoneticiViewModelTest` örnektir).

## Testler

```bash
./gradlew :app:testDebugUnitTest :adminapp:testDebugUnitTest
```

- `domain` testleri: saf JVM.
- ViewModel testleri: Robolectric + sahte repository.
- Ekran duman testleri: manifest'teki her ekran açılır, butonlara basılır, kapatılır.
- Emülatörlü testler: Firebase emülatörü çalışmıyorsa atlanır (bkz. README).

## Neden Firebase (Spring Boot değil)?

Uygulama gerçek zamanlı akış, kimlik doğrulama, görsel depolama ve bildirimlere dayanıyor.
Firebase bunları sunucu yönetmeden sağlıyor. Repository katmanı sayesinde ileride bir REST
arka uca geçmek gerekirse yalnızca `FirebaseXRepository` sınıflarının yerine yenileri yazılır;
ViewModel ve ekranlar değişmez. Sunucu tarafı mantık (sayaçlar, bildirim gönderme, denetim)
gerektiğinde önce **Cloud Functions** eklenmesi önerilir.
