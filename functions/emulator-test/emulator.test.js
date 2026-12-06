// Firebase emulatorunde Firestore + Storage kurallari ve Cloud Functions'i birlikte sinar.
// Calistirma (repo kokunden):
//   cd functions && npm run test:emulator
// Bu komut emulatorleri baslatir, testleri kosar ve kapatir.

const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const {
  initializeTestEnvironment, assertFails, assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { doc, setDoc, getDoc, addDoc, collection, updateDoc, deleteDoc, serverTimestamp } = require("firebase/firestore");
const { ref, uploadBytes } = require("firebase/storage");

const PROJE = "demo-ordu";
const KOK = path.join(__dirname, "..", "..");
const AUTH = "http://127.0.0.1:9099";
const FONKSIYONLAR = `http://127.0.0.1:5001/${PROJE}/europe-west1`;

let ortam;

test.before(async () => {
  ortam = await initializeTestEnvironment({
    projectId: PROJE,
    firestore: { host: "127.0.0.1", port: 8085, rules: fs.readFileSync(path.join(KOK, "firestore.rules"), "utf8") },
    storage: { host: "127.0.0.1", port: 9199, rules: fs.readFileSync(path.join(KOK, "storage.rules"), "utf8") },
  });
});

test.after(async () => { await ortam?.cleanup(); });
test.beforeEach(async () => { await ortam.clearFirestore(); });

const ziyaretci = () => ortam.authenticatedContext("ayse", { email: "ayse@ordu.dev", email_verified: true });
const yonetici = () => ortam.authenticatedContext("yonetici", { email: "yonetici@ordu.dev", email_verified: true, yonetici: true });
const PNG = new Uint8Array([0x89, 0x50, 0x4e, 0x47]);

// ------------------------------------------------------------------ Firestore kurallari
test("katalogu yalnizca yonetici token'i olan yazar", async () => {
  await assertFails(setDoc(doc(ziyaretci().firestore(), "Yemekler/x"), { yemekadi: "Pancar" }));
  await assertSucceeds(setDoc(doc(yonetici().firestore(), "Yemekler/x"), { yemekadi: "Pancar" }));
  // Eski yontem (listede e-posta) artik yetki vermez: token'da "yonetici" yoksa reddedilir.
  const eskiYonetici = ortam.authenticatedContext("eski", { email: "yonetici@ordu.dev", email_verified: true });
  await assertFails(setDoc(doc(eskiYonetici.firestore(), "Yemekler/y"), { yemekadi: "Pancar" }));
});

test("ziyaretci mekanin puan ozetini degistiremez ama yorum yazabilir", async () => {
  await ortam.withSecurityRulesDisabled(async (c) => setDoc(doc(c.firestore(), "Oteller/o1"), { otelAdi: "Deniz Otel" }));
  const db = ziyaretci().firestore();
  await assertFails(updateDoc(doc(db, "Oteller/o1"), { puanSayisi: 100, puanToplami: 500 }));
  await assertSucceeds(addDoc(collection(db, "Oteller/o1/OtelYorumlari"), { kullaniciUid: "ayse", otelPuan: "5" }));
  await assertFails(addDoc(collection(db, "Oteller/o1/OtelYorumlari"), { kullaniciUid: "baskasi", otelPuan: "1" }));
});

test("uygulamanin yazdigi degerlendirme kabul edilir", async () => {
  await ortam.withSecurityRulesDisabled(async (c) => setDoc(doc(c.firestore(), "Yemekler/pancar"), { yemekadi: "Pancar" }));
  const db = ziyaretci().firestore();
  const yorum = { uid: "ayse", ad: "Ayşe", resim: "", metin: "Çok güzel", puan: 5, icerikAdi: "Pancar", tarih: serverTimestamp() };
  await assertSucceeds(setDoc(doc(db, "Yemekler/pancar/Degerlendirmeler/ayse"), yorum, { merge: true }));
  await assertSucceeds(setDoc(doc(db, "Yemekler/pancar/Degerlendirmeler/ayse"), { ...yorum, metin: "Değişti" }, { merge: true }));
});

// ------------------------------------------------------------------ Storage kurallari
test("kullanici yalnizca kendi klasorune gorsel yukler", async () => {
  const depo = ziyaretci().storage();
  const gorsel = { contentType: "image/jpeg" };
  await assertSucceeds(uploadBytes(ref(depo, "images/kullanicilar/ayse/p.jpg"), PNG, gorsel));
  await assertSucceeds(uploadBytes(ref(depo, "Userimages/ayse/avatar.jpg"), PNG, gorsel));
  await assertFails(uploadBytes(ref(depo, "images/kullanicilar/baskasi/p.jpg"), PNG, gorsel));
  await assertFails(uploadBytes(ref(depo, "images/serbest.jpg"), PNG, gorsel));
  await assertFails(uploadBytes(ref(depo, "images/kullanicilar/ayse/belge.pdf"), PNG, { contentType: "application/pdf" }));
});

test("katalog dosyalarini yalnizca yonetici yukler", async () => {
  await assertFails(uploadBytes(ref(ziyaretci().storage(), "muzikdosyasi/a.mp3"), PNG, { contentType: "audio/mpeg" }));
  await assertSucceeds(uploadBytes(ref(yonetici().storage(), "muzikdosyasi/a.mp3"), PNG, { contentType: "audio/mpeg" }));
});

// ------------------------------------------------------------------ Cloud Functions
async function bekle(kosul, sureMs = 20_000) {
  const bitis = Date.now() + sureMs;
  for (;;) {
    const sonuc = await kosul();
    if (sonuc) return sonuc;
    if (Date.now() > bitis) throw new Error("Zaman asimi");
    await new Promise((r) => setTimeout(r, 300));
  }
}

test("yorum yazilinca ve silinince mekanin puan ozeti guncellenir", async () => {
  await ortam.withSecurityRulesDisabled(async (c) => {
    const db = c.firestore();
    await setDoc(doc(db, "Restorantlar/r1"), { restorantAdi: "Kıyı" });
    await setDoc(doc(db, "Restorantlar/r1/RestorantYorumlari/a"), { restorantPuan: "4.5" });
    await setDoc(doc(db, "Restorantlar/r1/RestorantYorumlari/b"), { restorantPuan: "Puanım: 3" });
    await setDoc(doc(db, "Restorantlar/r1/RestorantYorumlari/c"), { restorantPuan: "gecersiz" });
    const ozet = await bekle(async () => {
      const d = (await getDoc(doc(db, "Restorantlar/r1"))).data();
      return d.puanSayisi === 2 ? d : null;
    });
    assert.equal(ozet.puanToplami, 7.5);
    await deleteDoc(doc(db, "Restorantlar/r1/RestorantYorumlari/a"));
    const sonra = await bekle(async () => {
      const d = (await getDoc(doc(db, "Restorantlar/r1"))).data();
      return d.puanSayisi === 1 ? d : null;
    });
    assert.equal(sonra.puanToplami, 3);
  });
});

async function kullaniciOlustur(eposta, dogrulanmis) {
  const istek = (url, govde) => fetch(url, {
    method: "POST", headers: { "Content-Type": "application/json", Authorization: "Bearer owner" }, body: JSON.stringify(govde),
  }).then((y) => y.json());
  const k = await istek(`${AUTH}/identitytoolkit.googleapis.com/v1/accounts:signUp?key=test`,
    { email: eposta, password: "Test1234", returnSecureToken: true });
  if (dogrulanmis) await istek(`${AUTH}/identitytoolkit.googleapis.com/v1/projects/${PROJE}/accounts:update`, { localId: k.localId, emailVerified: true });
  const giris = await istek(`${AUTH}/identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=test`,
    { email: eposta, password: "Test1234", returnSecureToken: true });
  return giris.idToken;
}

async function cagir(ad, token, veri = {}) {
  const y = await fetch(`${FONKSIYONLAR}/${ad}`, {
    method: "POST",
    headers: { "Content-Type": "application/json", ...(token ? { Authorization: `Bearer ${token}` } : {}) },
    body: JSON.stringify({ data: veri }),
  });
  return y.json();
}

test("yoneticiOl listedeki dogrulanmis hesaba yetki verir", async () => {
  await fetch(`${AUTH}/emulator/v1/projects/${PROJE}/accounts`, { method: "DELETE" });
  const yoneticiToken = await kullaniciOlustur("yonetici@ordu.dev", true);
  const ilk = await cagir("yoneticiOl", yoneticiToken);
  assert.deepEqual(ilk.result, { yonetici: true, degisti: true }, JSON.stringify(ilk));

  const dogrulanmamis = await kullaniciOlustur("ikinci@ordu.dev", false);
  assert.equal((await cagir("yoneticiOl", dogrulanmamis)).result.yonetici, false);

  const ziyaretciToken = await kullaniciOlustur("ayse@ordu.dev", true);
  assert.equal((await cagir("yoneticiOl", ziyaretciToken)).result.yonetici, false);
});

test("hava ve rota girissiz cagrilamaz, rota gecersiz konumu reddeder", async () => {
  assert.equal((await cagir("havaDurumu", null)).error.status, "UNAUTHENTICATED");
  assert.equal((await cagir("rota", null)).error.status, "UNAUTHENTICATED");
  const token = await kullaniciOlustur("rota@ordu.dev", true);
  const gecersiz = await cagir("rota", token, { baslangic: { enlem: 200, boylam: 0 }, varis: { enlem: 1, boylam: 1 } });
  assert.equal(gecersiz.error?.status, "INVALID_ARGUMENT", JSON.stringify(gecersiz));
});
