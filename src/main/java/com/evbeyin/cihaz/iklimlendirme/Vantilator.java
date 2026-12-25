package com.evbeyin.cihaz.iklimlendirme;

import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Hız ayarı yapılabilen akıllı vantilatör.
 */
public class Vantilator extends Iklimlendirme {

    public static final int MIN_HIZ = 1;
    public static final int MAX_HIZ = 3;

    private int hiz;

    /**
     * Yeni bir vantilatör oluşturur.
     *
     * @param isim
     *            vantilatör ismi
     */
    public Vantilator(String isim) {
        super(isim);
        this.hiz = MIN_HIZ;
    }

    /**
     * Vantilatörün hızını ayarlar.
     *
     * @param hiz
     *            yeni hız seviyesi
     * @throws GecersizDeger
     *             hız aralık dışındaysa
     */
    public void hizAyarla(int hiz) throws GecersizDeger {
        hizDogrula(hiz);
        this.hiz = hiz;
        System.out.println(getIsim() + " hızı " + hiz + " olarak ayarlandı.");
    }

    /**
     * Kayıtlı hız seviyesini sessizce yükler.
     *
     * @param hiz
     *            hız seviyesi
     * @throws GecersizDeger
     *             hız aralık dışındaysa
     */
    public void durumYukle(int hiz) throws GecersizDeger {
        hizDogrula(hiz);
        this.hiz = hiz;
    }

    private void hizDogrula(int hiz) throws GecersizDeger {
        if (hiz < MIN_HIZ || hiz > MAX_HIZ) {
            throw new GecersizDeger("Hız " + MIN_HIZ + " ile " + MAX_HIZ + " arasında olmalıdır. Girilen: " + hiz);
        }
    }

    /** Mevcut hız seviyesini döndürür. */
    public int hizGetir() {
        return hiz;
    }

    @Override
    protected void ozelKomutGonder(String komut) throws GecersizDeger, BaglantiHatasi {
        if (komut.startsWith("hiz ")) {
            try {
                hizAyarla(Integer.parseInt(komut.substring("hiz ".length()).trim()));
            } catch (NumberFormatException e) {
                throw new GecersizDeger("Hız değeri sayı olmalıdır.", e);
            }
        } else {
            super.ozelKomutGonder(komut);
        }
    }

    @Override
    public String durumBildir() throws BaglantiHatasi, CihazTakilmasi {
        return super.durumBildir() + ", hız: " + hiz;
    }
}
