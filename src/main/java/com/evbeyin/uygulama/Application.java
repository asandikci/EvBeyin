package com.evbeyin.uygulama;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

import com.evbeyin.cihaz.aydinlatma.Abajur;
import com.evbeyin.cihaz.aydinlatma.AydinlatmaCihazi;
import com.evbeyin.cihaz.aydinlatma.TavanLambasi;
import com.evbeyin.cihaz.kilit.DisKapiKilidi;
import com.evbeyin.cihaz.kilit.Kilit;
import com.evbeyin.cihaz.kilit.OdaKilidi;
import com.evbeyin.cihaz.ses.Hoparlor;
import com.evbeyin.cihaz.ses.SesSistemi;
import com.evbeyin.cihaz.ses.Zil;
import com.evbeyin.cihaz.temel.AkilliCihaz;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazBulunamadi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;
import com.evbeyin.yardimci.Loglayici;

public class Application {

    private final List<AkilliCihaz> cihazlar = new ArrayList<>();
    private final String configYolu;
    private boolean calisiyor;
    private final Loglayici loglayici = new Loglayici();
    private final List<SesSistemi> sesCihazlari = new ArrayList<>();

    public Application(String configYolu) {
        this.configYolu = configYolu;
    }

    public void run() {
        System.out.println("Ev Beyin Akıllı Ev Yönetim Sistemi başlatılıyor...");
        loglayici.logla("Sistem başlatıldı.");
        System.out.println("Kullanılan yapılandırma dosyası: " + configYolu);
        System.out.println("Sistem hazır. Komutları görmek için 'yardim', çıkmak için 'cikis' yazın.\n");

        // İşimiz bittiğinde (cikis komutu girildiğinde) scannerın kapatılması sağlanır
        try (Scanner scanner = new Scanner(System.in)) {
            this.calisiyor = true;

            while (calisiyor) {
                System.out.print("ev-beyin-> ");

                if (!scanner.hasNextLine()) {
                    System.out.println("Girdi akışı sonlandı, sistem kapatılıyor");
                    break;
                    /*
                     * Bu kısımda kullanıcı cikis komutu girmediği zaman örneğin linux/macos
                     * terminalinde ctrl+D veya windows terminalinde ctrl+Z+Enter girilseydi veya
                     * intelijdeki durdurma butonuna basılması gibi durumlarda (kısaca cikis
                     * girilmesi hariç tüm kapatma girişimleri) uygulamanın çökmemesi için eklendi.
                     * Eğer cikis komutu girilmeden kapanma gerçekleşirse durum scannera bildirilip
                     * kapatılıyor eğer bunu yazmasaydık scanner.nextLine() okuyacak bir satır
                     * bulamaz ve NoSuchElementException hatasını fırlatıp uygulamayı patlatırdı
                     */
                }

                String girdi = scanner.nextLine().trim();
                if (girdi.isEmpty()) {
                    continue;
                }

                try {
                    komutuCalistir(girdi, scanner);
                } catch (CihazBulunamadi | BaglantiHatasi | CihazTakilmasi | GecersizDeger e) {
                    System.err.println("Sistem Uyarısı: " + e.getMessage());
                } catch (Exception e) {
                    System.err.println("Beklenmeyen Hata - İşlem tamamlanamadı: " + e.getMessage());
                    loglayici.logla("Hata: " + e.getMessage());
                }
            }
        }
    }

    private void komutuCalistir(String girdi, Scanner scanner)
            throws CihazBulunamadi, BaglantiHatasi, CihazTakilmasi, GecersizDeger {
        String komut = girdi.toLowerCase(Locale.ROOT); // Caps Lock açık olması durumuna karşı komutun tüm harflerini
                                                       // küçültüyoruz

        switch (komut) {
            // Bu kısımda switch-case ile komutun ne yapacağına karar veriyoruz
            case "yardim", "help" -> komutlariYazdir();
            case "durum", "status" -> durumGoster();
            case "config" -> System.out.println("Aktif yapılandırma dosyası: " + configYolu);
            case "cihazekle", "--cihazekle" -> cihazEkle(scanner);
            case "loglar", "--loglar" -> loglariGoster();
            case "cikis", "exit", "quit" -> {
                System.out.println("Sistem güvenli şekilde kapatılıyor");
                this.calisiyor = false; // cikis komutundan sonra calisiyor durumunu false yapıp kapatıyoruz
            }
            default -> throw new GecersizDeger(
                    "Tanımsız komut: '" + girdi + "'. Kullanılabilir komutlar için 'yardim' yazın.");
        }
    }

    private void komutlariYazdir() {
        // TODO: Yeni komut eklendikçe buraya ekleme yap
        System.out.println("""
                Kullanılabilir Komutlar:
                  durum     Sistemin genel çalışma durumunu gösterir
                  config    Yüklü yapılandırma dosyasının yolunu gösterir
                  yardim    Bu komut listesini ekrana yazdırır
                  cihazekle Cihaz eklemek için kullanılır
                  loglar    Uygulamada gerçekleştirilen olayların kaydını ekrana yazar
                  cikis     Uygulamayı sonlandırır
                """);
        /*
         * Uygulama içi etkileşimli konsol komutlarını listeler. Main.printHelp()
         * metodundan farklı olarak yalnızca uygulama çalışırken kullanılabilecek
         * komutları kapsar. İleride eklenecek komutlar: fatura durumu, eşya yaşları, en
         * çok enerji tüketen cihazlar...
         */
    }

    /**
     * Sistemin durumunu ekrana yazdırır
     *
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz yanıt vermezse
     */
    private void durumGoster() throws BaglantiHatasi, CihazTakilmasi {
        System.out.println("""
                    Sistem Durumu
                Durum        : Çevrimiçi (Aktif)
                Yapılandırma : %s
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
     * Kullanıcıdan kategori, alt tür ve isim alarak yeni bir cihaz ekler. Şu an
     * aydınlatma ve kilit kategorileri aktiftir
     */
    private void cihazEkle(Scanner scanner) {
        try {
            System.out.println("\n--- Yeni Cihaz Ekle ---");
            System.out.println("1. Aydınlatma");
            System.out.println("2. Kilit");
            System.out.println("3. Ses");
            System.out.print("Kategori seçiniz (En baştaki sayıya göre giriş yapınız): ");

            String kategoriSecim = scanner.nextLine().trim();

            switch (kategoriSecim) {
                case "1" -> aydinlatmaEkle(scanner);
                case "2" -> kilitEkle(scanner);
                case "3" -> sesEkle(scanner);
                default -> throw new GecersizDeger("Geçersiz kategori seçimi: " + kategoriSecim);
            }
        } catch (GecersizDeger e) {
            System.out.println("Hata: " + e.getMessage());
            loglayici.logla("Hata: " + e.getMessage());
        }
    }

    private void aydinlatmaEkle(Scanner scanner) throws GecersizDeger {
        System.out.println("\n--- Aydınlatma Türü ---");
        System.out.println("1. Abajur");
        System.out.println("2. Tavan Lambası");
        System.out.print("Tür seçiniz (1-2): ");

        String turSecim = scanner.nextLine().trim();

        if (!turSecim.equals("1") && !turSecim.equals("2")) {
            throw new GecersizDeger("Geçersiz aydınlatma türü seçimi: " + turSecim);
        }

        System.out.print("Cihaz ismi giriniz: ");
        String isim = scanner.nextLine().trim();

        if (isim.isBlank()) {
            throw new GecersizDeger("Cihaz ismi boş olamaz.");
        }

        AydinlatmaCihazi yeniCihaz = switch (turSecim) {
            case "1" -> new Abajur(isim);
            case "2" -> new TavanLambasi(isim);
            default -> throw new GecersizDeger("Geçersiz aydınlatma türü.");
        };

        cihazlar.add(yeniCihaz);
        System.out.println("Başarılı: '" + yeniCihaz.getIsim() + "' sisteme eklendi.");
        loglayici.logla("Yeni cihaz eklendi: " + yeniCihaz.getIsim());
    }

    /**
     * Kullanıcıdan kilit türü ve isim alarak yeni bir kilit ekler.
     *
     * @param scanner
     *            kullanıcı girdisini okumak için kullanılan scanner
     * @throws GecersizDeger
     *             seçim veya isim geçersizse
     */
    private void kilitEkle(Scanner scanner) throws GecersizDeger {
        System.out.println("\n--- Kilit Türü ---");
        System.out.println("1. Dış Kapı Kilidi");
        System.out.println("2. Oda Kilidi");
        System.out.print("Tür seçiniz (1-2): ");

        String turSecim = scanner.nextLine().trim();

        if (!turSecim.equals("1") && !turSecim.equals("2")) {
            throw new GecersizDeger("Geçersiz kilit türü seçimi: " + turSecim);
        }

        System.out.print("Cihaz ismi giriniz: ");
        String isim = scanner.nextLine().trim();

        if (isim.isBlank()) {
            throw new GecersizDeger("Cihaz ismi boş olamaz.");
        }

        Kilit yeniCihaz = switch (turSecim) {
            case "1" -> new DisKapiKilidi(isim);
            case "2" -> new OdaKilidi(isim);
            default -> throw new GecersizDeger("Geçersiz kilit türü.");
        };

        cihazlar.add(yeniCihaz);
        System.out.println("Başarılı: '" + yeniCihaz.getIsim() + "' sisteme eklendi.");
        loglayici.logla("Yeni cihaz eklendi: " + yeniCihaz.getIsim());
    }

    private void sesEkle(Scanner scanner) throws GecersizDeger {
        System.out.println("\n--- Ses Cihazı Türü ---");
        System.out.println("1. Hoparlör");
        System.out.println("2. Zil");
        System.out.print("Tür seçiniz (1-2): ");

        String turSecim = scanner.nextLine().trim();

        if (!turSecim.equals("1") && !turSecim.equals("2")) {
            throw new GecersizDeger("Geçersiz ses cihazı türü seçimi: " + turSecim);
        }

        System.out.print("Cihaz ismi giriniz: ");
        String isim = scanner.nextLine().trim();

        if (isim.isBlank()) {
            throw new GecersizDeger("Cihaz ismi boş olamaz.");
        }

        SesSistemi yeniCihaz = switch (turSecim) {
            case "1" -> new Hoparlor(isim);
            case "2" -> new Zil(isim);
            default -> throw new GecersizDeger("Geçersiz ses cihazı türü.");
        };

        cihazlar.add(yeniCihaz);
        loglayici.logla(
                "Yeni ses cihazı eklendi: " + yeniCihaz.getIsim() + " [" + yeniCihaz.getClass().getSimpleName() + "]");
        System.out.println("Başarılı: '" + yeniCihaz.getIsim() + "' sisteme eklendi.");
    }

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
