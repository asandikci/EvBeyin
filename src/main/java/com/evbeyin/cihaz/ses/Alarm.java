package com.evbeyin.cihaz.ses;

import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.GecersizDeger;
import com.evbeyin.yardimci.Loglayici;

/**
 * Sensörler tetiklendiğinde çalışan alarm sınıfı
 */
public class Alarm extends SesSistemi {

    public static final int ALARM_SES_SEVIYESI = 100;
    private boolean aktif;
    private Loglayici loglayici;

    /**
     *
     * @param isim
     *            Alarmın ismi üst sınıf olan SesSisteminden alınıyor
     */
    public Alarm(String isim) {
        super(isim);
        this.aktif = false;
        this.loglayici = null;
    }

    public void loglayiciBagla(Loglayici loglayici) {
        this.loglayici = loglayici;
    }

    /**
     * Sensörden gelen veriyi mesaj olarak yazdıran metod
     *
     * @param sebep
     *            Alarmın tetiklenmesine neden olan sebebi tutan parametre
     * @throws GecersizDeger
     *             Hatalı bir sebep olması durumuna karşı
     * @throws BaglantiHatasi
     *             cihaza bağlanılamaması durumunda
     */
    public void tetikle(String sebep) throws GecersizDeger, BaglantiHatasi {
        this.aktif = true;
        sesAyarla(ALARM_SES_SEVIYESI);
        String mesaj = "ALARM [" + getIsim() + "]: " + sebep;
        System.out.println(mesaj);
        if (loglayici != null) {
            loglayici.logla(mesaj);
        }
    }

    /**
     * Alarmın durdurulması için bir metod
     *
     * @throws BaglantiHatasi
     */
    public void sustur() throws BaglantiHatasi {
        this.aktif = false;
        sessizeAl();
        String mesaj = getIsim() + " alarmı susturuldu.";
        System.out.println(mesaj);
        if (loglayici != null) {
            loglayici.logla(mesaj);
        }
    }

    /**
     * Alarmın aktifliğini kontrol eden metod
     *
     * @return aktiflik durumunu döndürür
     */
    public boolean aktifMi() {
        return aktif;
    }
}
