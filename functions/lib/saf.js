// Firebase'e bagli olmayan saf yardimcilar: dogrulama, puan cozme, ozet hesaplama.
// Ayri dosyada durur ki `node --test` ile emulatorsuz sinanabilsin.

/** "4.5", "4,5", "Deneyim puanim: 4.0" gibi metinlerden 0-5 arasi puan cikarir (uygulamadaki puaniCoz ile ayni). */
function puaniCoz(deger) {
  if (typeof deger === "number") return deger > 0 && deger <= 5 ? deger : null;
  if (typeof deger !== "string" || deger.trim() === "") return null;
  const eslesme = deger.match(/\d+(?:[.,]\d+)?/);
  if (!eslesme) return null;
  const sayi = Number(eslesme[0].replace(",", "."));
  return Number.isFinite(sayi) && sayi > 0 && sayi <= 5 ? sayi : null;
}

/** Puan listesinden belgeye yazilacak ozet. */
function puanOzeti(puanlar) {
  const gecerli = puanlar.filter((p) => p != null);
  const toplam = gecerli.reduce((a, b) => a + b, 0);
  return { puanSayisi: gecerli.length, puanToplami: Math.round(toplam * 100) / 100 };
}

/** Istemciden gelen koordinati dogrular; gecersizse null. */
function konumCoz(k) {
  if (k == null || typeof k !== "object") return null;
  const enlem = Number(k.enlem);
  const boylam = Number(k.boylam);
  if (!Number.isFinite(enlem) || !Number.isFinite(boylam)) return null;
  if (enlem < -90 || enlem > 90 || boylam < -180 || boylam > 180) return null;
  return { enlem, boylam };
}

/** Yonetici e-posta listesini ("a@x.com, b@y.com") kucuk harfli kumeye cevirir. */
function epostaListesi(metin) {
  return new Set(
    String(metin || "")
      .split(/[,;\s]+/)
      .map((e) => e.trim().toLowerCase())
      .filter((e) => e.includes("@")),
  );
}

/** Bu token'in sahibi yonetici olmali mi? E-posta dogrulanmis ve listede olmali. */
function yoneticiMi(token, liste) {
  return Boolean(token && token.email && token.email_verified === true && liste.has(String(token.email).toLowerCase()));
}

/** Mekan yorum alt koleksiyonlari ve puan alanlari (uygulamadaki MekanKategorisi ile ayni). */
const MEKAN_YORUMLARI = [
  { koleksiyon: "GeziMekanlari", yorumlar: "MekanYorumlari", puanAlani: "mekanPuan" },
  { koleksiyon: "Restorantlar", yorumlar: "RestorantYorumlari", puanAlani: "restorantPuan" },
  { koleksiyon: "Oteller", yorumlar: "OtelYorumlari", puanAlani: "otelPuan" },
  { koleksiyon: "Stations", yorumlar: "IstasyonYorumlari", puanAlani: "istasyonPuan" },
];

module.exports = { puaniCoz, puanOzeti, konumCoz, epostaListesi, yoneticiMi, MEKAN_YORUMLARI };
