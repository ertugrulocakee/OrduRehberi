# Sosyal özellikler için Firestore kuralları

Beğeni, yorum, takip ve favori özellikleri aşağıdaki verileri kullanır:

| Yol | Ne tutar | Kim yazar |
|-----|----------|-----------|
| `Post/{postId}` → `begenenler[]`, `yorumSayisi`, `mekanAdi` | Beğenen kullanıcıların uid listesi, yorum sayacı, mekan adı | Giriş yapmış herkes (yalnızca `begenenler` ve `yorumSayisi` alanlarını) |
| `Post/{postId}/Yorumlar/{yorumId}` | Paylaşıma yapılan yorumlar | Yorumun sahibi |
| `Kullanicilar/{uid}` | `ad`, `resim`, `takipciler[]`, `takipEdilenler[]` | Profil sahibi; başkaları yalnızca `takipciler` alanını |
| `Kullanicilar/{uid}/Favoriler/{id}` | Kaydedilen mekanlar | Yalnızca sahibi |
| `OrdusporMaclari/{macId}` | Rakip, tarih, iç saha, lig, stat, skor | Yönetici uygulaması |
| `OrdusporMaclari/{macId}/Tahminler/{uid}` | Taraftar skor tahmini | Tahmin sahibi, maç başlamadan |
| `OrdusporTribun/{id}` | Taraftar Tribünü mesajları (+ `begenenler[]`) | Mesaj sahibi; herkes yalnızca `begenenler` |
| `{Koleksiyon}/{belge}/Degerlendirmeler/{uid}` | Yemek, türkü, hayvancılık, tarım, medya, spor, yetkili, sanayi, okul ve etkinlik içeriklerine 1–5 yıldız puan + yorum (`uid`, `ad`, `resim`, `metin` ≤ 500, `puan`, `tarih`, `icerikAdi`, `foto`, `faydali[]`) | Yalnızca sahibi, içerik başına bir tane; diğerleri yalnızca kendi `faydali` oyunu; sahibi ya da yönetici siler |
| `Hikayeler/{id}` | 24 saatlik hikâyeler (`uid`, `ad`, `resim`, `gorselUrl`, `metin` ≤ 150, `gorenler[]`, `tarih`) | Sahibi paylaşır ve siler; diğerleri yalnızca kendini `gorenler`e ekler |
| `Sikayetler/{id}` | Yorum şikâyetleri | Herkes kendi adına yazar; yalnızca yönetici okur ve siler |
| `Kullanicilar/{uid}/Bildirimler/{id}` | Beğeni, yorum, takip, faydalı bildirimleri | İşlemi yapan kendi adına yazar; alıcı okur, okundu işaretler, siler |
| `Orduspor/kulup` | Kulüp tarihçesi (`tarihce`) | Yönetici uygulaması |

> **Hazır dosya:** Projenin kökündeki [`firestore.rules`](../firestore.rules) iki uygulamanın kullandığı
> tüm koleksiyonları kapsar ve Firestore emülatöründe 33 + 21 + 32 + 15 (değerlendirme, şikâyet, bildirim, hikâye) senaryoyla test edilmiştir. Konsola bu dosyanın
> `firebase deploy --only firestore` ile yayınlanır. Yönetici artık e-postayla değil, token'daki
> `yonetici` özelliğiyle tanınır (bkz. [sunucu.md](sunucu.md)). Mekan belgelerindeki `puanSayisi` ve
> `puanToplami` alanlarını yalnızca sunucu yazar. Kurallar `functions/emulator-test` testleriyle de sınanır.
> Aşağıdaki parçalı anlatım yalnızca bilgi içindir.

Firestore konsolundaki kurallarınız şu an bu yazmalara izin vermiyorsa beğeni ve yorum
işlemleri "PERMISSION_DENIED" hatası verir. Aşağıdaki blokları **mevcut kurallarınızın
içine ekleyin** (dosyanın tamamını bununla değiştirmeyin; yönetici uygulamasının
kuralları korunmalıdır):

```
match /Post/{postId} {
  allow read: if request.auth != null;
  allow create: if request.auth != null && request.resource.data.uid == request.auth.uid;
  allow delete: if request.auth != null && resource.data.uid == request.auth.uid;
  // Sahibi her seyi, digerleri yalnizca begeni ve yorum sayacini guncelleyebilir.
  allow update: if request.auth != null && (
    resource.data.uid == request.auth.uid ||
    request.resource.data.diff(resource.data).affectedKeys().hasOnly(['begenenler', 'yorumSayisi'])
  );

  match /Yorumlar/{yorumId} {
    allow read: if request.auth != null;
    allow create: if request.auth != null && request.resource.data.uid == request.auth.uid;
    allow delete: if request.auth != null && resource.data.uid == request.auth.uid;
  }
}

match /Kullanicilar/{uid} {
  allow read: if request.auth != null;
  allow create, update: if request.auth != null && (
    request.auth.uid == uid ||
    request.resource.data.diff(resource == null ? {} : resource.data).affectedKeys().hasOnly(['takipciler'])
  );

  match /Favoriler/{favoriId} {
    allow read, write: if request.auth != null && request.auth.uid == uid;
  }
}

// --- Orduspor ---
// Mac ve kulup yazmalarini, yonetici hesaplarinizi tanimlayan mevcut kuralinizla sinirlayin
// (asagida ornek olarak isAdmin() kullanildi; projenizdeki karsiligiyla degistirin).
match /OrdusporMaclari/{macId} {
  allow read: if request.auth != null;
  allow write: if isAdmin();

  match /Tahminler/{uid} {
    allow read: if request.auth != null;
    allow write: if request.auth != null && request.auth.uid == uid
      && get(/databases/$(database)/documents/OrdusporMaclari/$(macId)).data.tarih > request.time;
  }
}

// "Tahmin Kralları" listesi tum tahminleri collection group sorgusuyla okur.
match /{yol=**}/Tahminler/{uid} {
  allow read: if request.auth != null;
}

match /OrdusporTribun/{mesajId} {
  allow read: if request.auth != null;
  allow create: if request.auth != null && request.resource.data.uid == request.auth.uid;
  allow delete: if request.auth != null && resource.data.uid == request.auth.uid;
  allow update: if request.auth != null
    && request.resource.data.diff(resource.data).affectedKeys().hasOnly(['begenenler']);
}

match /Orduspor/{belge} {
  allow read: if request.auth != null;
  allow write: if isAdmin();
}
```
