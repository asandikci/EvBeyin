package com.evbeyin.arayuz;

import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Ağ üzerinden uzaktan komut alabilen ve bağlantı durumu izlenebilen cihazlar
 * için temel arayüz.
 */
public interface UzaktanKontrolEdilebilir {

    /**
     * Cihazın ağ kontrol bağlantısının aktif olup olmadığını döndürür
     *
     * @return bağlıysa true değilse false
     */
    boolean bagliMi();

    /**
     * Cihaza uzaktan bir komut gönderir
     *
     * @param komut
     *            uygulanacak komut metnini tutan parametre
     * @throws BaglantiHatasi
     *             cihaz çevrim dışıysa veya iletişim kurulamazsa
     * @throws GecersizDeger
     *             komut boşsa veya cihaz tarafından desteklenmiyorsa
     */
    void uzaktanKomutGonder(String komut) throws BaglantiHatasi, GecersizDeger;

    /**
     * Cihazın ağ bağlantı durumunu ayarlar.
     *
     * @param bagli
     *            bağlı olma durumu
     */
    void baglantiDurumuAyarla(boolean bagli);
}
