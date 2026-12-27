package com.evbeyin.cihaz.ev_aleti;

import com.evbeyin.arayuz.SicaklikAyarlanabilir;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Sıcaklık ayarı yapılabilen akıllı buzdolabı.
 */
public class Buzdolabi extends EvAleti implements SicaklikAyarlanabilir {

    public static final double MIN_SICAKLIK = 1.0;
    public static final double MAX_SICAKLIK = 10.0;

    private double sicaklik;

    /**
     * Yeni bir buzdolabı oluşturur.
     *
     * @param isim
     *            buzdolabı ismi
     */
    public Buzdolabi(String isim) {
        super(isim);
        this.sicaklik = 4.0;
    }

    @Override
    public void sicaklikAyarla(double derece) throws GecersizDeger, BaglantiHatasi {
        sicaklikDogrula(derece);
        this.sicaklik = derece;
        System.out.println(getIsim() + " sıcaklığı " + sicaklik + " °C olarak ayarlandı.");
    }

    /**
     * Kayıtlı sıcaklık değerini sessizce yükler.
     *
     * @param derece
     *            sıcaklık değeri
     * @throws GecersizDeger
     *             sıcaklık aralık dışındaysa
     */
    public void durumYukle(double derece) throws GecersizDeger {
        sicaklikDogrula(derece);
        this.sicaklik = derece;
    }

    private void sicaklikDogrula(double derece) throws GecersizDeger {
        if (Double.isNaN(derece) || derece < MIN_SICAKLIK || derece > MAX_SICAKLIK) {
            throw new GecersizDeger(
                    "Sıcaklık " + MIN_SICAKLIK + " ile " + MAX_SICAKLIK + " arasında olmalıdır. Girilen: " + derece);
        }
    }

    @Override
    public double sicaklikGetir() {
        return sicaklik;
    }

    @Override
    protected void ozelKomutGonder(String komut) throws GecersizDeger, BaglantiHatasi {
        if (komut.startsWith("sicaklik ")) {
            try {
                sicaklikAyarla(Double.parseDouble(komut.substring("sicaklik ".length()).replace(',', '.').trim()));
            } catch (NumberFormatException e) {
                throw new GecersizDeger("Sıcaklık değeri sayı olmalıdır.", e);
            }
        } else {
            super.ozelKomutGonder(komut);
        }
    }

    @Override
    public String durumBildir() throws BaglantiHatasi, CihazTakilmasi {
        return super.durumBildir() + ", sıcaklık: " + sicaklik + " °C";
    }
}
