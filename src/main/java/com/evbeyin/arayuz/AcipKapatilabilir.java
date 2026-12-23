package com.evbeyin.arayuz;

import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;

/**
 * Açılıp kapatılabilen tüm akıllı ev cihazları için temel arayüz.
 */
public interface AcipKapatilabilir {

    /**
     * Cihazı açar.
     *
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz donanımsal veya yazılımsal olarak yanıt vermezse
     */
    void ac() throws BaglantiHatasi, CihazTakilmasi;

    /**
     * Cihazı kapatır.
     *
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz donanımsal veya yazılımsal olarak yanıt vermezse
     */
    void kapat() throws BaglantiHatasi, CihazTakilmasi;

    /**
     * Cihazın o an açık olup olmadığını döndürür.
     *
     * @return cihaz açıksa true, kapalıysa false
     */
    boolean acikMi();
}