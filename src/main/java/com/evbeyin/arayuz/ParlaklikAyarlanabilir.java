package com.evbeyin.arayuz;

import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Parlaklık seviyesi ayarlanabilen cihazlar için temel arayüz.
 */
public interface ParlaklikAyarlanabilir {

    /*
     * Cihaz eğer ilk kez açılıyorsa varsayılan parlaklığı 50 yapalım. Bu sayede
     * cihaz ilk açıldığında 0 gibi kullanıcı deneyimini kötü etkileyen bir durum
     * engellenmiş olur.
     */
    int VARSAYILAN_PARLAKLIK = 50;
    int MIN_PARLAKLIK = 0;
    int MAX_PARLAKLIK = 100;

    /**
     * Cihazın parlaklık seviyesini ayarlar.
     *
     * @param seviye
     *            0 ile 100 arasında parlaklık değeri
     * @throws GecersizDeger
     *             seviye 0 ile 100 aralığı dışındaysa veya sayı dışı bir değer
     *             girişi olmuşsa
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     */
    void parlaklikAyarla(int seviye) throws GecersizDeger, BaglantiHatasi;

    /**
     * Cihazın mevcut parlaklık seviyesini döndürür.
     *
     * @return mevcut parlaklık değeri (0-100)
     */
    int parlaklikGetir();

    /**
     * Mevcut parlaklığı verilen adım kadar artırır.
     *
     * @param adim
     *            artırılacak parlaklık miktarı
     * @throws GecersizDeger
     *             adım negatifse
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     */
    default void parlakligiArtir(int adim) throws GecersizDeger, BaglantiHatasi {
        if (adim < 0) {
            throw new GecersizDeger("Parlaklık artış adımı negatif olamaz: " + adim);
        }
        parlaklikAyarla(Math.min(MAX_PARLAKLIK, parlaklikGetir() + adim));
    }
}
