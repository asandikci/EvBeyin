package com.evbeyin.uygulama;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;

import com.evbeyin.cihaz.temel.AkilliCihaz;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazBulunamadi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;
import com.evbeyin.veritabani.Veritabani;
import com.evbeyin.yardimci.Loglayici;
import com.evbeyin.yonetici.CihazYoneticisi;

public class Application {

    private final String configYolu;
    private boolean calisiyor;
    private final Loglayici loglayici = new Loglayici();
    private final CihazYoneticisi cihazYoneticisi;
    private String aktifKullanici;

    public Application(String configYolu) throws GecersizDeger {
        this.configYolu = configYolu;
        Veritabani veritabani = Veritabani.olustur(configYolu);
        this.cihazYoneticisi = new CihazYoneticisi(loglayici, veritabani);
    }

    /**
     * Uygulama döngüsünü başlatır; girdi akışı kapanırsa güvenli şekilde sonlanır.
     */
    public void run() {
        System.out.println("Ev Beyin Akıllı Ev Yönetim Sistemi başlatılıyor...");
        loglayici.logla("Sistem başlatıldı.");
        System.out.println("Kullanılan veritabanı dosyası: " + configYolu);
        System.out.println("Sistem hazır. Komutları görmek için 'yardim', çıkmak için 'cikis' yazın.\n");

        try (Scanner scanner = new Scanner(System.in)) {
            kullaniciKayitBaslat(scanner);
            this.calisiyor = true;

            while (calisiyor) {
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
                } catch (CihazBulunamadi | BaglantiHatasi | CihazTakilmasi | GecersizDeger e) {
                    System.err.println("Sistem Uyarısı: " + e.getMessage());
                    loglayici.logla("Uyarı: " + e.getMessage());
                } catch (Exception e) {
                    System.err.println("Beklenmeyen Hata - İşlem tamamlanamadı: " + e.getMessage());
                    loglayici.logla("Hata: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Kullanıcı adı ve rolünü alarak oturum başlatır.
     *
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     */
    private void kullaniciKayitBaslat(Scanner scanner) {
        System.out.println("=== Ev Beyin Akıllı Ev Yönetim Sistemi ===");
        System.out.print("Adınız: ");
        String isim = scanner.nextLine().trim();
        if (isim.isBlank()) {
            isim = "Misafir";
        }

        System.out.print("Rolünüz (1: Ev Sahibi, 2: Misafir): ");
        String rolSecim = scanner.nextLine().trim();
        String rol = rolSecim.equals("1") ? "Ev Sahibi" : "Misafir";

        this.aktifKullanici = isim + " (" + rol + ")";
        loglayici.logla("Kullanıcı oturumu başlatıldı: " + aktifKullanici);
        System.out.println("Hoş geldiniz, " + aktifKullanici + "!\n");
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

        switch (komut) {
            case "yardim", "help" -> komutlariYazdir();
            case "durum", "status" -> durumGoster();
            case "config" -> System.out.println("Aktif veritabanı dosyası: " + configYolu);
            case "cihazekle", "--cihazekle" -> cihazYoneticisi.cihazEkle(scanner);
            case "cihazsil", "--cihazsil" -> cihazYoneticisi.cihazSil(scanner);
            case "cihazkontrol", "--cihazkontrol" -> cihazYoneticisi.cihazKontrol(scanner);
            case "cihazsifirla", "--cihazsifirla" -> cihazYoneticisi.cihazSifirla(scanner);
            case "enerji", "--enerji" -> cihazYoneticisi.enerjiRaporu();
            case "loglar", "--loglar" -> loglariGoster();
            case "cikis", "exit", "quit" -> {
                System.out.println("Sistem güvenli şekilde kapatılıyor");
                this.calisiyor = false;
            }
            default -> throw new GecersizDeger(
                    "Tanımsız komut: '" + girdi + "'. Kullanılabilir komutlar için 'yardim' yazın.");
        }
    }

    /**
     * Kullanılabilir komutları ekrana yazar.
     */
    private void komutlariYazdir() {
        System.out.println("""
                Kullanılabilir Komutlar:
                  durum        Sistemin genel çalışma durumunu gösterir
                  config       Aktif veritabanı dosyasının yolunu gösterir
                  yardim       Bu komut listesini ekrana yazdırır
                  cihazekle    Cihaz eklemek için kullanılır
                  cihazsil     Eklenen cihazları silmek için kullanılır
                  cihazkontrol Mevcut cihazların özelliklerini değiştirmek için kullanılır
                  cihazsifirla Cihazları başlangıç durumuna sıfırlar
                  enerji       Tahmini cihaz enerji tüketimini gösterir
                  loglar       Uygulamada gerçekleştirilen olayların kaydını ekrana yazar
                  cikis        Uygulamayı sonlandırır
                """);
    }

    /**
     * Sistemin durumunu ve kayıtlı cihazları ekrana yazdırır.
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
                Durum        : Çevrimiçi (Aktif)
                Veritabanı   : %s
                Bağlı Cihaz  : %d
                """.formatted(configYolu, cihazlar.size()));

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
     * Son log kayıtlarını ekrana yazar.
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
}
