package com.evbeyin.cihaz.sensor.su_baskini;

import com.evbeyin.cihaz.sensor.Sensor;

/**
 * Su kaçağı veya baskını algılandığında bağlı alarmı tetikleyen sensör.
 */
public class SuBaskiniSensoru extends Sensor {

    private boolean suAlgilandi;

    /**
     * Yeni bir sensör tanımlanırken kullanılacak olan constractor metod
     *
     * @param isim
     *            isim değişkenini tutan parametre
     */
    public SuBaskiniSensoru(String isim) {
        super(isim);
        this.suAlgilandi = false;
    }

    /**
     * Su durumunu güncelleyip alarmı tetikleyen metod
     *
     * @param algilandi
     *            algılanma durumunu tutan parametre
     */
    public void suDurumuGuncelle(boolean algilandi) {
        this.suAlgilandi = algilandi;
        if (algilandi) {
            alarmiTetikle("Su baskını algılandı!");
        }
    }

    @Override
    public boolean tetiklendiMi() {
        return aktifMi() && suAlgilandi;
    }
}
