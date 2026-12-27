package com.evbeyin.arayuz;

import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Hedef sıcaklığı ayarlanabilen cihazlar iklimlendirme cihazları, fırın,
 * buzdolabı için temel arayüz Her cihaz kendi geçerli sıcaklık aralığını
 * belirleyebilir
 */
public interface SicaklikAyarlanabilir {

    /**
     * Cihazın hedef sıcaklığını ayarlar
     *
     * @param derece
     *            hedeflenen sıcaklık değeri
     * @throws GecersizDeger
     *             sıcaklık cihazın desteklediği aralık dışındaysa
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     */
    void sicaklikAyarla(double derece) throws GecersizDeger, BaglantiHatasi;

    /**
     * Cihazın ayarlanmış hedef sıcaklığını döndürür
     *
     * @return mevcut hedef sıcaklık
     */
    double sicaklikGetir();

    /**
     * Verilen ölçümün hedef sıcaklığa yakın olup olmadığını döndürür.
     *
     * @param olcum
     *            ölçülen sıcaklık
     * @return hedefe 0.5 derece toleransla yakınsa true
     */
    default boolean hedefSicakliktaMi(double olcum) {
        return Math.abs(sicaklikGetir() - olcum) <= 0.5;
    }
}
