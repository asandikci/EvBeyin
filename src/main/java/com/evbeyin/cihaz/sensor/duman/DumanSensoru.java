package com.evbeyin.cihaz.sensor.duman;

import com.evbeyin.cihaz.sensor.Sensor;

/**
 * Duman algılandığında alarmı tetikleyen sensör
 */
public class DumanSensoru extends Sensor {

    private boolean dumanAlgilandi;

    /**
     * Yeni bir sensör tanımlanırken kullanılacak olan constractor metod
     *
     * @param isim
     *            isim değişkenini tutan parametre
     */
    public DumanSensoru(String isim) {
        super(isim);
        this.dumanAlgilandi = false;
    }

    /**
     * duman durumunu güncelleyip alarmı tetikleyecek metod
     *
     * @param algilandi
     *            algılanma durumunu tutan parametre
     */
    public void dumanDurumuGuncelle(boolean algilandi) {
        this.dumanAlgilandi = algilandi;
        if (algilandi) {
            alarmiTetikle("Duman algılandı!");
        }
    }

    /**
     * Duman algılanma durumunu döndürür.
     *
     * @return duman algılandıysa true
     */
    public boolean dumanAlgilandiMi() {
        return dumanAlgilandi;
    }

    /**
     * Kayıtlı duman durumunu alarmı tetiklemeden yükler.
     *
     * @param algilandi
     *            algılanma durumu
     */
    public void durumYukle(boolean algilandi) {
        this.dumanAlgilandi = algilandi;
    }

    @Override
    public String sensorTuru() {
        return "Duman Sensörü";
    }

    @Override
    public boolean tetiklendiMi() {
        return aktifMi() && dumanAlgilandi;
    }
}
