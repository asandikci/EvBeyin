package com.evbeyin.gorev;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.evbeyin.cihaz.temel.AkilliCihaz;
import com.evbeyin.istisna.GecersizDeger;
import com.evbeyin.yardimci.EnerjiHesaplayici;
import com.evbeyin.yardimci.Loglayici;
import com.evbeyin.yonetici.CihazYoneticisi;

/**
 * Cihazların enerji tüketim raporunu ayrı bir thread üzerinde dosyaya yazan
 * görev.
 */
public class EnerjiRaporuGorevi implements Runnable {

    private static final DateTimeFormatter ZAMAN_FORMATI = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CihazYoneticisi cihazYoneticisi;
    private final Loglayici loglayici;

    public EnerjiRaporuGorevi(CihazYoneticisi cihazYoneticisi, Loglayici loglayici) {
        this.cihazYoneticisi = cihazYoneticisi;
        this.loglayici = loglayici;
    }

    @Override
    public void run() {
        String klasorYolu = "raporlar";
        File klasor = new File(klasorYolu);
        if (!klasor.exists()) {
            klasor.mkdirs();
        }

        String dosyaYolu = klasorYolu + File.separator + "enerji-raporu.txt";
        List<AkilliCihaz> cihazlar = cihazYoneticisi.cihazlariAl();

        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(dosyaYolu, StandardCharsets.UTF_8))) {
            yazici.write("=== Ev Beyin Enerji Tüketim Raporu ===");
            yazici.newLine();
            yazici.write("Tarih: " + LocalDateTime.now().format(ZAMAN_FORMATI));
            yazici.newLine();
            yazici.newLine();

            double toplamSaatlik = 0.0;
            for (AkilliCihaz cihaz : cihazlar) {
                double watt = EnerjiHesaplayici.anlikGucWatt(cihaz);
                double kwh = EnerjiHesaplayici.saatlikTuketimKwh(cihaz);
                toplamSaatlik += kwh;
                yazici.write(String.format("- %s [%s]: %.1f W (%.3f kWh/saat)", cihaz.getIsim(),
                        cihaz.getClass().getSimpleName(), watt, kwh));
                yazici.newLine();
            }

            yazici.newLine();
            yazici.write(String.format("Toplam: %.3f kWh/saat | %.3f kWh/gün", toplamSaatlik, toplamSaatlik * 24));
            yazici.newLine();

            loglayici.logla("Enerji raporu dosyaya yazıldı: " + dosyaYolu);
            System.out.println("Enerji raporu oluşturuldu: " + dosyaYolu);
        } catch (IOException | GecersizDeger e) {
            System.err.println("Enerji raporu oluşturulamadı: " + e.getMessage());
            loglayici.logla("Enerji raporu hatası: " + e.getMessage());
        }
    }
}
