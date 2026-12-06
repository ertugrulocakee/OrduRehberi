#!/usr/bin/env python3
"""Firebase emulatorunu uygulama testleri icin ornek verilerle doldurur.

Kullanim:  firebase emulators:start --only firestore,auth --project demo-ordu
           python3 test-verisi/emulatoru_doldur.py
Her koleksiyona adi "Deneme" olan bir kayit eklenir (testler bu adla acar) ve bir
test kullanicisi olusturulur: test@ordu.dev / Test1234 (e-postasi dogrulanmis).
"""
import datetime, json, urllib.request

PROJE = "demo-ordu"
FS = f"http://127.0.0.1:8085/v1/projects/{PROJE}/databases/(default)/documents"
AUTH = "http://127.0.0.1:9099"
G = "https://ornek.ordu.dev/gorsel.jpg"   # erisilemeyen adres: hata yer tutucusu denenir


def deger(v):
    if isinstance(v, bool): return {"booleanValue": v}
    if isinstance(v, int): return {"integerValue": str(v)}
    if isinstance(v, float): return {"doubleValue": v}
    if isinstance(v, datetime.datetime): return {"timestampValue": v.strftime("%Y-%m-%dT%H:%M:%SZ")}
    if isinstance(v, list): return {"arrayValue": {"values": [deger(x) for x in v]}}
    return {"stringValue": str(v)}


def istek(url, veri=None, yontem="POST", basliklar=None):
    b = {"Content-Type": "application/json", "Authorization": "Bearer owner", **(basliklar or {})}
    r = urllib.request.Request(url, data=json.dumps(veri).encode() if veri is not None else None, method=yontem, headers=b)
    with urllib.request.urlopen(r) as y:
        return json.loads(y.read() or b"{}")


def belge(yol, alanlar):
    istek(f"{FS}/{yol}", {"fields": {k: deger(v) for k, v in alanlar.items()}}, "PATCH")


simdi = datetime.datetime.now(datetime.timezone.utc).replace(microsecond=0)
gun = datetime.timedelta(days=1)
konum = {"latitude": "40.9862", "longitude": "37.8797"}

# Emulatoru sifirla
istek(f"http://127.0.0.1:8085/emulator/v1/projects/{PROJE}/databases/(default)/documents", yontem="DELETE")
istek(f"{AUTH}/emulator/v1/projects/{PROJE}/accounts", yontem="DELETE")

# Test kullanicisi
k = istek(f"{AUTH}/identitytoolkit.googleapis.com/v1/accounts:signUp?key=test",
          {"email": "test@ordu.dev", "password": "Test1234", "displayName": "Test Gezgin", "returnSecureToken": True})
uid = k["localId"]
istek(f"{AUTH}/identitytoolkit.googleapis.com/v1/projects/{PROJE}/accounts:update",
      {"localId": uid, "emailVerified": True})

belge("Yemekler/deneme", {"yemekadi": "Deneme", "yemekgorseli": G, "yemekturu": "Çorba",
      "yemekmalzemesi": "Karalahana, mısır unu, fasulye", "yemektarifi": "Fasulyeler ıslatılır, lahana haşlanır."})
belge("Yemekler/ikinci", {"yemekadi": "Fındıklı Kurabiye", "yemekgorseli": "", "yemekturu": "Tatlı"})
belge("Muzik/deneme", {"muzikadi": "Deneme", "muzikturu": "Türkü", "muzikseslendiren": "Yöre sanatçısı",
      "muzikdosyasi": "https://ornek.ordu.dev/turku.mp3"})
belge("Hayvanlar/deneme", {"hayvanturu": "Deneme", "hayvangorseli": G, "hayvanbakimi": "Arıcılık yaylalarda yapılır."})
belge("TarimUrunleri/deneme", {"tarimurunuturu": "Deneme", "tarimurunugorseli": "", "tarimurunubakimi": "Fındık ağustosta toplanır."})
belge("Medyalar/deneme", {"medyaadi": "Deneme", "medyagorseli": G, "medyaturu": "Radyo", "medyafrekans": "95.4",
      "medyaaciklama": "Yerel radyo", "medyaweb": "https://ornek.ordu.dev"})
belge("Spor/deneme", {"sporadi": "Deneme", "sporgorseli": G, "sporturu": "Futbol", "sporAlani": "19 Eylül Stadı",
      "sporAciklama": "Ordu'nun köklü kulübü."})
belge("Yetkililer/deneme", {"yetkiliadi": "Deneme", "yetkiligorseli": "", "yetkiliuniversite": "Ordu Üniversitesi",
      "yetkilibolum": "Hukuk", "yetkilimemleket": "Ordu", "yetkilimakam": "Vali", "yetkilidogumtarihi": "1970",
      "yetkiligorevbaslangic": "2020", "yetkiliaciklama": "Açıklama"})
belge("SanayiFirmalari/deneme", {"sanayiad": "Deneme", "sanayigorsel": G, "sanayialani": "Fındık işleme",
      "sanayiaciklama": "Fındık fabrikası", "sanayitelefon": "04520000000", "sanayiWeb": "https://ornek.ordu.dev", **konum})
belge("Okullar/deneme", {"okulad": "Deneme", "okulgorsel": G, "okulseviyesi": "Lise", "okulturu": "Devlet",
      "okulaciklama": "Açıklama", "okultelefon": "04520000000", "okulweb": "https://ornek.ordu.dev", **konum})
belge("KulturSanatEtkinlikleri/deneme", {"etkinlikad": "Deneme", "etkinlikgorsel": G, "etkinlikalani": "Kültür Merkezi",
      "etkinlikbaslangic": "01.07.2026", "etkinlikbitis": "05.07.2026", "etkinlikaciklama": "Fındık festivali", **konum})
belge("Ulasim/N06fB0gksEIAZuEPSf8d", {"ulasimyazisi": "Ordu-Giresun Havalimanı ile ulaşılır.", "ulasimgorseli": ""})
belge("Oteller/deneme", {"otelAdi": "Deneme", "otelGorseli": G, "otelYildizSayisi": "4", "otelAciklama": "Deniz manzaralı",
      "otelTelefon": "04520000000", "otelWeb": "https://ornek.ordu.dev", "otelhavuz": "Var", "otelspamasaj": "Var",
      "otelsporsalonu": "Var", "otelsauna": "Yok", "otelwifi": "Var", "otelcamasirhane": "Var", "otelrestorant": "Var",
      "otelbar": "Var", "otelacikbufekahvalti": "Var", "otelpark": "Var", "oteltoplantiodasi": "Var",
      "otelcocuk": "Uygun", "otelevcilhayvan": "Uygun değil", **konum})
belge("Oteller/deneme/OtelYorumlari/y1", {"otelYorumu": "Çok temiz", "otelPuan": "4.5", "yorumuYapanKullanici": "Ayşe",
      "kullaniciUid": "baska", "tarih": simdi})
belge("Restorantlar/deneme", {"restorantAdi": "Deneme", "restorantGorseli": "", "restorantTipi": "Balık", "menuGorseli": G,
      "restorantTelefonu": "04520000000", "ortalamaTutar": "300 TL", "icmekan": "Var", "dismekan": "Var",
      "yerindeservis": "Var", "paketservis": "Var", "gelal": "Var", "sigaraalani": "Yok", "cocukalani": "Var", "wifi": "Var",
      "pazartesi": "09-22", "sali": "09-22", "carsamba": "09-22", "persembe": "09-22", "cuma": "09-23",
      "cumartesi": "09-23", "pazar": "10-22", **konum})
belge("Restorantlar/deneme/RestorantYorumlari/y1", {"restorantYorumu": "Hamsi harika", "restorantPuan": "5.0",
      "yorumuYapanKullanici": "Test Gezgin", "kullaniciUid": uid, "tarih": simdi})
belge("GeziMekanlari/deneme", {"mekanAd": "Deneme", "mekanGorseli": G, "mekanTipi": "Seyir tepesi",
      "mekanAciklama": "Teleferikle çıkılır", **konum})
belge("GeziMekanlari/deneme/MekanYorumlari/y1", {"mekanYorumu": "Manzara muhteşem", "mekanPuan": "4.0",
      "yorumuYapanKullanici": "Ali", "kullaniciUid": "baska", "tarih": simdi})
belge("Stations/deneme", {"stationad": "Deneme", "gorselstation": "", "istasyonTipi": "Otogar", "stationkapasite": "500",
      "faaliyettarihi": "2010", "istasyonTelefonu": "04520000000", "istasyonWeb": "https://ornek.ordu.dev", **konum})
test = {"soru" + s: f"{s}. soru?" for s in "Bir Iki Uc Dort Bes Alti Yedi Sekiz Dokuz On".split()}
for s in "Bir Iki Uc Dort Bes Alti Yedi Sekiz Dokuz On".split():
    for h in "ABCD": test[f"soru{s}{h}"] = f"Şık {h}"
    test[f"cevap{s}"] = "Şık A"
belge("Test/QnMBGnHiEiRpmFErYsho", test)
belge("Post/p1", {"uid": uid, "kullaniciadi": "Test Gezgin", "kullaniciresmi": "", "gorselurl": G,
      "yorum": "Boztepe'de gün batımı", "puan": "4.5", "onaykutusu": "Tekrar yaşamak isterim",
      "deneyimTuru": "Gezi Kitabı", "mekanAdi": "Boztepe", "tarih": simdi, "begenenler": [], "yorumSayisi": 1})
belge("Post/p1/Yorumlar/c1", {"uid": "baska", "kullaniciAdi": "Ali", "kullaniciResmi": "", "metin": "Harika!", "tarih": simdi})
belge(f"Kullanicilar/{uid}", {"ad": "Test Gezgin", "resim": "", "takipEdilenler": [], "takipciler": []})
belge("OrdusporMaclari/m1", {"rakip": "Örnek Spor", "tarih": simdi + 3 * gun, "icSaha": True, "lig": "TFF 3. Lig",
      "stat": "19 Eylül Stadı"})
belge("OrdusporMaclari/m0", {"rakip": "Deneme FK", "tarih": simdi - 4 * gun, "icSaha": False, "lig": "TFF 3. Lig",
      "stat": "", "ordusporGol": 2, "rakipGol": 1})
belge("OrdusporMaclari/m0/Tahminler/" + uid, {"uid": uid, "ad": "Test Gezgin", "ordusporGol": 2, "rakipGol": 1, "tarih": simdi - 5 * gun})
belge("OrdusporTribun/t1", {"uid": "baska", "ad": "Ali", "resim": "", "metin": "Haydi Orduspor!", "tarih": simdi, "begenenler": []})
belge("Orduspor/kulup", {"tarihce": "Test tarihçesi."})
# Yorum ve puanlar: Yemekler/deneme'de "Tum yorumlari gor" gorunsun diye 4 yorum
for i, (ad, puan, metin) in enumerate([("Ayşe", 5, "Annemin yaptığı gibi, mısır ekmeğiyle harika."),
                                       ("Mehmet", 4, "Lezzetli ama biraz tuzluydu."),
                                       ("Zeynep", 5, "Ordu'ya gelen mutlaka denemeli!"),
                                       ("Can", 3, "Fena değil.")]):
    belge(f"Yemekler/deneme/Degerlendirmeler/u{i}", {"uid": f"u{i}", "ad": ad, "resim": "", "metin": metin,
          "puan": puan, "tarih": simdi - (i + 1) * gun, "icerikAdi": "Deneme", "faydali": ["u9"] * (i == 0) + [uid] * (i == 1),
          "foto": G if i == 2 else ""})
belge("Okullar/deneme/Degerlendirmeler/u9", {"uid": "u9", "ad": "Veli", "resim": "", "metin": "Öğretmenler ilgili.",
      "puan": 4, "tarih": simdi - gun, "icerikAdi": "Deneme"})
# Test kullanicisinin kendi degerlendirmesi (Yorumlarim / profil) ve ona gelen bildirimler
belge(f"Muzik/deneme/Degerlendirmeler/{uid}", {"uid": uid, "ad": "Test Gezgin", "resim": "", "metin": "Dinledikçe içim açılıyor.",
      "puan": 5, "tarih": simdi - 2 * gun, "icerikAdi": "Deneme", "faydali": ["u1", "u2"]})
belge("Sikayetler/s1", {"koleksiyon": "Yemekler", "belgeId": "deneme", "yorumUid": "u3", "yorumAd": "Can",
      "yorumMetni": "Fena değil.", "icerikAdi": "Deneme", "sebep": "Reklam veya spam", "sikayetEden": uid, "tarih": simdi})
for i, (tur, ad, metin, hedef) in enumerate([("begeni", "Ali", "", "p1"), ("yorum", "Ali", "Harika!", "p1"),
                                              ("takip", "Zeynep", "", "u2"), ("faydali", "Mehmet", "Deneme", "Muzik/deneme")]):
    belge(f"Kullanicilar/{uid}/Bildirimler/n{i}", {"tur": tur, "kimden": "u1", "ad": ad, "resim": "", "metin": metin,
          "hedef": hedef, "okundu": i == 0, "tarih": simdi - i * gun})
# Etiketli gonderiler (Kesfet izgarasi, gundem) ve hikayeler
for i, (ad, metin) in enumerate([("Ayşe", "Hasat zamanı! #fındık #ordu"), ("Mehmet", "Yaylada sabah #yayla #ordu"),
                                 ("Zeynep", "Pancar çorbası #lezzet #fındık")]):
    belge(f"Post/e{i}", {"uid": f"u{i}", "kullaniciadi": ad, "kullaniciresmi": "", "gorselurl": G, "yorum": metin,
          "puan": "5", "onaykutusu": "", "deneyimTuru": "Gezi Kitabı", "mekanAdi": "", "tarih": simdi - (i + 1) * gun,
          "begenenler": ["u1"] * i, "yorumSayisi": 0})
saat = datetime.timedelta(hours=1)
for i, (sahip, ad, gorenler) in enumerate([("u1", "Ali", []), ("u1", "Ali", []), ("u2", "Zeynep", [uid]),
                                           (uid, "Test Gezgin", ["u1"]), ("u3", "Can", [])]):
    belge(f"Hikayeler/h{i}", {"uid": sahip, "ad": ad, "resim": "", "gorselUrl": G, "metin": "Boztepe'den selam" if i == 0 else "",
          "gorenler": gorenler, "tarih": simdi - (5 - i) * saat})
belge("Hikayeler/eski", {"uid": "u4", "ad": "Eski", "resim": "", "gorselUrl": G, "metin": "", "gorenler": [],
      "tarih": simdi - 30 * saat})
print("Emulator dolduruldu, test kullanicisi uid:", uid)
