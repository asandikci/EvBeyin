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
}
