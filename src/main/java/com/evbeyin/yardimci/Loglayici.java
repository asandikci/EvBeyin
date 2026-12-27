package com.evbeyin.yardimci;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Sistem olaylarını dosyaya kaydeden ve istenilen adette son logu okuyan
 * yardımcı sınıf.
 */
public class Loglayici {

    private static final DateTimeFormatter ZAMAN_FORMATI = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Path logDosyasi;

    public Loglayici() {
        this("logs" + File.separator + "evbeyin.log");
    }

    public Loglayici(String dosyaYolu) {
        this.logDosyasi = Path.of(dosyaYolu);
    }

    /**
     * Mesajı tarih-saat bilgisiyle log dosyasına ekler.
     */
    public synchronized void logla(String mesaj) {
        String zaman = LocalDateTime.now().format(ZAMAN_FORMATI);
        String satir = String.format("[%s] %s%n", zaman, mesaj);

        try {
            if (logDosyasi.getParent() != null) {
                Files.createDirectories(logDosyasi.getParent());
            }
            Files.writeString(logDosyasi, satir, StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Log yazılamadı: " + e.getMessage());
        }
    }

    /**
     * Dosyadaki son adet kadar log kaydını döndürür.
     */
    public List<String> sonLoglariOku(int adet) {
        if (adet <= 0 || !Files.exists(logDosyasi)) {
            return List.of();
        }

        try {
            List<String> tumLoglar = Files.readAllLines(logDosyasi, StandardCharsets.UTF_8);
            int baslangic = Math.max(0, tumLoglar.size() - adet);
            return tumLoglar.subList(baslangic, tumLoglar.size());
        } catch (IOException e) {
            System.err.println("Loglar okunamadı: " + e.getMessage());
            return List.of();
        }
    }
}
