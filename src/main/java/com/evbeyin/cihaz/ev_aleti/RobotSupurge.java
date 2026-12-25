package com.evbeyin.cihaz.ev_aleti;

import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Şarj ve temizlik kontrolü olan akıllı robot süpürge.
 */
public class RobotSupurge extends EvAleti {

    public static final int MIN_SARJ = 0;
    public static final int MAX_SARJ = 100;

    private int sarjSeviyesi;
    private boolean temizlikYapiyor;

    /**
     * Yeni bir robot süpürge oluşturur.
     *
     * @param isim
     *            robot süpürge ismi
     */
    public RobotSupurge(String isim) {
        super(isim);
        this.sarjSeviyesi = MAX_SARJ;
        this.temizlikYapiyor = false;
    }

    /** Temizliği başlatır. */
    public void temizlikBaslat() {
        this.temizlikYapiyor = true;
        System.out.println(getIsim() + " temizliğe başladı.");
    }

    /** Temizliği durdurur. */
    public void temizlikDurdur() {
        this.temizlikYapiyor = false;
        System.out.println(getIsim() + " temizliği durdurdu.");
    }

    /** Cihazı tam şarj eder. */
    public void sarjEt() {
        this.sarjSeviyesi = MAX_SARJ;
        System.out.println(getIsim() + " şarj edildi. Şarj: %" + sarjSeviyesi);
    }

    /** Şarj seviyesini döndürür. */
    public int sarjSeviyesiGetir() {
        return sarjSeviyesi;
    }

    /** Temizlik yapılıp yapılmadığını döndürür. */
    public boolean temizlikYapiyorMu() {
        return temizlikYapiyor;
    }

    @Override
    protected void ozelKomutGonder(String komut) throws GecersizDeger, BaglantiHatasi {
        switch (komut) {
            case "temizle" -> temizlikBaslat();
            case "durdur" -> temizlikDurdur();
            case "sarj" -> sarjEt();
            default -> super.ozelKomutGonder(komut);
        }
    }

    @Override
    public String durumBildir() throws BaglantiHatasi, CihazTakilmasi {
        return super.durumBildir() + ", şarj: %" + sarjSeviyesi
                + (temizlikYapiyor ? ", temizlik yapıyor" : ", bekliyor");
    }
}
