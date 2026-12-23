package com.evbeyin.cihaz.aydinlatma;

import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Gece modu özelliğine sahip akıllı abajur.
 */
public class Abajur extends AydinlatmaCihazi {

    public static final int GECE_MODU_PARLAKLIK = 15;

    /**
     * @param isim
     *            Abajurun ismi üst sınıf olan AydinlatmaCihazinden alınıyor
     */
    public Abajur(String isim) {
        super(isim);
    }

    public void geceModuAc() throws GecersizDeger, BaglantiHatasi {
        parlaklikAyarla(GECE_MODU_PARLAKLIK);
        System.out.println(getIsim() + " gece moduna alındı.");
    }
}