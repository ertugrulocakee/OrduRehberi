const test = require("node:test");
const assert = require("node:assert/strict");
const { puaniCoz, puanOzeti, konumCoz, epostaListesi, yoneticiMi } = require("../lib/saf");

test("puaniCoz metin ve sayilari anlar", () => {
  assert.equal(puaniCoz("4.5"), 4.5);
  assert.equal(puaniCoz("4,5"), 4.5);
  assert.equal(puaniCoz("Deneyim puanım: 4.0"), 4);
  assert.equal(puaniCoz(3), 3);
  assert.equal(puaniCoz("7"), null);
  assert.equal(puaniCoz("0"), null);
  assert.equal(puaniCoz(""), null);
  assert.equal(puaniCoz(undefined), null);
});

test("puanOzeti gecersizleri sayamaz", () => {
  assert.deepEqual(puanOzeti([4, null, 5, 3.5]), { puanSayisi: 3, puanToplami: 12.5 });
  assert.deepEqual(puanOzeti([]), { puanSayisi: 0, puanToplami: 0 });
});

test("konumCoz aralik disini reddeder", () => {
  assert.deepEqual(konumCoz({ enlem: 40.98, boylam: 37.88 }), { enlem: 40.98, boylam: 37.88 });
  assert.deepEqual(konumCoz({ enlem: "40.98", boylam: "37.88" }), { enlem: 40.98, boylam: 37.88 });
  assert.equal(konumCoz({ enlem: 91, boylam: 0 }), null);
  assert.equal(konumCoz({ enlem: "x", boylam: 0 }), null);
  assert.equal(konumCoz(null), null);
});

test("yoneticiMi dogrulanmis ve listede olan e-postayi ister", () => {
  const liste = epostaListesi("Yonetici@Ordu.dev, ikinci@ordu.dev");
  assert.equal(yoneticiMi({ email: "yonetici@ordu.dev", email_verified: true }, liste), true);
  assert.equal(yoneticiMi({ email: "YONETICI@ordu.dev", email_verified: true }, liste), true);
  assert.equal(yoneticiMi({ email: "yonetici@ordu.dev", email_verified: false }, liste), false);
  assert.equal(yoneticiMi({ email: "baska@ordu.dev", email_verified: true }, liste), false);
  assert.equal(yoneticiMi(null, liste), false);
  assert.equal(epostaListesi("").size, 0);
});
