"""
Yonetici uygulamasinin "Ornek Verileri Yukle" ozelligi icin varliklari uretir:
  adminapp/src/main/assets/ornek/veri.json   -> yuklenecek tum kayitlar
  adminapp/src/main/assets/ornek/*.jpg       -> kapak, hikaye ve profil gorselleri (uretilmis cizimler)
  adminapp/src/main/assets/ornek/ezgi.wav    -> turku kayitlari icin kisa ornek ezgi (sentez)
Gercek yerler genel bilgilerle; isletme, medya, yetkili gibi kayitlar kurgusaldir ve "(örnek)" etiketlidir.
Calistirma: python3 -I test-verisi/ornek_veri_uret.py
"""
import json, math, os, random, struct, wave
from PIL import Image, ImageDraw, ImageFilter, ImageFont

KOK = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "adminapp", "src", "main", "assets", "ornek")
os.makedirs(KOK, exist_ok=True)
for f in os.listdir(KOK):
    os.remove(os.path.join(KOK, f))

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
FONT_INCE = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
random.seed(7)

RENK = {
    "Yöresel lezzet": ("#6D3F1A", "#C98A4B"), "Türkü": ("#4A0072", "#9C4DCC"), "Hayvancılık": ("#1B5E20", "#7CB342"),
    "Tarım": ("#2E7D32", "#9CCC65"), "Medya": ("#0D47A1", "#42A5F5"), "Spor": ("#006064", "#26C6DA"),
    "Yönetim": ("#263238", "#78909C"), "Sanayi": ("#7A5600", "#F9A825"), "Eğitim": ("#004D40", "#4DB6AC"),
    "Etkinlik": ("#8E1B16", "#EF6C00"), "Gezi": ("#006064", "#660099"), "Otel": ("#311B92", "#7E57C2"),
    "Restoran": ("#8D2B0B", "#FF8A65"), "Ulaşım": ("#1A237E", "#5C6BC0"), "Hikâye": ("#660099", "#F9A825"),
}


def hex2(c):
    c = c.lstrip("#")
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))


def gorsel(ad, baslik, etiket, w=1200, h=900, alt="Ordu Rehberi · örnek görsel"):
    a, b = (hex2(x) for x in RENK[etiket])
    img = Image.new("RGB", (w, h))
    px = img.load()
    for y in range(h):
        for x in range(0, w):
            t = (x / w * 0.6 + y / h * 0.4)
            px[x, y] = tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))
    kat = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    d = ImageDraw.Draw(kat)
    for _ in range(7):  # yumusak isik halkalari
        r = random.randint(int(w * .08), int(w * .32))
        cx, cy = random.randint(0, w), random.randint(0, int(h * .7))
        d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=(255, 255, 255, random.randint(14, 34)))
    for k, (gen, faz, alfa) in enumerate([(h * .035, 0, 60), (h * .03, 1.7, 90)]):  # Karadeniz dalgalari
        taban = h * (.80 + k * .06)
        nokta = [(x, taban + gen * math.sin(x / w * math.pi * 3 + faz)) for x in range(0, w + 10, 10)]
        d.polygon(nokta + [(w, h), (0, h)], fill=(255, 255, 255, alfa))
    kat = kat.filter(ImageFilter.GaussianBlur(2))
    img = Image.alpha_composite(img.convert("RGBA"), kat)
    img = img.convert("RGB")
    d = ImageDraw.Draw(img, "RGBA")
    # Listeler kare, detaylar genis kirpar: yazilar ortadaki guvenli alanda ve ortali durur.
    kenar = min(w, h)
    olcek = kenar / 900 if w >= h else w / 720
    gw = min(kenar * 0.84, w * 0.86)                      # yazi genisligi
    cx = w / 2
    f_et = ImageFont.truetype(FONT, int(30 * olcek))
    tw = d.textlength(etiket.upper(), font=f_et)
    boyut = int(96 * olcek)
    while True:
        f = ImageFont.truetype(FONT, boyut)
        satirlar, satir = [], ""
        for kelime in baslik.split():
            dene = (satir + " " + kelime).strip()
            if d.textlength(dene, font=f) > gw and satir:
                satirlar.append(satir); satir = kelime
            else:
                satir = dene
        satirlar.append(satir)
        if len(satirlar) <= 3 and all(d.textlength(s, font=f) <= gw for s in satirlar) or boyut < 30:
            break
        boyut -= 6
    yuk = boyut * 1.18
    f_alt = ImageFont.truetype(FONT_INCE, int(26 * olcek))
    blok = 58 * olcek + 26 * olcek + yuk * len(satirlar) + 14 * olcek + 30 * olcek
    y = h / 2 - blok / 2
    d.rounded_rectangle((cx - tw / 2 - 22 * olcek, y, cx + tw / 2 + 22 * olcek, y + 58 * olcek), radius=29 * olcek, fill=(255, 255, 255, 70))
    d.text((cx, y + 29 * olcek), etiket.upper(), font=f_et, fill="white", anchor="mm")
    y += 58 * olcek + 26 * olcek
    for s_ in satirlar:
        d.text((cx + 3, y + 3), s_, font=f, fill=(0, 0, 0, 80), anchor="ma")
        d.text((cx, y), s_, font=f, fill="white", anchor="ma")
        y += yuk
    d.text((cx, y + 14 * olcek), alt, font=f_alt, fill=(255, 255, 255, 220), anchor="ma")
    img.convert("RGB").save(os.path.join(KOK, ad), quality=80, optimize=True)
    return ad


def avatar(ad, harf, renk):
    w = 400
    img = Image.new("RGB", (w, w), hex2(renk))
    img = img.convert("RGB")
    d = ImageDraw.Draw(img, "RGBA")
    d.ellipse((-80, 220, 260, 560), fill=tuple(min(255, c + 40) for c in hex2(renk)))
    f = ImageFont.truetype(FONT, 190)
    tw = d.textlength(harf, font=f)
    d.text(((w - tw) / 2, 85), harf, font=f, fill="white")
    img.save(os.path.join(KOK, ad), quality=85)
    return ad


def ezgi():
    """Karadeniz ezgilerini andiran hizli pentatonik bir motif (kemence benzeri tini), ~24 sn."""
    hz, sure = 22050, 0.16
    notalar = [0, 2, 3, 5, 7, 5, 3, 2, 0, 3, 5, 7, 8, 7, 5, 3, 2, 3, 5, 3, 2, 0, -2, 0]
    taban = 392.0
    veri = []
    for tekrar in range(6):
        for n in notalar:
            f = taban * 2 ** ((n + (2 if tekrar % 3 == 2 else 0)) / 12)
            adet = int(hz * sure)
            for i in range(adet):
                t = i / hz
                zarf = min(1, i / 300) * (1 - i / adet) ** 0.3
                vib = 1 + 0.004 * math.sin(2 * math.pi * 6 * t)
                s = sum(math.sin(2 * math.pi * f * k * vib * t) / k ** 1.3 for k in range(1, 6))
                veri.append(int(9000 * zarf * s / 2))
    with wave.open(os.path.join(KOK, "ezgi.wav"), "wb") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(hz)
        w.writeframes(b"".join(struct.pack("<h", max(-32767, min(32767, v))) for v in veri))
    return "ezgi.wav"


ORDU = ("40.9862", "37.8797")
def konum(lat, lon): return {"latitude": lat, "longitude": lon}

katalog = []
def ekle(koleksiyon, kimlik, ad_alani, etiket, alanlar, gorsel_alani, ek_gorseller=None):
    ad = alanlar[ad_alani]
    kapak = gorsel(f"{kimlik}.jpg", ad, etiket)
    g = {gorsel_alani: kapak}
    for alan, (baslik, et) in (ek_gorseller or {}).items():
        g[alan] = gorsel(f"{kimlik}_{alan}.jpg", baslik, et)
    katalog.append({"koleksiyon": koleksiyon, "id": kimlik, "adAlani": ad_alani, "alanlar": alanlar, "gorseller": g})

# ---------------------------------------------------------------- yemekler
for k, ad, tur, malz, tarif in [
    ("ornek_pancar", "Karalahana (Pancar) Çorbası", "Çorba", "Karalahana, kuru fasulye, mısır unu, soğan, tereyağı, tuz, pul biber",
     "Fasulyeler bir gece önceden ıslatılıp haşlanır. İnce kıyılan karalahana soğanla kavrulur ve fasulyeyle birleştirilir. Mısır unu azar azar eklenerek kıvam verilir; tereyağlı pul biberle servis edilir."),
    ("ornek_misir_ekmegi", "Mısır Ekmeği", "Ekmek", "Mısır unu, ılık su, tuz, tereyağı",
     "Mısır unu tuz ve ılık suyla yoğrulur, yağlanmış tepsiye yayılır. Önceden ısıtılmış fırında üzeri kızarana dek pişirilir; çorbaların vazgeçilmez eşlikçisidir."),
    ("ornek_kuymak", "Kuymak", "Kahvaltılık", "Mısır unu, tereyağı, taze peynir, su, tuz",
     "Tereyağı tavada eritilir, mısır unu kokusu çıkana kadar kavrulur. Su eklenip karıştırılır, peynir ilave edilir ve peynir uzayıp yağı üste çıkana kadar pişirilir."),
    ("ornek_hamsili_pilav", "Hamsili Pilav", "Ana yemek", "Hamsi, pirinç, soğan, kuş üzümü, dolmalık fıstık, karabiber, tereyağı",
     "Pirinç iç pilav gibi hazırlanır. Ayıklanan hamsiler tepsiye dizilir, pilav üzerine yayılır ve yine hamsiyle kapatılır. Fırında hamsiler kızarana kadar pişirilir."),
    ("ornek_findikli_kurabiye", "Fındıklı Kurabiye", "Tatlı", "Kavrulmuş Ordu fındığı, un, tereyağı, toz şeker, yumurta, kabartma tozu",
     "Tereyağı ve şeker çırpılır, yumurta eklenir. Un, kabartma tozu ve iri çekilmiş fındık katılarak yoğrulur. Ceviz büyüklüğünde şekil verilip 170 °C fırında 15 dakika pişirilir."),
    ("ornek_pepecura", "Pepeçura", "Tatlı", "Üzüm suyu veya pekmez, mısır unu (ya da un), şeker, ceviz",
     "Üzüm suyu kaynatılır, suyla açılan unla koyulaşana kadar karıştırılarak pişirilir. Kaselere paylaştırılıp soğutulur ve üzerine ceviz serpilir."),
    ("ornek_tursu_kavurmasi", "Fasulye Turşusu Kavurması", "Ana yemek", "Fasulye turşusu, soğan, tereyağı, kırmızı biber",
     "Turşu süzülür, tuzu fazlaysa yıkanır. Tereyağında soğanla birlikte suyunu çekene kadar kavrulur; mısır ekmeğiyle sıcak servis edilir."),
]:
    ekle("Yemekler", k, "yemekadi", "Yöresel lezzet",
         {"yemekadi": ad, "yemekturu": tur, "yemekmalzemesi": malz, "yemektarifi": tarif}, "yemekgorseli")

# ---------------------------------------------------------------- turkuler (ornek ezgi)
for k, ad, tur in [("ornek_findik_havasi", "Fındık Toplama Havası (örnek)", "Horon havası"),
                   ("ornek_yayla_yollari", "Yayla Yolları (örnek)", "Türkü"),
                   ("ornek_boztepe_turkusu", "Boztepe'den Bakınca (örnek)", "Türkü")]:
    katalog.append({"koleksiyon": "Muzik", "id": k, "adAlani": "muzikadi",
                    "alanlar": {"muzikadi": ad, "muzikturu": tur, "muzikseslendiren": "Örnek kayıt — sentez ezgi"},
                    "gorseller": {}, "ses": {"muzikdosyasi": "ezgi.wav"}})

# ---------------------------------------------------------------- hayvancilik / tarim
for k, ad, metin in [
    ("ornek_aricilik", "Arıcılık", "Yayla çiçeklerinden üretilen bal yörenin önemli ürünlerindendir. Kovanlar yazın yüksek yaylalara taşınır; kışın ise daha ılık alçak kesimlerde korunur."),
    ("ornek_buyukbas", "Büyükbaş Hayvancılık", "Yaz aylarında yaylalara çıkan sürüler, otlakların zengin bitki örtüsünden yararlanır. Süt ve süt ürünleri, özellikle tereyağı ve peynir, yöre mutfağının temelidir."),
    ("ornek_alabalik", "Alabalık Yetiştiriciliği", "Soğuk ve temiz akarsular alabalık yetiştiriciliğine uygundur. Havuzlarda büyütülen balıklar yerel restoranlarda taze olarak sunulur."),
]:
    ekle("Hayvanlar", k, "hayvanturu", "Hayvancılık", {"hayvanturu": ad, "hayvanbakimi": metin}, "hayvangorseli")
for k, ad, metin in [
    ("ornek_findik", "Fındık", "Ordu, Türkiye'nin en çok fındık üreten illerinden biridir. Hasat genellikle ağustos ayında yapılır; toplanan fındıklar harmanda güneşte kurutulduktan sonra patozdan geçirilir."),
    ("ornek_kivi", "Kivi", "Ilıman ve nemli iklim kivi yetiştiriciliğine elverişlidir. Asma gibi telle desteklenen bitkilerden hasat sonbaharın sonunda yapılır."),
    ("ornek_misir", "Mısır", "Yöresel mutfağın vazgeçilmezi mısır unu, bahçelerde yetiştirilen mısırdan elde edilir. Koçanlar kurutulup taş değirmenlerde öğütülür."),
]:
    ekle("TarimUrunleri", k, "tarimurunuturu", "Tarım", {"tarimurunuturu": ad, "tarimurunubakimi": metin}, "tarimurunugorseli")

# ---------------------------------------------------------------- medya (kurgusal)
for k, ad, tur, frek, ack in [
    ("ornek_findik_fm", "Fındık FM (örnek)", "Radyo", "98.0", "Türkü ve yerel haber yayını yapan örnek bir radyo kanalı."),
    ("ornek_ordu_haber", "Ordu Haber Gazetesi (örnek)", "Gazete", "-", "Şehir gündemini takip eden örnek bir yerel gazete."),
    ("ornek_karadeniz_tv", "Karadeniz TV (örnek)", "Televizyon", "-", "Yöresel programlar yayınlayan örnek bir televizyon kanalı."),
]:
    ekle("Medyalar", k, "medyaadi", "Medya", {"medyaadi": ad, "medyaturu": tur, "medyafrekans": frek, "medyaaciklama": ack, "medyaweb": ""}, "medyagorseli")

# ---------------------------------------------------------------- spor
for k, ad, tur, alan, ack in [
    ("ornek_orduspor", "Orduspor", "Futbol", "Ordu merkez", "Ordu'nun köklü futbol kulübü; mor-beyaz renkleriyle bilinir."),
    ("ornek_yelken", "Ordu Yelken Kulübü (örnek)", "Yelken", "Ordu sahili", "Yaz aylarında gençlere yelken eğitimi veren örnek bir kulüp."),
    ("ornek_yamac_parasutu", "Boztepe Yamaç Paraşütü (örnek)", "Yamaç paraşütü", "Boztepe", "Boztepe'den şehir ve deniz manzarasıyla tandem uçuşlar yapan örnek bir kulüp."),
]:
    ekle("Spor", k, "sporadi", "Spor", {"sporadi": ad, "sporturu": tur, "sporAlani": alan, "sporAciklama": ack}, "sporgorseli")

# ---------------------------------------------------------------- yonetim (temsili, gercek kisi degil)
for k, ad, makam in [("ornek_vali", "Örnek Vali (temsilî)", "Vali"), ("ornek_baskan", "Örnek Belediye Başkanı (temsilî)", "Büyükşehir Belediye Başkanı")]:
    ekle("Yetkililer", k, "yetkiliadi", "Yönetim",
         {"yetkiliadi": ad, "yetkiliuniversite": "Örnek Üniversite", "yetkilibolum": "Kamu Yönetimi", "yetkilimemleket": "Ordu",
          "yetkilimakam": makam, "yetkilidogumtarihi": "—", "yetkiligorevbaslangic": "—",
          "yetkiliaciklama": "Bu kayıt uygulamayı tanıtmak için eklenmiş temsilî bir örnektir; gerçek bir kişiyi göstermez."}, "yetkiligorseli")

# ---------------------------------------------------------------- sanayi (kurgusal)
for k, ad, alan, ack, lat, lon in [
    ("ornek_findik_tesisi", "Örnek Fındık İşleme Tesisi", "Fındık kırma ve kavurma", "Fındığı kırıp kavuran, ezme ve un olarak paketleyen örnek bir tesis.", "40.9950", "37.8400"),
    ("ornek_kivi_paket", "Örnek Kivi Paketleme", "Meyve paketleme", "Yöre üreticisinden aldığı kiviyi soğuk hava deposunda saklayıp paketleyen örnek bir firma.", "41.0010", "37.7900"),
]:
    ekle("SanayiFirmalari", k, "sanayiad", "Sanayi",
         {"sanayiad": ad, "sanayialani": alan, "sanayiaciklama": ack, "sanayitelefon": "", "sanayiWeb": "", **konum(lat, lon)}, "sanayigorsel")

# ---------------------------------------------------------------- okullar
for k, ad, sev, tur, ack, lat, lon in [
    ("ornek_ordu_uni", "Ordu Üniversitesi", "Üniversite", "Devlet", "2006 yılında kurulan, şehrin devlet üniversitesi.", "40.9990", "37.8670"),
    ("ornek_anadolu_lisesi", "Örnek Anadolu Lisesi", "Lise", "Devlet", "Uygulamayı tanıtmak için eklenmiş örnek bir okul kaydı.", "40.9840", "37.8820"),
    ("ornek_ilkokul", "Örnek Fındıklı İlkokulu", "İlkokul", "Devlet", "Uygulamayı tanıtmak için eklenmiş örnek bir okul kaydı.", "40.9810", "37.8900"),
]:
    ekle("Okullar", k, "okulad", "Eğitim",
         {"okulad": ad, "okulseviyesi": sev, "okulturu": tur, "okulaciklama": ack, "okultelefon": "", "okulweb": "", **konum(lat, lon)}, "okulgorsel")

# ---------------------------------------------------------------- etkinlikler
for k, ad, alan, bas, bit, ack in [
    ("ornek_findik_festivali", "Fındık Festivali (örnek)", "Şehir merkezi", "20.08.2027", "23.08.2027", "Hasat sonrası konserler, horon gösterileri ve fındık ürünleri pazarıyla örnek bir festival."),
    ("ornek_yayla_senligi", "Yayla Şenliği (örnek)", "Çambaşı Yaylası", "10.07.2027", "11.07.2027", "Kemençe, horon ve yöresel yemeklerle yayla buluşması (örnek tarih)."),
    ("ornek_kemence_gecesi", "Kemençe ve Horon Gecesi (örnek)", "Taşbaşı Kültür Merkezi", "15.01.2027", "15.01.2027", "Yöre müzisyenleriyle kemençe dinletisi ve horon gösterisi (örnek tarih)."),
]:
    ekle("KulturSanatEtkinlikleri", k, "etkinlikad", "Etkinlik",
         {"etkinlikad": ad, "etkinlikalani": alan, "etkinlikbaslangic": bas, "etkinlikbitis": bit, "etkinlikaciklama": ack, **konum(*ORDU)}, "etkinlikgorsel")

# ---------------------------------------------------------------- gezilecek yerler (konumlar yaklasik)
for k, ad, tip, ack, lat, lon in [
    ("ornek_boztepe", "Boztepe", "Seyir tepesi", "Şehir merkezinden teleferikle çıkılan, Ordu ve Karadeniz manzarasıyla ünlü seyir tepesi. Gün batımında ayrı güzeldir.", "40.9785", "37.8690"),
    ("ornek_yason", "Yason Burnu", "Burun / tarihi yer", "Perşembe ilçesinde, deniz feneri ve küçük tarihi kilisesiyle bilinen burun.", "41.1080", "37.6930"),
    ("ornek_cambasi", "Çambaşı Yaylası", "Yayla", "Kabadüz ilçesinde, kayak merkezi ve yayla göletiyle bilinen yüksek yayla.", "40.7950", "37.9300"),
    ("ornek_ulugol", "Ulugöl", "Göl", "Gölköy ilçesinde, ormanlarla çevrili sakin bir krater gölü.", "40.6600", "37.6200"),
    ("ornek_tasbasi", "Taşbaşı Kültür Merkezi", "Tarihi yapı", "Şehir merkezinde, 19. yüzyıldan kalma kilise binası; bugün kültür merkezi olarak kullanılıyor.", "40.9853", "37.8752"),
]:
    ekle("GeziMekanlari", k, "mekanAd", "Gezi", {"mekanAd": ad, "mekanTipi": tip, "mekanAciklama": ack, **konum(lat, lon)}, "mekanGorseli")

# ---------------------------------------------------------------- oteller (kurgusal)
def otel(k, ad, yildiz, ack, ozellik):
    alanlar = {"otelAdi": ad, "otelYildizSayisi": yildiz, "otelAciklama": ack, "otelTelefon": "", "otelWeb": "", **konum(*ORDU)}
    for alan in ["otelhavuz", "otelspamasaj", "otelsporsalonu", "otelsauna", "otelwifi", "otelcamasirhane", "otelrestorant",
                 "otelbar", "otelacikbufekahvalti", "otelpark", "oteltoplantiodasi"]:
        alanlar[alan] = "Var" if alan in ozellik else "Yok"
    alanlar["otelcocuk"] = "Uygun"; alanlar["otelevcilhayvan"] = "Uygun değil"
    ekle("Oteller", k, "otelAdi", "Otel", alanlar, "otelGorseli")
otel("ornek_otel_manzara", "Boztepe Manzara Otel (örnek)", "4", "Deniz ve şehir manzaralı odalarıyla örnek bir otel.",
     {"otelhavuz", "otelspamasaj", "otelsporsalonu", "otelwifi", "otelrestorant", "otelacikbufekahvalti", "otelpark", "oteltoplantiodasi"})
otel("ornek_otel_sahil", "Sahil Butik Otel (örnek)", "3", "Sahil yolunda, yürüyüş parkurlarına yakın örnek bir butik otel.",
     {"otelwifi", "otelrestorant", "otelacikbufekahvalti", "otelpark"})
otel("ornek_yayla_evi", "Yayla Evi Pansiyon (örnek)", "2", "Ahşap yayla evinde, köy kahvaltısı sunan örnek bir pansiyon.",
     {"otelwifi", "otelacikbufekahvalti"})

# ---------------------------------------------------------------- restoranlar (kurgusal)
def restoran(k, ad, tip, tutar, ozellik):
    alanlar = {"restorantAdi": ad, "restorantTipi": tip, "restorantTelefonu": "", "ortalamaTutar": tutar, **konum(*ORDU)}
    for alan in ["icmekan", "dismekan", "yerindeservis", "paketservis", "gelal", "sigaraalani", "cocukalani", "wifi"]:
        alanlar[alan] = "Var" if alan in ozellik else "Yok"
    for gun in ["pazartesi", "sali", "carsamba", "persembe", "cuma", "cumartesi", "pazar"]:
        alanlar[gun] = "10:00-23:00" if gun in ("cuma", "cumartesi") else "10:00-22:00"
    ekle("Restorantlar", k, "restorantAdi", "Restoran", alanlar, "restorantGorseli", {"menuGorseli": (f"{ad} · Menü", "Restoran")})
restoran("ornek_balik_evi", "Hamsi Kokusu Balık Evi (örnek)", "Balık", "450 TL", {"icmekan", "dismekan", "yerindeservis", "wifi", "cocukalani"})
restoran("ornek_findik_kafe", "Fındık Bahçesi Kafe (örnek)", "Kafe", "200 TL", {"icmekan", "dismekan", "paketservis", "gelal", "wifi"})
restoran("ornek_karadeniz_sofrasi", "Karadeniz Sofrası (örnek)", "Yöresel", "350 TL", {"icmekan", "yerindeservis", "paketservis", "cocukalani"})

# ---------------------------------------------------------------- ulasim istasyonlari
for k, ad, tip, kap, tarih, lat, lon in [
    ("ornek_havalimani", "Ordu-Giresun Havalimanı", "Havalimanı", "—", "2015", "40.9660", "38.0800"),
    ("ornek_otogar", "Ordu Şehirlerarası Otobüs Terminali (örnek bilgiler)", "Otogar", "—", "—", "40.9900", "37.8600"),
]:
    ekle("Stations", k, "stationad", "Ulaşım", {"stationad": ad, "istasyonTipi": tip, "stationkapasite": kap, "faaliyettarihi": tarih,
                                                "istasyonTelefonu": "", "istasyonWeb": "", **konum(lat, lon)}, "gorselstation")

# ---------------------------------------------------------------- ornek gezginler
kullanicilar = []
for anahtar, ad, renk in [("ayse", "Ayşe Karadeniz", "#660099"), ("mehmet", "Mehmet Fındıkçı", "#8D5B2E"),
                          ("zeynep", "Zeynep Yaylacı", "#00838F"), ("emre", "Emre Horoncu", "#B3261E"),
                          ("elif", "Elif Deniz", "#1565C0"), ("can", "Can Boztepeli", "#2E7D32")]:
    kullanicilar.append({"anahtar": anahtar, "ad": ad, "eposta": f"{anahtar}.ornek@example.com",
                         "avatar": avatar(f"avatar_{anahtar}.jpg", ad[0], renk)})

def kapak(kimlik): return f"{kimlik}.jpg"

gonderiler = [
    {"id": "ornek_p1", "yazar": "ayse", "gorsel": kapak("ornek_boztepe"), "yorum": "Teleferikle Boztepe'ye çıktık, gün batımı inanılmazdı 🌅 #boztepe #ordu #günbatımı", "puan": "5.0", "tekrar": True, "tur": "Gezi Kitabı", "mekan": "Boztepe", "gun": 0.2},
    {"id": "ornek_p2", "yazar": "mehmet", "gorsel": kapak("ornek_findik"), "yorum": "Hasat zamanı geldi! Harman yerinde fındık kurutuyoruz #fındık #hasat #ordu", "puan": "4.5", "tekrar": True, "tur": "Gezi Kitabı", "mekan": "Fındık bahçesi", "gun": 0.8},
    {"id": "ornek_p3", "yazar": "zeynep", "gorsel": kapak("ornek_cambasi"), "yorum": "Çambaşı'nda sisin içinde yürüyüş… Yaylanın havası bambaşka #yayla #çambaşı #doğa", "puan": "5.0", "tekrar": True, "tur": "Gezi Kitabı", "mekan": "Çambaşı Yaylası", "gun": 1.5},
    {"id": "ornek_p4", "yazar": "emre", "gorsel": kapak("ornek_balik_evi"), "yorum": "Hamsi tava ve mısır ekmeği, klasik ama hep güzel 🐟 #hamsi #lezzet", "puan": "4.5", "tekrar": True, "tur": "Restorant", "mekan": "Hamsi Kokusu Balık Evi (örnek)", "gun": 2.1},
    {"id": "ornek_p5", "yazar": "elif", "gorsel": kapak("ornek_yason"), "yorum": "Yason Burnu'ndaki fener ve deniz… Fotoğraf için en güzel saat sabah erken #yason #deniz #ordu", "puan": "4.5", "tekrar": True, "tur": "Gezi Kitabı", "mekan": "Yason Burnu", "gun": 3.0},
    {"id": "ornek_p6", "yazar": "can", "gorsel": kapak("ornek_otel_manzara"), "yorum": "Odadan deniz manzarası, kahvaltı çok zengindi #otel #ordu", "puan": "4.0", "tekrar": False, "tur": "Otel", "mekan": "Boztepe Manzara Otel (örnek)", "gun": 3.6},
    {"id": "ornek_p7", "yazar": "ayse", "gorsel": kapak("ornek_pancar"), "yorum": "Annemin pancar çorbası tarifini uygulamaya da ekledim, mutlaka deneyin! #lezzet #pancarçorbası", "puan": "5.0", "tekrar": True, "tur": "Gezi Kitabı", "mekan": "", "gun": 4.5},
    {"id": "ornek_p8", "yazar": "zeynep", "gorsel": kapak("ornek_ulugol"), "yorum": "Ulugöl'de piknik, sonbahar renkleri harika #doğa #göl #ordu", "puan": "4.5", "tekrar": True, "tur": "Gezi Kitabı", "mekan": "Ulugöl", "gun": 5.2},
    {"id": "ornek_p9", "yazar": "mehmet", "gorsel": kapak("ornek_havalimani"), "yorum": "Denizin üstündeki havalimanına iniş her seferinde heyecanlı ✈️ #ulaşım #ordu", "puan": "4.0", "tekrar": False, "tur": "İstasyon", "mekan": "Ordu-Giresun Havalimanı", "gun": 6.0},
    {"id": "ornek_p10", "yazar": "emre", "gorsel": kapak("ornek_tasbasi"), "yorum": "Taşbaşı'nda kemençe dinletisi vardı, salon doluydu 🎻 #kemençe #horon #kültür", "puan": "5.0", "tekrar": True, "tur": "Gezi Kitabı", "mekan": "Taşbaşı Kültür Merkezi", "gun": 7.0},
]
begeni = {"ornek_p1": ["mehmet", "zeynep", "emre", "elif", "can"], "ornek_p2": ["ayse", "zeynep", "can"], "ornek_p3": ["ayse", "mehmet", "elif", "emre"],
          "ornek_p4": ["ayse", "can"], "ornek_p5": ["zeynep", "mehmet", "ayse"], "ornek_p6": ["elif"], "ornek_p7": ["mehmet", "zeynep", "emre", "elif"],
          "ornek_p8": ["ayse", "can", "emre"], "ornek_p9": ["can"], "ornek_p10": ["ayse", "zeynep", "elif", "mehmet", "can"]}
yorumlar = {"ornek_p1": [("zeynep", "Bu manzara için Ordu'ya gelinir!"), ("can", "Teleferik sırası uzun muydu?"), ("ayse", "Hafta içi gidersen hiç beklemiyorsun 😊")],
            "ornek_p2": [("emre", "Kolay gelsin! Bu yıl rekolte nasıl?")], "ornek_p3": [("elif", "Hangi parkur bu? Ben de gitmek istiyorum")],
            "ornek_p7": [("mehmet", "Tarifi denedim, harika oldu 👏"), ("elif", "Mısır ekmeğiyle mükemmel")], "ornek_p10": [("ayse", "Bir sonrakine ben de geleceğim!")]}
for g in gonderiler:
    g["begenenler"] = begeni.get(g["id"], [])
    g["yorumlar"] = [{"yazar": y, "metin": m} for y, m in yorumlar.get(g["id"], [])]

degerlendirmeler = []
def d(yazar, koleksiyon, kimlik, puan, metin, faydali=()):
    degerlendirmeler.append({"yazar": yazar, "koleksiyon": koleksiyon, "id": kimlik, "puan": puan, "metin": metin, "faydali": list(faydali)})
d("ayse", "Yemekler", "ornek_pancar", 5, "Kışın içi ısıtan en güzel çorba. Tereyağlı pul biberi sakın atlamayın!", ["mehmet", "zeynep", "elif"])
d("mehmet", "Yemekler", "ornek_pancar", 4, "Fasulyeyi bir gece önce ıslatmak şart, yoksa çok uzun sürüyor.", ["ayse"])
d("elif", "Yemekler", "ornek_pancar", 5, "Tarifteki ölçülerle yaptım, tam kıvamında oldu.")
d("zeynep", "Yemekler", "ornek_kuymak", 5, "Yaylada sabah kahvaltısında kuymak bir başka oluyor.", ["can"])
d("can", "Yemekler", "ornek_kuymak", 4, "Peynir uzasın diye taze peynir kullanın.")
d("emre", "Yemekler", "ornek_hamsili_pilav", 5, "Misafirlerime yaptım, tepsi bitti 😄", ["ayse", "elif"])
d("ayse", "Yemekler", "ornek_findikli_kurabiye", 5, "Fındığı kavurup iri çekince çok daha lezzetli.", ["zeynep"])
d("mehmet", "Yemekler", "ornek_findikli_kurabiye", 4, "Biraz daha az şekerle de çok güzel oluyor.")
d("elif", "Yemekler", "ornek_pepecura", 4, "Babaannemin tatlısı, çok hafif.")
d("zeynep", "Yemekler", "ornek_misir_ekmegi", 5, "Pancar çorbasının yanına olmazsa olmaz.")
d("emre", "Muzik", "ornek_findik_havasi", 5, "Duyar duymaz horona kalkasım geliyor!", ["can", "ayse"])
d("can", "Muzik", "ornek_yayla_yollari", 4, "Yolculukta dinlemelik.")
d("mehmet", "TarimUrunleri", "ornek_findik", 5, "Ordu fındığının tadı başka. Hasat bilgileri de çok doğru.", ["ayse", "emre"])
d("ayse", "TarimUrunleri", "ornek_kivi", 4, "Kivinin de bu kadar yetiştiğini bilmiyordum.")
d("zeynep", "Hayvanlar", "ornek_aricilik", 5, "Yayla balı gerçekten bambaşka.", ["elif"])
d("can", "Spor", "ornek_orduspor", 5, "Mor-beyaz sevdası bitmez! 💜🤍", ["emre", "mehmet", "ayse"])
d("emre", "Spor", "ornek_orduspor", 4, "Tribün atmosferi harika.")
d("elif", "Spor", "ornek_yamac_parasutu", 5, "Boztepe'den uçuş hayatımın deneyimiydi.", ["zeynep"])
d("zeynep", "KulturSanatEtkinlikleri", "ornek_findik_festivali", 5, "Her yıl ailecek gidiyoruz.")
d("emre", "KulturSanatEtkinlikleri", "ornek_kemence_gecesi", 5, "Kemençe sesi hâlâ kulağımda.", ["ayse"])
d("ayse", "Okullar", "ornek_ordu_uni", 4, "Kampüsü yeşil ve ferah.")
d("can", "Okullar", "ornek_anadolu_lisesi", 4, "Öğretmenler çok ilgili (örnek yorum).")
d("mehmet", "SanayiFirmalari", "ornek_findik_tesisi", 4, "Fındık ezmesi ürünlerini çok beğendim (örnek yorum).")
d("elif", "Medyalar", "ornek_findik_fm", 4, "Sabah programında türküler güzel (örnek yorum).")

mekan_yorumlari = []
def my(yazar, koleksiyon, kimlik, alt, onek, puan, metin):
    mekan_yorumlari.append({"yazar": yazar, "koleksiyon": koleksiyon, "id": kimlik, "alt": alt, "onek": onek, "puan": puan, "metin": metin})
for y, p, m in [("ayse", 5.0, "Gün batımında mutlaka çıkın."), ("mehmet", 4.5, "Teleferik manzarası çok güzel."), ("elif", 5.0, "Ordu'nun simgesi!"), ("can", 4.5, "Hafta sonu kalabalık olabiliyor.")]:
    my(y, "GeziMekanlari", "ornek_boztepe", "MekanYorumlari", "mekan", p, m)
for y, p, m in [("elif", 5.0, "Fener ve kilise çok etkileyici."), ("zeynep", 4.5, "Deniz kenarında yürüyüş harika.")]:
    my(y, "GeziMekanlari", "ornek_yason", "MekanYorumlari", "mekan", p, m)
for y, p, m in [("zeynep", 5.0, "Yayla evleri ve göl muhteşem."), ("emre", 4.0, "Yol biraz uzun ama değer.")]:
    my(y, "GeziMekanlari", "ornek_cambasi", "MekanYorumlari", "mekan", p, m)
my("zeynep", "GeziMekanlari", "ornek_ulugol", "MekanYorumlari", "mekan", 4.5, "Piknik için ideal.")
my("emre", "GeziMekanlari", "ornek_tasbasi", "MekanYorumlari", "mekan", 4.5, "Konser salonu çok güzel.")
for y, p, m in [("can", 4.0, "Kahvaltı zengin, oda temiz."), ("ayse", 4.5, "Manzara harika.")]:
    my(y, "Oteller", "ornek_otel_manzara", "OtelYorumlari", "otel", p, m)
my("elif", "Oteller", "ornek_otel_sahil", "OtelYorumlari", "otel", 4.0, "Sahile yürüme mesafesinde.")
my("zeynep", "Oteller", "ornek_yayla_evi", "OtelYorumlari", "otel", 5.0, "Köy kahvaltısı efsane.")
for y, p, m in [("emre", 4.5, "Hamsi taze ve çıtır."), ("ayse", 4.0, "Biraz kalabalık ama lezzetli."), ("mehmet", 5.0, "Balık çorbası harika.")]:
    my(y, "Restorantlar", "ornek_balik_evi", "RestorantYorumlari", "restorant", p, m)
my("elif", "Restorantlar", "ornek_findik_kafe", "RestorantYorumlari", "restorant", 4.5, "Fındıklı pasta denenmeli.")
my("can", "Restorantlar", "ornek_karadeniz_sofrasi", "RestorantYorumlari", "restorant", 4.5, "Kuymak ve pancar çorbası çok iyi.")
my("mehmet", "Stations", "ornek_havalimani", "IstasyonYorumlari", "istasyon", 4.5, "Denize iniş manzarası harika.")
my("can", "Stations", "ornek_havalimani", "IstasyonYorumlari", "istasyon", 4.0, "Şehre ulaşım kolay.")

takipler = [("ayse", "mehmet"), ("ayse", "zeynep"), ("ayse", "elif"), ("mehmet", "ayse"), ("mehmet", "can"), ("zeynep", "ayse"),
            ("zeynep", "elif"), ("emre", "ayse"), ("emre", "can"), ("elif", "zeynep"), ("elif", "ayse"), ("can", "emre"), ("can", "mehmet")]

hikayeler = [
    {"yazar": "ayse", "gorsel": gorsel("hikaye_ayse.jpg", "Boztepe'den günaydın!", "Hikâye", 1080, 1920, "Ordu Rehberi · örnek hikâye"), "metin": "Boztepe'den günaydın ☀️"},
    {"yazar": "zeynep", "gorsel": gorsel("hikaye_zeynep1.jpg", "Yayla yolundayız", "Hikâye", 1080, 1920, "Ordu Rehberi · örnek hikâye"), "metin": "Çambaşı'na doğru 🚙"},
    {"yazar": "zeynep", "gorsel": gorsel("hikaye_zeynep2.jpg", "Sisin içinde yayla", "Hikâye", 1080, 1920, "Ordu Rehberi · örnek hikâye"), "metin": ""},
    {"yazar": "emre", "gorsel": gorsel("hikaye_emre.jpg", "Bu akşam kemençe var!", "Hikâye", 1080, 1920, "Ordu Rehberi · örnek hikâye"), "metin": "Taşbaşı'nda buluşalım 🎻"},
    {"yazar": "mehmet", "gorsel": gorsel("hikaye_mehmet.jpg", "Fındık harmanı", "Hikâye", 1080, 1920, "Ordu Rehberi · örnek hikâye"), "metin": "Kuruma devam 🌰"},
]

maclar = [
    {"id": "ornek_mac_gecmis", "rakip": "Karadeniz Gençlik SK (örnek)", "gun": -6, "icSaha": True, "lig": "Örnek Lig", "stat": "Ordu (örnek)", "ordusporGol": 2, "rakipGol": 1},
    {"id": "ornek_mac_gelecek", "rakip": "Yeşilırmak Spor (örnek)", "gun": 5, "icSaha": False, "lig": "Örnek Lig", "stat": "Deplasman (örnek)"},
]
tahminler = [{"yazar": y, "mac": "ornek_mac_gelecek", "o": o, "r": r} for y, o, r in [("can", 2, 0), ("emre", 1, 1), ("ayse", 3, 1), ("mehmet", 2, 1)]]
tribun = [{"yazar": "can", "metin": "Haftaya deplasmanda da yanınızdayız! 💜🤍", "begenenler": ["emre", "ayse"]},
          {"yazar": "emre", "metin": "Geçen haftaki galibiyet moral oldu, böyle devam!", "begenenler": ["can"]}]

veri = {"surum": 1, "sifre": "OrnekGezgin.2026", "ses": ezgi(), "katalog": katalog, "kullanicilar": kullanicilar,
        "gonderiler": gonderiler, "degerlendirmeler": degerlendirmeler, "mekanYorumlari": mekan_yorumlari,
        "takipler": [list(t) for t in takipler], "hikayeler": hikayeler, "maclar": maclar, "tahminler": tahminler, "tribun": tribun}
with open(os.path.join(KOK, "veri.json"), "w", encoding="utf-8") as f:
    json.dump(veri, f, ensure_ascii=False, indent=1)

boyut = sum(os.path.getsize(os.path.join(KOK, x)) for x in os.listdir(KOK))
print(f"{len(katalog)} katalog kaydı, {len(gonderiler)} gönderi, {len(degerlendirmeler)} değerlendirme, "
      f"{len(mekan_yorumlari)} mekan yorumu, {len(hikayeler)} hikâye; {len(os.listdir(KOK))} dosya, {boyut / 1e6:.1f} MB")
