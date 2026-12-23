package com.evbeyin.cihaz.ses;

import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Güvenlik ve acil durumlar için akıllı alarm sistemi
 */
public class Alarm extends SesSistemi {

    public static final int ALARM_SES_SEVIYESI = 100;
    private boolean aktif;

    /**
     *
     * @param isim
     *            Hoparlorün ismi üst sınıf olan SesSisteminden alınıyor
     */
    public Alarm(String isim) {
        super(isim);
        this.aktif = false;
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
        System.out.println("ALARM [" + getIsim() + "]: " + sebep);
    }

    /**
     * Alarmın durdurulması için bir metod
     * 
     * @throws BaglantiHatasi
     */
    public void sustur() throws BaglantiHatasi {
        this.aktif = false;
        sessizeAl();
        System.out.println(getIsim() + " alarmı susturuldu.");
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
