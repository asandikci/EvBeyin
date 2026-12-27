package com.evbeyin.cihaz.ses;

import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;

/**
 * Akıllı kapı zili
 */
public class Zil extends SesSistemi {

    /**
     *
     * @param isim
     *            Zilin ismi üst sınıf olan SesSisteminden alınıyor
     */
    public Zil(String isim) {
        super(isim);
    }

    /**
     * Zil çalınıyor
     *
     * @throws BaglantiHatasi
     *             cihaza bğlanılamaması durumu
     * @throws CihazTakilmasi
     *             cihazın tekılması durumunda
     */
    public void caldir() throws BaglantiHatasi, CihazTakilmasi {
        if (!acikMi()) {
            ac();
        }
        System.out.println(getIsim() + ": Ding-Dong!");
    }
}
