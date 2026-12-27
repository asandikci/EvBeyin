package com.evbeyin.uygulama;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;

import com.evbeyin.cihaz.temel.AkilliCihaz;
import com.evbeyin.istisna.*;
import com.evbeyin.kullanici.KullaniciYoneticisi;
import com.evbeyin.veritabani.Veritabani;
import com.evbeyin.yardimci.Loglayici;
import com.evbeyin.yonetici.CihazYoneticisi;
import com.evbeyin.gorev.EnerjiRaporuGorevi;
import com.evbeyin.gorev.OtomatikKayitThread;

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

        try (Scanner scanner = new Scanner(System.in)) {
            kullaniciYoneticisi.oturumBaslat(scanner);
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
                } catch (CihazBulunamadi | BaglantiHatasi | CihazTakilmasi | GecersizDeger | YetkisizIslemHatasi e) {
                    System.err.println("Sistem Uyarısı: " + e.getMessage());
                    loglayici.logla("Uyarı: " + e.getMessage());
                } catch (Exception e) {
                    System.err.println("Beklenmeyen Hata - İşlem tamamlanamadı: " + e.getMessage());
                    loglayici.logla("Hata: " + e.getMessage());
                }
            }
        }finally {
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

        switch (komut) {
            case "yardim", "help" -> komutlariYazdir();
            case "durum", "status" -> durumGoster();
            case "config" -> System.out.println("Aktif veritabanı dosyası: " + configYolu);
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
                  rapor        Enerji tüketim raporunu arka planda dosyaya yazar
                  sirala       Cihazları isim,enerji tüketimi ve türüne göre sıralar
                  loglar       Uygulamada gerçekleştirilen olayların kaydını ekrana yazar
                  cikis        Uygulamayı sonlandırır
                """);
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
                Durum           : Çevrimiçi (Aktif)
                Veritabanı      : %s
                Aktif Kullanıcı : %s
                Bağlı Cihaz     : %d
                """.formatted(configYolu, kullaniciYoneticisi.getAktifKullaniciMetni(), cihazlar.size()));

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
        if (kullaniciYoneticisi.getAktifKullanici() == null
            || !kullaniciYoneticisi.getAktifKullanici().evSahibiMi()) {
            throw new YetkisizIslemHatasi("Bu işlem için 'Ev Sahibi' yetkisi gereklidir.");
        }
    }
}
