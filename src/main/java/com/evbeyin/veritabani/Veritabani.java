package com.evbeyin.veritabani;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.evbeyin.cihaz.temel.AkilliCihaz;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Cihaz verilerini JSON veya XML dosyasında saklayan mini veritabanı.
 */
public class Veritabani {

    private static final DateTimeFormatter YEDEK_ZAMAN_FORMATI = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final Path dosyaYolu;
    private final VeriDeposu depo;

    private Veritabani(Path dosyaYolu, VeriDeposu depo) {
        this.dosyaYolu = dosyaYolu;
        this.depo = depo;
    }

    /**
     * Dosya uzantısına göre JSON veya XML veritabanı oluşturur.
     *
     * @param dosyaYolu
     *            veritabanı dosyası yolu
     * @return veritabanı
     * @throws GecersizDeger
     *             uzantı desteklenmiyorsa
     */
    public static Veritabani olustur(String dosyaYolu) throws GecersizDeger {
        if (dosyaYolu == null || dosyaYolu.isBlank()) {
            throw new GecersizDeger("Veritabanı dosya yolu boş olamaz.");
        }
        String kucukYol = dosyaYolu.toLowerCase(Locale.ROOT);
        Path yol = Path.of(dosyaYolu);
        if (kucukYol.endsWith(".json")) {
            return new Veritabani(yol, new JsonVeriDeposu());
        }
        if (kucukYol.endsWith(".xml")) {
            return new Veritabani(yol, new XmlVeriDeposu());
        }
        throw new GecersizDeger(
                "Desteklenmeyen veritabanı uzantısı ('" + dosyaYolu + "'). Sadece .json veya .xml kullanın.");
    }

    /**
     * Dosyadaki cihazları okur; dosya yoksa boş liste döndürür.
     *
     * @return cihaz listesi
     * @throws GecersizDeger
     *             dosya, içerik veya cihaz isimleri geçersizse
     */
    public List<AkilliCihaz> cihazlariYukle() throws GecersizDeger {
        List<AkilliCihaz> cihazlar = CihazDonusturucu.cihazlaraCevir(depo.oku(dosyaYolu));
        Set<String> isimler = new HashSet<>();
        for (AkilliCihaz cihaz : cihazlar) {
            String anahtar = cihaz.getIsim().toLowerCase(Locale.ROOT);
            if (!isimler.add(anahtar)) {
                throw new GecersizDeger("Veritabanında yinelenen cihaz ismi: " + cihaz.getIsim());
            }
        }
        return cihazlar;
    }

    /**
     * Cihazları dosyaya yazar.
     *
     * @param cihazlar
     *            kaydedilecek cihazlar
     * @throws GecersizDeger
     *             yazma sırasında hata oluşursa
     */
    public void cihazlariKaydet(List<AkilliCihaz> cihazlar) throws GecersizDeger {
        depo.yaz(dosyaYolu, CihazDonusturucu.kayitlaraCevir(cihazlar));
    }

    /**
     * Bozuk veritabanı dosyasını zaman damgalı bir yedek dosyaya taşır.
     *
     * @return yedeklenen dosyanın yolu, taşınamadıysa null
     */
    public Path bozukDosyayiYedekle() {
        if (!Files.exists(dosyaYolu)) {
            return null;
        }
        String zaman = LocalDateTime.now().format(YEDEK_ZAMAN_FORMATI);
        Path yedek = dosyaYolu.resolveSibling(dosyaYolu.getFileName() + "." + zaman + ".bozuk");
        try {
            Files.move(dosyaYolu, yedek, StandardCopyOption.REPLACE_EXISTING);
            return yedek;
        } catch (IOException e) {
            System.err.println("Bozuk veritabanı dosyası yedeklenemedi: " + e.getMessage());
            return null;
        }
    }

    /** Veritabanı dosyasının yolunu döndürür. */
    public String getDosyaYolu() {
        return dosyaYolu.toString();
    }
}
