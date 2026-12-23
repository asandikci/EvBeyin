package com.evbeyin.istisna;

/**
 * Hatalı argümanlar, geçersiz dosya yolu(.txt .pdf vb) ve hatalı değerler gibi
 * (yanlış yıl negatif değer vb.) durumlar için
 */
public class GecersizDeger extends Exception {

    /**
     * Java açısından bir problem oluşturmayan ama uygulamanın mantığına aykırı
     * durumlar için. Mesela bir cihazın yaşının -5 olması kod için problem değilken
     * bir cihazın yaşının -5 olması mümkün değildir. Ya da config uzantısının .txt
     * olması kodun çalışmasına engel değildir ama biz.json olmasını istiyoruz.
     *
     * @param mesaj
     *            Mesaj
     */
    public GecersizDeger(String mesaj) {
        super(mesaj);
    }

    /**
     * javanın standart hata mesajları geldiğinde (mesela NumberFormatException)
     * buraya gelir
     *
     * @param mesaj
     *            Mesaj
     * @param sebep
     *            Hatanın neden kaynaklandığını verir
     */
    public GecersizDeger(String mesaj, Throwable sebep) {
        super(mesaj, sebep);
    }
}
