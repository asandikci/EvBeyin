package com.evbeyin.cihaz.sensor;

import java.time.LocalDateTime;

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
    private final SensorKaydi kaydi = new SensorKaydi();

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

    /** Sensörün olay kaydını döndürür. */
    public SensorKaydi kaydiAl() {
        return kaydi;
    }

    /**
     * Sensöre ait yeni bir olay kaydı ekler.
     *
     * @param aciklama
     *            olay açıklaması
     * @param tetiklendi
     *            tetiklenme durumu
     */
    public void kayitEkle(String aciklama, boolean tetiklendi) {
        kaydi.ekle(new SensorVerisi(aciklama, tetiklendi, LocalDateTime.now()));
    }

    /**
     * Hazır bir sensör verisini kayda ekler.
     *
     * @param veri
     *            eklenecek veri
     */
    public void kayitEkle(SensorVerisi veri) {
        kaydi.ekle(veri);
    }

    /**
     * Kayıtlı aktiflik durumunu sessizce yükler.
     *
     * @param aktif
     *            aktif olma durumu
     */
    public void aktiflikYukle(boolean aktif) {
        this.aktif = aktif;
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

    /**
     * Sensörün türünü döndürür.
     *
     * @return sensör türü
     */
    public abstract String sensorTuru();

    @Override
    public String cihazTuru() {
        return sensorTuru();
    }

    @Override
    public String enerjiProfili() {
        return "Düşük";
    }

    @Override
    public String durumBildir() throws BaglantiHatasi, CihazTakilmasi {
        String durum = aktif ? "Aktif" : "Devre Dışı";
        String uyari = tetiklendiMi() ? " | UYARI: Tetiklendi!" : " | Normal";
        return String.format("%s - %s%s", getIsim(), durum, uyari);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{isim='" + getIsim() + "', aktif=" + aktif + "}";
    }
}
