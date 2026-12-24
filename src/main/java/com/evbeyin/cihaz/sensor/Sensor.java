package com.evbeyin.cihaz.sensor;

import com.evbeyin.cihaz.ses.Alarm;
import com.evbeyin.cihaz.temel.AkilliCihaz;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Tüm sensör sınıfları için ortak sınıf
 */
public abstract class Sensor extends AkilliCihaz {

    private Alarm bagliAlarm;
    private boolean aktif;

    /**
     * Yeni bir sensör tanımlanırken kullanılacak olan constractor metod
     *
     * @param isim
     *            isim değişkenini tutan parametre
     */
    public Sensor(String isim) {
        super(isim);
        this.aktif = true;
    }

    /**
     *
     * @return Aktiflik durumu döndürülür
     */
    public boolean aktifMi() {
        return aktif;
    }

    /**
     * Alarm aktifleştirilir
     */
    public void aktifEt() {
        this.aktif = true;
    }

    /**
     * Alarm devre dışı bırakılır
     */
    public void devreDisiBirak() {
        this.aktif = false;
    }

    public void alarmBagla(Alarm alarm) {
        this.bagliAlarm = alarm;
    }

    /**
     * Sensör tetiklendiğinde alarmı da tetikliyoruz
     *
     * @param sebep
     *            tetiklenmeye neden olan sebep parametresi
     */
    protected void alarmiTetikle(String sebep) {
        if (aktif && bagliAlarm != null) {
            try {
                bagliAlarm.tetikle(getIsim() + ": " + sebep);
            } catch (GecersizDeger | BaglantiHatasi e) {
                System.err.println("Alarm tetiklenemedi: " + e.getMessage());
            }
        }
    }

    /**
     * Çalışan alarmı susturma metodu
     */
    public void alarmiSustur() {
        if (bagliAlarm != null && bagliAlarm.aktifMi()) {
            try {
                bagliAlarm.sustur();
            } catch (BaglantiHatasi e) {
                System.err.println("Alarm susturulamadı: " + e.getMessage());
            }
        }
    }

    /**
     * Sensörün mevcut durumda bir olay algılayıp algılamadığını döndürür
     */
    public abstract boolean tetiklendiMi();

    @Override
    public String durumBildir() throws BaglantiHatasi, CihazTakilmasi {
        String durum = aktif ? "Aktif" : "Devre Dışı";
        String uyari = tetiklendiMi() ? " | UYARI: Tetiklendi!" : " | Normal";
        return String.format("%s - %s%s", getIsim(), durum, uyari);
    }
}
