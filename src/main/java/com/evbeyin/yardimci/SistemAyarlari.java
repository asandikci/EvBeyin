package com.evbeyin.yardimci;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.evbeyin.istisna.GecersizDeger;

/**
 * Sistem genelindeki enerji ayarlarını ve varsayılan güç değerlerini tutan
 * Singleton sınıfı.
 */
public final class SistemAyarlari {

    private static final double VARSAYILAN_GUC_WATT_DEGERI = 5.0;
    private static final double VARSAYILAN_ENERJI_BIRIM_FIYATI = 2.5;

    private static final Map<String, Double> VARSAYILAN_GUC_WATT;
    private static SistemAyarlari ornek;

    static {
        Map<String, Double> gucTablosu = new HashMap<>();
        gucTablosu.put("Abajur", 10.0);
        gucTablosu.put("TavanLambasi", 20.0);
        gucTablosu.put("Monitor", 35.0);
        gucTablosu.put("Televizyon", 100.0);
        gucTablosu.put("Hoparlor", 50.0);
        gucTablosu.put("Zil", 5.0);
        gucTablosu.put("BulasikMakinesi", 1800.0);
        gucTablosu.put("CamasirMakinesi", 2200.0);
        gucTablosu.put("Buzdolabi", 150.0);
        gucTablosu.put("Firin", 2500.0);
        gucTablosu.put("MikrodalgaFirini", 1200.0);
        gucTablosu.put("KahveMakinesi", 900.0);
        gucTablosu.put("Mikser", 400.0);
        gucTablosu.put("RobotSupurge", 50.0);
        gucTablosu.put("Klima", 1200.0);
        gucTablosu.put("Vantilator", 60.0);
        gucTablosu.put("Kombi", 120.0);
        gucTablosu.put("YogusmaliKombi", 110.0);
        gucTablosu.put("KapiSensoru", 1.0);
        gucTablosu.put("PencereSensoru", 1.0);
        gucTablosu.put("DumanSensoru", 1.0);
        gucTablosu.put("HareketSensoru", 1.0);
        gucTablosu.put("SuBaskiniSensoru", 1.0);
        VARSAYILAN_GUC_WATT = Collections.unmodifiableMap(gucTablosu);
    }

    private double enerjiBirimFiyati = VARSAYILAN_ENERJI_BIRIM_FIYATI;

    private SistemAyarlari() {
    }

    /**
     * Sınıfın tek örneğini döndürür.
     *
     * @return sistem ayarları örneği
     */
    public static synchronized SistemAyarlari getInstance() {
        if (ornek == null) {
            ornek = new SistemAyarlari();
        }
        return ornek;
    }

    /**
     * Cihaz türüne göre varsayılan gücü watt cinsinden döndürür.
     *
     * @param cihazTuru
     *            cihaz türü adı
     * @return varsayılan güç (watt)
     */
    public double varsayilanGucWatt(String cihazTuru) {
        if (cihazTuru == null || cihazTuru.isBlank()) {
            return VARSAYILAN_GUC_WATT_DEGERI;
        }
        return VARSAYILAN_GUC_WATT.getOrDefault(cihazTuru, VARSAYILAN_GUC_WATT_DEGERI);
    }

    /**
     * Enerji birim fiyatını döndürür.
     *
     * @return kWh başına fiyat
     */
    public double getEnerjiBirimFiyati() {
        return enerjiBirimFiyati;
    }

    /**
     * Enerji birim fiyatını doğrulayarak ayarlar.
     *
     * @param fiyat
     *            kWh başına fiyat
     * @throws GecersizDeger
     *             fiyat boşsa, sıfır veya negatifse ya da geçersiz sayıysa
     */
    public void setEnerjiBirimFiyati(Double fiyat) throws GecersizDeger {
        if (fiyat == null) {
            throw new GecersizDeger("Enerji birim fiyatı boş olamaz.");
        }
        if (Double.isNaN(fiyat) || Double.isInfinite(fiyat) || fiyat <= 0) {
            throw new GecersizDeger("Enerji birim fiyatı sıfırdan büyük olmalıdır. Girilen: " + fiyat);
        }
        this.enerjiBirimFiyati = fiyat;
    }
}
