package com.evbeyin.cihaz.kilit;

import com.evbeyin.istisna.GecersizDeger;

/**
 * Oda kilidi.
 */
public class OdaKilidi extends Kilit {

    private boolean dolu;

    /** Varsayılan şifreyle oda kilidi oluşturur. */
    public OdaKilidi(String isim) throws GecersizDeger {
        this(isim, VARSAYILAN_SIFRE);
    }

    /** İsim ve şifreyle oda kilidi oluşturur. */
    public OdaKilidi(String isim, String sifre) throws GecersizDeger {
        super(isim, sifre);
        this.dolu = false;
    }

    @Override
    public String kilitTuru() {
        return "Oda Kilidi";
    }

    @Override
    protected void kilitDurumuDegisti(boolean kilitli) {
        System.out.println(getIsim() + (kilitli ? " kilitlendi." : " açıldı."));
    }

    /** Oda dolu mu? */
    public boolean doluMu() {
        return dolu;
    }

    /** Oda doluluk durumunu ayarlar. */
    public void doluAyarla(boolean dolu) {
        this.dolu = dolu;
    }

    @Override
    public String toString() {
        return (
            "OdaKilidi{isim='" +
            getIsim() +
            "', kilitli=" +
            kilitliMi() +
            ", dolu=" +
            dolu +
            "}"
        );
    }
}
