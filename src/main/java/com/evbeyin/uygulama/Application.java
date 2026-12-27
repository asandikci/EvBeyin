package com.evbeyin.uygulama;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

import com.evbeyin.cihaz.temel.AkilliCihaz;
import com.evbeyin.gorev.EnerjiRaporuGorevi;
import com.evbeyin.gorev.OtomatikKayitThread;
import com.evbeyin.istisna.*;
import com.evbeyin.kullanici.KullaniciYoneticisi;
import com.evbeyin.veritabani.Veritabani;
import com.evbeyin.yardimci.Loglayici;
import com.evbeyin.yardimci.SistemAyarlari;
import com.evbeyin.yonetici.CihazYoneticisi;

public class Application {

    private final String configYolu;
    private boolean calisiyor;
    private final Loglayici loglayici = new Loglayici();
    private final CihazYoneticisi cihazYoneticisi;
    private final KullaniciYoneticisi kullaniciYoneticisi;

    public Application(String configYolu) throws GecersizDeger {
        this.configYolu = configYolu;
        Veritabani veritabani = Veritabani.olustur(configYolu);
        this.cihazYoneticisi = new CihazYoneticisi(loglayici, veritabani);
        this.kullaniciYoneticisi = new KullaniciYoneticisi(loglayici);
    }

    /**
     * Uygulama döngüsünü başlatır; girdi akışı kapanırsa güvenli şekilde sonlanır.
     */
    public void run() {
        OtomatikKayitThread otomatikKayit = new OtomatikKayitThread(cihazYoneticisi, loglayici);
        otomatikKayit.start();
        System.out.println("Ev Beyin Akıllı Ev Yönetim Sistemi başlatılıyor...");
        loglayici.logla("Sistem başlatıldı.");
        System.out.println("Kullanılan veritabanı dosyası: " + configYolu);
        System.out.println("Sistem hazır. Komutları görmek için 'yardim', çıkmak için 'cikis' yazın.\n");
        anaMenuYazdir();

        try (Scanner scanner = new Scanner(System.in)) {
            kullaniciYoneticisi.oturumBaslat(scanner);
            this.calisiyor = true;

            do {
                System.out.print("ev-beyin-> ");

                if (!scanner.hasNextLine()) {
                    System.out.println("Girdi akışı sonlandı, sistem kapatılıyor");
                    break;
                }

                String girdi = scanner.nextLine().trim();
                if (girdi.isEmpty()) {
                    continue;
                }

                try {
                    komutuCalistir(girdi, scanner);
                } catch (CihazBulunamadi | BaglantiHatasi | CihazTakilmasi | GecersizDeger | YetkisizIslemHatasi e) {
                    System.err.println("Sistem Uyarısı: " + e.getMessage());
                    loglayici.logla("Uyarı: " + e.getMessage());
                } catch (Exception e) {
                    System.err.println("Beklenmeyen Hata - İşlem tamamlanamadı: " + e.getMessage());
                    loglayici.logla("Hata: " + e.getMessage());
                }
            } while (calisiyor);
        } finally {
            otomatikKayit.durdur();
            try {
                otomatikKayit.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Kullanıcı komutunu ilgili işleyiciye yönlendirir.
     *
     * @param girdi
     *            kullanıcı komutu
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws CihazBulunamadi
     *             cihaz bulunamazsa
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz yanıt vermezse
     * @throws GecersizDeger
     *             komut veya değer geçersizse
     */
    private void komutuCalistir(String girdi, Scanner scanner)
            throws CihazBulunamadi, BaglantiHatasi, CihazTakilmasi, GecersizDeger {
        String komut = girdi.toLowerCase(Locale.ROOT);
        String numaraKomutu = menuNumarasiniKomutaCevir(komut);
        if (numaraKomutu != null) {
            komut = numaraKomutu;
        }

        switch (komut) {
            case "yardim", "help" -> komutlariYazdir();
            case "durum", "status" -> durumGoster();
            case "config" -> System.out.println("Aktif veritabanı dosyası: " + configYolu);
            case "kategoriler", "--kategoriler" -> kategorileriYazdir();
            case "cihazekle", "--cihazekle" -> {
                evSahibiYetkisiKontrolEt();
                cihazYoneticisi.cihazEkle(scanner);
            }
            case "cihazsil", "--cihazsil" -> {
                evSahibiYetkisiKontrolEt();
                cihazYoneticisi.cihazSil(scanner);
            }
            case "cihazkontrol", "--cihazkontrol" -> cihazYoneticisi.cihazKontrol(scanner);
            case "cihazsifirla", "--cihazsifirla" -> {
                evSahibiYetkisiKontrolEt();
                cihazYoneticisi.cihazSifirla(scanner);
            }
            case "enerji", "--enerji" -> cihazYoneticisi.enerjiRaporu();
            case "rapor", "--rapor" -> enerjiRaporuDosyayaYaz();
            case "sirala", "--sirala" -> cihazYoneticisi.cihazlariSirala(scanner);
            case "loglar", "--loglar" -> loglariGoster();
            case "cikis", "exit", "quit" -> {
                System.out.println("Sistem güvenli şekilde kapatılıyor");
                this.calisiyor = false;
            }
            default -> throw new GecersizDeger("Tanımsız komut: '" + girdi
                    + "'. Kullanılabilir komutlar için 'yardim' yazın veya 1-13 arası bir menü numarası girin.");
        }
    }

    /**
     * Kullanılabilir komutları ekrana yazar.
     */
    private void komutlariYazdir() {
        System.out.println("Kullanılabilir komutlar (numara veya komut adı girebilirsiniz):");
        anaMenuYazdir();
    }

    /**
     * Numaralı ana menüyü ekrana yazar.
     */
    private void anaMenuYazdir() {
        System.out.println("""
                --- Ana Menü ---
                 1) yardim         2) durum          3) config        4) cihazekle
                 5) cihazsil       6) cihazkontrol   7) cihazsifirla  8) enerji
                 9) rapor         10) sirala        11) kategoriler  12) loglar
                13) cikis
                """);
    }

    /**
     * Menü numarasını komut adına çevirir.
     *
     * @param girdi
     *            kullanıcı girdisi
     * @return karşılık gelen komut veya menü numarası değilse null
     */
    private String menuNumarasiniKomutaCevir(String girdi) {
        return switch (girdi) {
            case "1" -> "yardim";
            case "2" -> "durum";
            case "3" -> "config";
            case "4" -> "cihazekle";
            case "5" -> "cihazsil";
            case "6" -> "cihazkontrol";
            case "7" -> "cihazsifirla";
            case "8" -> "enerji";
            case "9" -> "rapor";
            case "10" -> "sirala";
            case "11" -> "kategoriler";
            case "12" -> "loglar";
            case "13" -> "cikis";
            default -> null;
        };
    }

    /**
     * Cihazları türlerine göre gruplayarak ekrana yazar.
     */
    private void kategorileriYazdir() {
        Map<String, List<AkilliCihaz>> kategoriler = cihazYoneticisi.kategoriyeGoreGrupla();
        if (kategoriler.isEmpty()) {
            System.out.println("Kategorilere ayrılacak cihaz yok. Önce 'cihazekle' ile cihaz ekleyin.");
            return;
        }
        System.out.println("\n--- Cihaz Kategorileri ---");
        for (Map.Entry<String, List<AkilliCihaz>> giris : kategoriler.entrySet()) {
            System.out.println(giris.getKey() + " (" + giris.getValue().size() + " cihaz)");
            for (AkilliCihaz cihaz : giris.getValue()) {
                System.out.println("  - " + cihaz.getIsim());
            }
        }
        System.out.println();
    }

    /**
     * Sistemin durumunu ve kayıtlı cihazları ekrana yazdırır
     *
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz yanıt vermezse
     */
    private void durumGoster() throws BaglantiHatasi, CihazTakilmasi {
        List<AkilliCihaz> cihazlar = cihazYoneticisi.cihazlariAl();
        System.out.println("""
                    Sistem Durumu
                Durum           : Çevrim içi (Aktif)
                Veritabanı      : %s
                Aktif Kullanıcı : %s
                Bağlı Cihaz     : %d
                Enerji Fiyatı   : %.2f TL/kWh
                """.formatted(configYolu, kullaniciYoneticisi.getAktifKullaniciMetni(), cihazlar.size(),
                SistemAyarlari.getInstance().getEnerjiBirimFiyati()));

        if (cihazlar.isEmpty()) {
            System.out.println("  (Henüz cihaz eklenmedi. Eklemek için 'cihazekle' yazın.)\n");
            return;
        }

        System.out.println("--- Kayıtlı Cihazlar ---");
        for (int i = 0; i < cihazlar.size(); i++) {
            AkilliCihaz cihaz = cihazlar.get(i);
            String tur = cihaz.getClass().getSimpleName();

            System.out.printf("  %d. [%s] - %s%n", i + 1, tur, cihaz.durumBildir());
        }
        System.out.println();
    }

    /**
     * Son log kayıtlarını ekrana yazar
     */
    private void loglariGoster() {
        List<String> loglar = loglayici.sonLoglariOku(20);
        if (loglar.isEmpty()) {
            System.out.println("Henüz log kaydı bulunmuyor.");
            return;
        }

        System.out.println("\n--- Son Log Kayıtları ---");
        for (String satir : loglar) {
            System.out.println(satir);
        }
        System.out.println();
    }

    private void enerjiRaporuDosyayaYaz() {
        Thread raporThread = new Thread(new EnerjiRaporuGorevi(cihazYoneticisi, loglayici), "EnerjiRaporu-Thread");
        raporThread.start();
        try {
            raporThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Rapor üretimi kesintiye uğradı.");
        }
    }

    private void evSahibiYetkisiKontrolEt() {
        if (kullaniciYoneticisi.getAktifKullanici() == null || !kullaniciYoneticisi.getAktifKullanici().evSahibiMi()) {
            throw new YetkisizIslemHatasi("Bu işlem için 'Ev Sahibi' yetkisi gereklidir.");
        }
    }
}
