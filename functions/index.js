// Ordu Rehberi Cloud Functions.
//
// - havaDurumu / rota: OpenWeather ve Google Directions anahtarlari artik uygulamanin icinde degil,
//   burada gizli (Secret Manager) olarak durur. Uygulama bu fonksiyonlari cagirir.
// - mekan puan ozetleri: bir mekana yorum yazilinca/silinince mekan belgesindeki
//   puanSayisi + puanToplami guncellenir; Kesfet ekrani tum yorumlari okumak zorunda kalmaz.
// - yoneticiOl: yonetici yetkisi Firestore kurallarinda e-posta yerine "yonetici" token ozelligiyle kontrol edilir.
//
// Kurulum adimlari: docs/sunucu.md

const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { onDocumentWritten } = require("firebase-functions/v2/firestore");
const { setGlobalOptions } = require("firebase-functions/v2");
const { defineSecret, defineString } = require("firebase-functions/params");
const logger = require("firebase-functions/logger");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");
const { getAuth } = require("firebase-admin/auth");

const { puaniCoz, puanOzeti, konumCoz, epostaListesi, yoneticiMi, MEKAN_YORUMLARI } = require("./lib/saf");

initializeApp();
setGlobalOptions({ region: "europe-west1", maxInstances: 5 });

const OPENWEATHER_ANAHTARI = defineSecret("OPENWEATHER_ANAHTARI");
const YOL_TARIFI_ANAHTARI = defineSecret("YOL_TARIFI_ANAHTARI");
const YONETICI_EPOSTALARI = defineString("YONETICI_EPOSTALARI", {
  description: "Yonetici olacak hesaplarin e-postalari, virgulle ayrilmis",
  default: "",
});
// App Check konsolda kuruluncaya kadar kapali birakilir; kurulunca functions/.env dosyasinda
// APP_CHECK_ZORUNLU=true yapilip yeniden deploy edilir. (enforceAppCheck parametre nesnesi kabul etmez,
// bu yuzden duz ortam degiskeni okunur.)
const APP_CHECK_ZORUNLU = process.env.APP_CHECK_ZORUNLU === "true";

const cagriAyarlari = (gizliler) => ({ secrets: gizliler, enforceAppCheck: APP_CHECK_ZORUNLU, timeoutSeconds: 15 });

function girisGerekli(istek) {
  if (!istek.auth) throw new HttpsError("unauthenticated", "Giriş yapılmalı");
}

async function jsonGetir(adres) {
  const yanit = await fetch(adres, { signal: AbortSignal.timeout(10_000) });
  if (!yanit.ok) throw new HttpsError("unavailable", `Servis yanıt vermedi (HTTP ${yanit.status})`);
  return yanit.json();
}

// ------------------------------------------------------------------ hava durumu
// Ordu'nun havasi herkes icin aynidir: 10 dakika bellekte tutulur, OpenWeather kotasi korunur.
let havaOnbellegi = null;
const HAVA_SURESI_MS = 10 * 60 * 1000;

exports.havaDurumu = onCall(cagriAyarlari([OPENWEATHER_ANAHTARI]), async (istek) => {
  girisGerekli(istek);
  if (havaOnbellegi && Date.now() - havaOnbellegi.zaman < HAVA_SURESI_MS) return havaOnbellegi.veri;
  const anahtar = OPENWEATHER_ANAHTARI.value();
  if (!anahtar) throw new HttpsError("failed-precondition", "Hava durumu servisi yapılandırılmamış");
  const veri = await jsonGetir(
    `https://api.openweathermap.org/data/2.5/weather?q=Ordu,TR&units=metric&lang=tr&appid=${encodeURIComponent(anahtar)}`,
  );
  havaOnbellegi = { zaman: Date.now(), veri };
  return veri;
});

// ------------------------------------------------------------------ rota
exports.rota = onCall(cagriAyarlari([YOL_TARIFI_ANAHTARI]), async (istek) => {
  girisGerekli(istek);
  const baslangic = konumCoz(istek.data && istek.data.baslangic);
  const varis = konumCoz(istek.data && istek.data.varis);
  if (!baslangic || !varis) throw new HttpsError("invalid-argument", "Geçersiz konum");
  const anahtar = YOL_TARIFI_ANAHTARI.value();
  if (!anahtar) throw new HttpsError("failed-precondition", "Harita servisi yapılandırılmamış");
  const adres =
    "https://maps.googleapis.com/maps/api/directions/json" +
    `?origin=${baslangic.enlem},${baslangic.boylam}&destination=${varis.enlem},${varis.boylam}` +
    `&mode=driving&key=${encodeURIComponent(anahtar)}`;
  const veri = await jsonGetir(adres);
  // Yalnizca uygulamanin kullandigi kisim dondurulur (yanit boyutu ve icindeki gereksiz bilgiler).
  const adimlar = veri.routes?.[0]?.legs?.[0]?.steps ?? [];
  return {
    status: veri.status,
    routes: veri.status === "OK" ? [{ legs: [{ steps: adimlar.map((a) => ({ polyline: { points: a.polyline.points } })) }] }] : [],
  };
});

// ------------------------------------------------------------------ mekan puan ozetleri
async function mekanOzetiniYenile(koleksiyon, mekanId, yorumlar, puanAlani) {
  const db = getFirestore();
  const mekan = db.collection(koleksiyon).doc(mekanId);
  const belgeler = await mekan.collection(yorumlar).select(puanAlani).get();
  const ozet = puanOzeti(belgeler.docs.map((d) => puaniCoz(d.get(puanAlani))));
  const mevcut = await mekan.get();
  if (!mevcut.exists) return null; // mekan silinmis: yazacak yer yok
  await mekan.update(ozet);
  return ozet;
}

for (const m of MEKAN_YORUMLARI) {
  exports[`puanOzeti_${m.koleksiyon}`] = onDocumentWritten(`${m.koleksiyon}/{mekanId}/${m.yorumlar}/{yorumId}`, async (olay) => {
    const ozet = await mekanOzetiniYenile(m.koleksiyon, olay.params.mekanId, m.yorumlar, m.puanAlani);
    logger.info("Puan ozeti guncellendi", { koleksiyon: m.koleksiyon, mekan: olay.params.mekanId, ozet });
  });
}

// Var olan veriler icin bir kerelik: tum mekanlarin ozetlerini hesaplar. Yalnizca yonetici cagirabilir.
exports.puanOzetleriniYenile = onCall({ enforceAppCheck: APP_CHECK_ZORUNLU, timeoutSeconds: 300 }, async (istek) => {
  if (istek.auth?.token?.yonetici !== true) throw new HttpsError("permission-denied", "Yalnızca yönetici");
  const db = getFirestore();
  let sayi = 0;
  for (const m of MEKAN_YORUMLARI) {
    const mekanlar = await db.collection(m.koleksiyon).select().get();
    for (const d of mekanlar.docs) {
      await mekanOzetiniYenile(m.koleksiyon, d.id, m.yorumlar, m.puanAlani);
      sayi++;
    }
  }
  return { guncellenen: sayi };
});

// ------------------------------------------------------------------ yonetici yetkisi
// Yonetici uygulamasi giriste cagirir. E-postasi YONETICI_EPOSTALARI listesinde olan ve dogrulanmis
// hesaba "yonetici: true" ozelligi verilir; listeden cikarilan hesaptan geri alinir.
// Uygulama ardindan token'i yeniler; Firestore ve Storage kurallari bu ozelligi kontrol eder.
exports.yoneticiOl = onCall({ enforceAppCheck: APP_CHECK_ZORUNLU }, async (istek) => {
  girisGerekli(istek);
  const olmali = yoneticiMi(istek.auth.token, epostaListesi(YONETICI_EPOSTALARI.value()));
  const simdi = istek.auth.token.yonetici === true;
  if (olmali !== simdi) {
    const kullanici = await getAuth().getUser(istek.auth.uid);
    const ozellikler = { ...(kullanici.customClaims || {}), yonetici: olmali };
    if (!olmali) delete ozellikler.yonetici;
    await getAuth().setCustomUserClaims(istek.auth.uid, ozellikler);
    logger.info("Yonetici yetkisi degisti", { uid: istek.auth.uid, yonetici: olmali });
  }
  return { yonetici: olmali, degisti: olmali !== simdi };
});
