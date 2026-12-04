# Sosyal özellikler için Firestore kuralları

Beğeni, yorum, takip ve favori özellikleri aşağıdaki verileri kullanır:

| Yol | Ne tutar | Kim yazar |
|-----|----------|-----------|
| `Post/{postId}` → `begenenler[]`, `yorumSayisi`, `mekanAdi` | Beğenen kullanıcıların uid listesi, yorum sayacı, mekan adı | Giriş yapmış herkes (yalnızca `begenenler` ve `yorumSayisi` alanlarını) |
| `Post/{postId}/Yorumlar/{yorumId}` | Paylaşıma yapılan yorumlar | Yorumun sahibi |
| `Kullanicilar/{uid}` | `ad`, `resim`, `takipciler[]`, `takipEdilenler[]` | Profil sahibi; başkaları yalnızca `takipciler` alanını |
| `Kullanicilar/{uid}/Favoriler/{id}` | Kaydedilen mekanlar | Yalnızca sahibi |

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
```
