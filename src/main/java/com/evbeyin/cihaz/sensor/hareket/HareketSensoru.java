package com.evbeyin.cihaz.sensor.hareket;

import java.time.LocalDateTime;

import com.evbeyin.arayuz.HareketAlgilayabilir;
import com.evbeyin.cihaz.sensor.Sensor;

/**
 * Ortamda hareket algılandığında alarmı tetikleyen sensör
 */
public class HareketSensoru extends Sensor implements HareketAlgilayabilir {

    private boolean hareketVar;
    private LocalDateTime sonHareketZamani;

    /**
     * Yeni bir sensör tanımlanırken kullanılacak olan constractor metod
     *
     * @param isim
     *            isim değişkenini tutan parametre
     */
    public HareketSensoru(String isim) {
        super(isim);
        this.hareketVar = false;
        this.sonHareketZamani = null;
    }

    /**
     * Hareket durumunu güncelleyip alarmı tetikleyen metod
     *
     * @param algilandi
     *            algılanma durumunu tutan parametre
     */
    public void hareketDurumuGuncelle(boolean algilandi) {
        this.hareketVar = algilandi;
        if (algilandi) {
            this.sonHareketZamani = LocalDateTime.now();
            alarmiTetikle("Hareket algılandı!");
        }
    }

    @Override
    public boolean hareketVarMi() {
        return hareketVar;
    }

    @Override
    public LocalDateTime sonHareketZamani() {
        return sonHareketZamani;
    }

    /**
     * Kayıtlı hareket durumunu alarmı tetiklemeden yükler.
     *
     * @param hareketVar
     *            hareket algılanma durumu
     * @param sonHareketZamani
     *            son hareket zamanı
     */
    public void durumYukle(boolean hareketVar, LocalDateTime sonHareketZamani) {
        this.hareketVar = hareketVar;
        this.sonHareketZamani = sonHareketZamani;
    }

    @Override
    public String sensorTuru() {
        return "Hareket Sensörü";
    }

    @Override
    public boolean tetiklendiMi() {
        return aktifMi() && hareketVar;
    }
}
