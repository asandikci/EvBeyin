package com.evbeyin.yardimci;

import java.util.List;

import com.evbeyin.arayuz.AcipKapatilabilir;
import com.evbeyin.cihaz.kilit.Kilit;
import com.evbeyin.cihaz.sensor.Sensor;
import com.evbeyin.cihaz.temel.AkilliCihaz;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Cihazların durumuna göre tahmini enerji tüketimini hesaplar.
 */
public final class EnerjiHesaplayici {

    private EnerjiHesaplayici() {
    }

    /**
     * Cihazın anlık tahmini gücünü watt cinsinden döndürür.
     *
     * @param cihaz
     *            enerji tüketimi hesaplanacak cihaz
     * @return tahmini güç (watt)
     * @throws GecersizDeger
     *             cihaz boşsa
     */
    public static double anlikGucWatt(AkilliCihaz cihaz) throws GecersizDeger {
        if (cihaz == null) {
            throw new GecersizDeger("Cihaz boş olamaz.");
        }
        if (cihaz instanceof Kilit) {
            return 2.0;
        }
        boolean calisiyor;
        if (cihaz instanceof Sensor sensor) {
            calisiyor = sensor.aktifMi();
        } else if (cihaz instanceof AcipKapatilabilir acKapa) {
            calisiyor = acKapa.acikMi();
        } else {
            calisiyor = false;
        }
        if (!calisiyor) {
            return 0.0;
        }
        return switch (cihaz.getClass().getSimpleName()) {
            case "Abajur" -> 10.0;
            case "TavanLambasi" -> 20.0;
            case "Monitor" -> 35.0;
            case "Televizyon" -> 100.0;
            case "Hoparlor" -> 50.0;
            case "Zil" -> 5.0;
            case "BulasikMakinesi" -> 1800.0;
            case "CamasirMakinesi" -> 2200.0;
            case "Buzdolabi" -> 150.0;
            case "Firin" -> 2500.0;
            case "MikrodalgaFirini" -> 1200.0;
            case "KahveMakinesi" -> 900.0;
            case "Mikser" -> 400.0;
            case "RobotSupurge" -> 50.0;
            case "Klima" -> 1200.0;
            case "Vantilator" -> 60.0;
            case "Kombi" -> 120.0;
            case "YogusmaliKombi" -> 110.0;
            case "KapiSensoru", "PencereSensoru", "DumanSensoru", "HareketSensoru", "SuBaskiniSensoru" -> 1.0;
            default -> 5.0;
        };
    }

    /**
     * Cihazın bir saatlik tahmini tüketimini kWh cinsinden döndürür.
     *
     * @param cihaz
     *            cihaz
     * @return saatlik tüketim (kWh)
     * @throws GecersizDeger
     *             cihaz boşsa
     */
    public static double saatlikTuketimKwh(AkilliCihaz cihaz) throws GecersizDeger {
        return anlikGucWatt(cihaz) / 1000.0;
    }

    /**
     * Cihazın verilen süre için tahmini tüketimini kWh cinsinden döndürür.
     *
     * @param cihaz
     *            cihaz
     * @param saat
     *            çalışma süresi (saat)
     * @return tüketim (kWh)
     * @throws GecersizDeger
     *             cihaz boşsa veya süre negatifse
     */
    public static double tuketimKwh(AkilliCihaz cihaz, double saat) throws GecersizDeger {
        if (Double.isNaN(saat) || Double.isInfinite(saat) || saat < 0) {
            throw new GecersizDeger("Süre sıfır veya pozitif olmalıdır. Girilen: " + saat);
        }
        return saatlikTuketimKwh(cihaz) * saat;
    }

    /**
     * Listedeki cihazların toplam tahmini tüketimini kWh cinsinden döndürür.
     *
     * @param cihazlar
     *            cihaz listesi
     * @param saat
     *            çalışma süresi (saat)
     * @return toplam tüketim (kWh)
     * @throws GecersizDeger
     *             liste boşsa, cihaz boşsa veya süre negatifse
     */
    public static double toplamTuketimKwh(List<AkilliCihaz> cihazlar, double saat) throws GecersizDeger {
        if (cihazlar == null) {
            throw new GecersizDeger("Cihaz listesi boş olamaz.");
        }
        double toplam = 0.0;
        for (AkilliCihaz cihaz : cihazlar) {
            toplam += tuketimKwh(cihaz, saat);
        }
        return toplam;
    }
}
