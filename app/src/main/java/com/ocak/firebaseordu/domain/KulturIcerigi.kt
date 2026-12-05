package com.ocak.firebaseordu.domain

import java.util.Calendar

/** Kultur sekmesinde her gun degisen kisa Ordu bilgileri. */
object KulturIcerigi {

    data class Bilgi(val baslik: String, val metin: String)

    val bilgiler = listOf(
        Bilgi("Fındığın başkenti", "Ordu, Türkiye'de en çok fındık üretilen ildir. Yaz sonunda başlayan fındık hasadı, köylerde imece usulüyle yapılan bir şenliğe dönüşür."),
        Bilgi("Boztepe", "Şehrin hemen üstündeki Boztepe'ye teleferikle çıkılır. Seyir teraslarından Ordu kıyıları ve Karadeniz göz alabildiğine uzanır; yamaç paraşütü de buradan yapılır."),
        Bilgi("Yason Burnu", "Perşembe ilçesindeki Yason Burnu, adını mitolojideki Argonotlar'ın kahramanı Yason'dan alır. Burundaki tarihi kilise ve deniz feneri gün batımında ayrı güzeldir."),
        Bilgi("Perşembe Yaylası", "Aybastı'daki Perşembe Yaylası, yaz aylarında düzenlenen yayla şenlikleri, at yarışları ve horonlarıyla bilinir."),
        Bilgi("Çambaşı Yaylası", "Kabadüz'deki Çambaşı Yaylası, yazın serin yayla havası, kışın ise kayak merkeziyle ziyaretçi ağırlar."),
        Bilgi("Ulugöl", "Gölköy ilçesindeki Ulugöl, ormanlarla çevrili sakin bir göldür; doğa yürüyüşü ve piknik için idealdir."),
        Bilgi("Ünye Kalesi", "Ünye'nin güneyinde, sarp bir kayalık üzerine kurulu Ünye Kalesi, antik çağlardan kalma kaya mezarıyla dikkat çeker."),
        Bilgi("Paşaoğlu Konağı", "Şehir merkezindeki Paşaoğlu Konağı ve Selamlığı, bugün Etnografya Müzesi olarak Ordu'nun gündelik yaşamını ve el sanatlarını sergiler."),
        Bilgi("Taşbaşı", "Taşbaşı semtindeki tarihi kilise, restorasyonun ardından kültür merkezi olarak konserlere ve sergilere ev sahipliği yapar."),
        Bilgi("Karadeniz sofrası", "Pancar (karalahana) çorbası, mısır ekmeği, hamsi ve fındıklı tatlılar Ordu sofralarının vazgeçilmezleridir."),
        Bilgi("Kemençe ve horon", "Kemençe ezgileri eşliğinde oynanan horon, düğünlerden yayla şenliklerine kadar Ordu'nun neşesidir."),
        Bilgi("Kıyı boyu", "Ordu'nun sahil şeridi boyunca uzanan Karadeniz Sahil Yolu; Ünye, Fatsa, Perşembe ve Altınordu'yu birbirine bağlar."),
    )

    fun gununBilgisi(takvim: Calendar = Calendar.getInstance()): Bilgi =
        bilgiler[takvim.get(Calendar.DAY_OF_YEAR) % bilgiler.size]
}
