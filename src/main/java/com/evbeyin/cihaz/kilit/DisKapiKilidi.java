package com.evbeyin.cihaz.kilit;

import com.evbeyin.istisna.GecersizDeger;

/**
 * Dış kapı kilidi.
 */
public class DisKapiKilidi extends Kilit {

    private boolean otomatikKilit;

    /** Varsayılan şifreyle dış kapı kilidi oluşturur. */
    public DisKapiKilidi(String isim) throws GecersizDeger {
        this(isim, VARSAYILAN_SIFRE);
    }

    /** İsim ve şifreyle dış kapı kilidi oluşturur. */
    public DisKapiKilidi(String isim, String sifre) throws GecersizDeger {
        super(isim, sifre);
        this.otomatikKilit = true;
    }

    @Override
    public String kilitTuru() {
        return "Dış Kapı Kilidi";
    }

    @Override
    protected void kilitDurumuDegisti(boolean kilitli) {
        System.out.println(getIsim() + (kilitli ? " kilitlendi." : " açıldı."));
    }

    /** Otomatik kilit açık mı? */
    public boolean otomatikKilitMi() {
        return otomatikKilit;
    }

    /** Otomatik kilidi ayarlar. */
    public void otomatikKilitAyarla(boolean otomatikKilit) {
        this.otomatikKilit = otomatikKilit;
    }

    @Override
    public String toString() {
        return (
            "DisKapiKilidi{isim='" +
            getIsim() +
            "', kilitli=" +
            kilitliMi() +
            ", otomatikKilit=" +
            otomatikKilit +
            "}"
        );
    }
}
