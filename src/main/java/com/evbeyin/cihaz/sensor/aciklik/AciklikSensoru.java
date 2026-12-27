package com.evbeyin.cihaz.sensor.aciklik;

import java.time.LocalDateTime;

import com.evbeyin.cihaz.sensor.Sensor;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;

/**
 * Kapı, pencere gibi açılıp kapanabilen noktaları izleyen sensörlerin sınıfı
 */
public class AciklikSensoru extends Sensor {

    private boolean acik;
    private LocalDateTime sonDegisimZamani;

    /**
     * Yeni bir sensör tanımlanırken kullanılacak olan constractor metod
     *
     * @param isim
     *            isim değişkenini tutan parametre
     */
    public AciklikSensoru(String isim) {
        super(isim);
        this.acik = false;
        this.sonDegisimZamani = null;
    }

    /**
     *
     * @return Açık olma durumu döndürülür
     */
    public boolean acikMi() {
        return acik;
    }

    /**
     * Yeni bir durum gerçekleşirse çalışıp durumu güncelleyen metod
     *
     * @param yeniDurum
     *            yeni durumu tutan parametre
     */
    public void durumGuncelle(boolean yeniDurum) {
        if (this.acik != yeniDurum) {
            this.acik = yeniDurum;
            this.sonDegisimZamani = LocalDateTime.now();
            if (yeniDurum) {
                alarmiTetikle("Açıklık algılandı!");
            }
        }
    }

    public LocalDateTime getSonDegisimZamani() {
        return sonDegisimZamani;
    }

    /**
     * Kayıtlı açıklık durumunu alarmı tetiklemeden yükler.
     *
     * @param acik
     *            açık olma durumu
     * @param sonDegisimZamani
     *            son değişim zamanı
     */
    public void durumYukle(boolean acik, LocalDateTime sonDegisimZamani) {
        this.acik = acik;
        this.sonDegisimZamani = sonDegisimZamani;
    }

    @Override
    public String sensorTuru() {
        return "Açıklık Sensörü";
    }

    @Override
    public boolean tetiklendiMi() {
        return aktifMi() && acik;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{isim='" + getIsim() + "', acik=" + acik + "}";
    }

    @Override
    public String durumBildir() throws BaglantiHatasi, CihazTakilmasi {
        String durum = aktifMi() ? "Aktif" : "Devre Dışı";
        String aciklik = acik ? "Açık" : "Kapalı";
        return String.format("%s - %s | Konum: %s", getIsim(), durum, aciklik);
    }
}
