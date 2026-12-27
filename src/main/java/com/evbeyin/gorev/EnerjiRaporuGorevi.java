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
import com.evbeyin.yardimci.SistemAyarlari;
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

            double birimFiyat = SistemAyarlari.getInstance().getEnerjiBirimFiyati();
            double gunlukMaliyet = toplamSaatlik * 24 * birimFiyat;
            yazici.write(String.format("Enerji birim fiyatı: %.2f TL/kWh | Tahmini günlük maliyet: %.2f TL", birimFiyat,
                    gunlukMaliyet));
            yazici.newLine();
            yazici.newLine();

            yazici.write("--- Cihaz Enerji Tablosu ---");
            yazici.newLine();
            String[] basliklar = {"Cihaz", "Tür", "Güç (W)", "kWh/saat", "Profil"};
            String[][] satirlar = new String[cihazlar.size() + 1][basliklar.length];
            satirlar[0] = basliklar;
            for (int i = 0; i < cihazlar.size(); i++) {
                AkilliCihaz cihaz = cihazlar.get(i);
                satirlar[i + 1][0] = cihaz.getIsim();
                satirlar[i + 1][1] = cihaz.getClass().getSimpleName();
                satirlar[i + 1][2] = String.format("%.1f", EnerjiHesaplayici.anlikGucWatt(cihaz));
                satirlar[i + 1][3] = String.format("%.3f", EnerjiHesaplayici.saatlikTuketimKwh(cihaz));
                satirlar[i + 1][4] = cihaz.enerjiProfili();
            }
            for (int i = 0; i < satirlar.length; i++) {
                for (int j = 0; j < satirlar[i].length; j++) {
                    yazici.write(String.format("%-18s", satirlar[i][j]));
                }
                yazici.newLine();
            }

            loglayici.logla("Enerji raporu dosyaya yazıldı: " + dosyaYolu);
            System.out.println("Enerji raporu oluşturuldu: " + dosyaYolu);
        } catch (IOException | GecersizDeger e) {
            System.err.println("Enerji raporu oluşturulamadı: " + e.getMessage());
            loglayici.logla("Enerji raporu hatası: " + e.getMessage());
        }
    }
}
