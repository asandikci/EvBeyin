package com.evbeyin.arayuz;

import java.time.LocalDateTime;

/**
 * Ortamdaki hareketi algılayabilen cihazlar ve sensörler için temel arayüz
 */
public interface HareketAlgilayabilir {

    /**
     * Bir hareket algılanıp algılanmadığını döndüren metod
     *
     * @return hareket varsa true, yoksa false
     */
    boolean hareketVarMi();

    /**
     * En son hareketin algılandığı tarih ve saat bilgisini döndürür
     *
     * @return son hareket zamanı hiç hareket algılanmadıysa null
     */
    LocalDateTime sonHareketZamani();

    /**
     * Son 24 saat içinde hareket algılanıp algılanmadığını döndürür.
     *
     * @return son 24 saatte hareket varsa true
     */
    default boolean son24SaatteHareketVarMi() {
        LocalDateTime sonHareket = sonHareketZamani();
        return sonHareket != null && sonHareket.isAfter(LocalDateTime.now().minusHours(24));
    }
}
