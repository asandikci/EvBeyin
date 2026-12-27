package com.evbeyin.arayuz;

import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;

/**
 * Durumunu bildirebilen tüm akıllı ev cihazları için temel arayüz.
 */
public interface DurumBildirebilir {
    /**
     * Cihazın o anki durumunu metin olarak döndürür.
     *
     * @return cihazın durum bilgisi
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz donanımsal veya yazılımsal olarak yanıt vermezse
     */
    String durumBildir() throws BaglantiHatasi, CihazTakilmasi;

    /**
     * Cihazın çevrim içi olup olmadığını döndürür. Varsayılan olarak çevrim içidir.
     *
     * @return cihaz çevrim içiyse true, değilse false
     */
    default boolean cevrimiciMi() {
        return true;
    }

    /**
     * Cihazın çevrim içi durumuna göre kısa bir etiket döndürür.
     *
     * @return çevrim içi/çevrim dışı etiketi
     */
    default String durumEtiketi() {
        return cevrimiciMi() ? "Çevrim içi" : "Çevrim dışı";
    }
}
