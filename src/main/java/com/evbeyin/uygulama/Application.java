package com.evbeyin.uygulama;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

import com.evbeyin.arayuz.AcipKapatilabilir;
import com.evbeyin.arayuz.ParlaklikAyarlanabilir;
import com.evbeyin.arayuz.SesAyarlanabilir;
import com.evbeyin.cihaz.aydinlatma.Abajur;
import com.evbeyin.cihaz.aydinlatma.AydinlatmaCihazi;
import com.evbeyin.cihaz.aydinlatma.TavanLambasi;
import com.evbeyin.cihaz.kilit.DisKapiKilidi;
import com.evbeyin.cihaz.kilit.Kilit;
import com.evbeyin.cihaz.kilit.OdaKilidi;
import com.evbeyin.cihaz.sensor.Sensor;
import com.evbeyin.cihaz.sensor.aciklik.AciklikSensoru;
import com.evbeyin.cihaz.sensor.aciklik.KapiSensoru;
import com.evbeyin.cihaz.sensor.aciklik.PencereSensoru;
import com.evbeyin.cihaz.sensor.duman.DumanSensoru;
import com.evbeyin.cihaz.sensor.hareket.HareketSensoru;
import com.evbeyin.cihaz.sensor.su_baskini.SuBaskiniSensoru;
import com.evbeyin.cihaz.ses.Alarm;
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
    private final Alarm sistemAlarmi = new Alarm("Merkez Alarm");

    public Application(String configYolu) {
        this.configYolu = configYolu;
        sistemAlarmi.loglayiciBagla(loglayici);
    }

    public void run() {
        System.out.println("Ev Beyin Akıllı Ev Yönetim Sistemi başlatılıyor...");
        loglayici.logla("Sistem başlatıldı.");
        System.out.println("Kullanılan yapılandırma dosyası: " + configYolu);
        System.out.println("Sistem hazır. Komutları görmek için 'yardim', çıkmak için 'cikis' yazın.\n");

        // İşimiz bittiğinde (cikis komutu girildiğinde) scannerın kapatılması sağlanır
        try (Scanner scanner = new Scanner(System.in)) {
            kullaniciKayitBaslat(scanner);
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

    private String aktifKullanici;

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
            case "cihazsil", "--cihazsil" -> cihazSil(scanner);
            case "cihazkontrol", "--cihazkontrol" -> cihazKontrol(scanner);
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
                  durum        Sistemin genel çalışma durumunu gösterir
                  config       Yüklü yapılandırma dosyasının yolunu gösterir
                  yardim       Bu komut listesini ekrana yazdırır
                  cihazekle    Cihaz eklemek için kullanılır
                  cihazsil     Eklenen cihazları silmek için kullanılır
                  cihazkontrol Mevcut cihazların özelliklerini değiştirmek için kullanılır
                  loglar       Uygulamada gerçekleştirilen olayların kaydını ekrana yazar
                  cikis        Uygulamayı sonlandırır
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
            System.out.println("4. Sensör");
            System.out.print("Kategori seçiniz (En baştaki sayıya göre giriş yapınız): ");

            String kategoriSecim = scanner.nextLine().trim();

            switch (kategoriSecim) {
                case "1" -> aydinlatmaEkle(scanner);
                case "2" -> kilitEkle(scanner);
                case "3" -> sesEkle(scanner);
                case "4" -> sensorEkle(scanner);
                default -> throw new GecersizDeger("Geçersiz kategori seçimi: " + kategoriSecim);
            }
        } catch (GecersizDeger e) {
            System.out.println("Hata: " + e.getMessage());
            loglayici.logla("Hata: " + e.getMessage());
        }
    }

    /**
     * Eklenen cihazları silme metodu
     *
     * @param scanner
     *            Kullanıcı girdisini okuma parametresi
     * @throws GecersizDeger
     *             Geçersiz değer girilmesi durumu
     */
    private void cihazSil(Scanner scanner) throws GecersizDeger {
        if (cihazlar.isEmpty()) {
            System.out.println("Silinecek cihaz yok. Önce 'cihazekle' ile cihaz ekleyin.");
            return;
        }

        System.out.println("\n--- Silinecek Cihazı Seçin ---");
        for (int i = 0; i < cihazlar.size(); i++) {
            AkilliCihaz c = cihazlar.get(i);
            System.out.printf("%d. %s [%s]%n", i + 1, c.getIsim(), c.getClass().getSimpleName());
        }
        System.out.print("Silmek istediğiniz cihaz numarası (iptal için 0): ");

        int secim;
        try {
            secim = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            throw new GecersizDeger("Lütfen geçerli bir sayı girin.");
        }

        if (secim == 0) {
            System.out.println("Silme işlemi iptal edildi.");
            return;
        }

        int indeks = secim - 1;
        if (indeks < 0 || indeks >= cihazlar.size()) {
            throw new GecersizDeger("Geçersiz cihaz numarası: " + secim);
        }

        AkilliCihaz silinen = cihazlar.get(indeks);
        System.out.print("'" + silinen.getIsim() + "' silinsin mi? (e/h): ");
        String onay = scanner.nextLine().trim();

        if (!onay.equalsIgnoreCase("e")) {
            System.out.println("Silme işlemi iptal edildi.");
            return;
        }

        // Silinen cihaz tetiklenmiş bir alarma ait olması durumuna karşı
        if (silinen instanceof Sensor sensor) {
            sensor.alarmiSustur();
        }
        cihazlar.remove(indeks);
        loglayici.logla("Cihaz silindi: " + silinen.getIsim() + " [" + silinen.getClass().getSimpleName() + "]");
        System.out.println("Başarılı: '" + silinen.getIsim() + "' sistemden silindi.");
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

    private void sensorEkle(Scanner scanner) throws GecersizDeger {
        System.out.println("\n--- Sensör Türü ---");
        System.out.println("1. Kapı Sensörü");
        System.out.println("2. Pencere Sensörü");
        System.out.println("3. Duman Sensörü");
        System.out.println("4. Hareket Sensörü");
        System.out.println("5. Su Baskını Sensörü");
        System.out.print("Tür seçiniz (1-5): ");

        String turSecim = scanner.nextLine().trim();

        if (!turSecim.matches("[1-5]")) {
            throw new GecersizDeger("Geçersiz sensör türü seçimi: " + turSecim);
        }

        System.out.print("Cihaz ismi giriniz: ");
        String isim = scanner.nextLine().trim();

        if (isim.isBlank()) {
            throw new GecersizDeger("Cihaz ismi boş olamaz.");
        }

        Sensor yeniSensor = switch (turSecim) {
            case "1" -> new KapiSensoru(isim);
            case "2" -> new PencereSensoru(isim);
            case "3" -> new DumanSensoru(isim);
            case "4" -> new HareketSensoru(isim);
            case "5" -> new SuBaskiniSensoru(isim);
            default -> throw new GecersizDeger("Geçersiz sensör türü.");
        };

        yeniSensor.alarmBagla(sistemAlarmi);
        cihazlar.add(yeniSensor);

        loglayici.logla(
                "Yeni sensör eklendi: " + yeniSensor.getIsim() + " [" + yeniSensor.getClass().getSimpleName() + "]");
        System.out.println("Başarılı: '" + yeniSensor.getIsim() + "' sisteme eklendi.");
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

    /**
     * Uygulamaya eklenen cihazların çeşitli özelliklerini kontrol etmek için bir
     * metod
     *
     * @param scanner
     *            kullanıcı girdisini okumak için scanner
     * @throws GecersizDeger
     *             İstenen değer formatından farklı bir format girilmesi veya
     *             istenen aralıkta girilmemesi durumunda
     * @throws BaglantiHatasi
     *             Hedef cihazla bağlantı kurulamaması durumunda
     * @throws CihazTakilmasi
     *             Cihazın takılması durumunda
     */
    private void cihazKontrol(Scanner scanner) throws GecersizDeger, BaglantiHatasi, CihazTakilmasi {
        if (cihazlar.isEmpty()) {
            System.out.println("Kontrol edilecek cihaz yok. Önce 'cihazekle' ile cihaz ekleyin.");
            return;
        }

        System.out.println("\n--- Cihaz Seçin ---");
        for (int i = 0; i < cihazlar.size(); i++) {
            AkilliCihaz c = cihazlar.get(i);
            System.out.printf("%d. %s [%s]%n", i + 1, c.getIsim(), c.getClass().getSimpleName());
        }
        System.out.print("Seçiminiz: ");

        int secim;
        try {
            secim = Integer.parseInt(scanner.nextLine().trim()) - 1;
        } catch (NumberFormatException e) {
            throw new GecersizDeger("Lütfen geçerli bir cihaz numarası girin.");
        }

        if (secim < 0 || secim >= cihazlar.size()) {
            throw new GecersizDeger("Geçersiz cihaz numarası.");
        }

        AkilliCihaz secilen = cihazlar.get(secim);
        System.out.println("\nSeçilen: " + secilen.getIsim() + " | " + secilen.durumBildir());
        System.out.println("--- İşlemler ---");

        // Kilit cihazları şifre korumalı olduğu için önce şifre kontrolü yapılır
        if (secilen instanceof Kilit kilit) {
            System.out.println("1. Kilidi Aç (Şifreyle)");
            System.out.println("2. Kilitle");
            System.out.println("3. Şifre Değiştir");
            // Kilidin çeşidine göre iki farklı durum belirtiyoruz
            if (kilit instanceof DisKapiKilidi) {
                System.out.println("4. Otomatik Kilidi Aç/Kapat");
            } else if (kilit instanceof OdaKilidi) {
                System.out.println("4. Oda Doluluk Durumunu Değiştir");
            }
            System.out.print("İşlem (çıkmak için Enter): ");
            String islem = scanner.nextLine().trim();

            switch (islem) {
                case "1" -> {
                    System.out.print("Şifre giriniz: ");
                    String sifre = scanner.nextLine().trim();
                    kilit.kilitAc(sifre);
                    loglayici.logla(kilit.getIsim() + " şifreyle açıldı.");
                }
                case "2" -> {
                    kilit.kilitle();
                    loglayici.logla(kilit.getIsim() + " kilitlendi.");
                }
                case "3" -> {
                    System.out.print("Mevcut şifre: ");
                    String eski = scanner.nextLine().trim();
                    System.out.print("Yeni şifre: ");
                    String yeni = scanner.nextLine().trim();
                    kilit.sifreDegistir(eski, yeni);
                    System.out.println("Şifre başarıyla değiştirildi.");
                    loglayici.logla(kilit.getIsim() + " şifresi değiştirildi.");
                }
                case "4" -> {
                    if (kilit instanceof DisKapiKilidi disKapi) {
                        boolean yeniDurum = !disKapi.otomatikKilitMi();
                        disKapi.otomatikKilitAyarla(yeniDurum);
                        System.out.println("Otomatik kilit: " + (yeniDurum ? "Açık" : "Kapalı"));
                        loglayici
                                .logla(disKapi.getIsim() + " otomatik kilit " + (yeniDurum ? "açıldı." : "kapatıldı."));
                    } else if (kilit instanceof OdaKilidi oda) {
                        boolean yeniDolu = !oda.doluMu();
                        oda.doluAyarla(yeniDolu);
                        System.out.println("Oda durumu: " + (yeniDolu ? "Dolu" : "Boş"));
                        loglayici.logla(oda.getIsim() + " doluluk durumu: " + (yeniDolu ? "Dolu" : "Boş"));
                    }
                }
                case "" -> {
                }
                default -> throw new GecersizDeger("Geçersiz kilit işlemi: " + islem);
            }
            return;
            /*
             * Kilit için AcipKapatilabilir bloğuna tekrar girmemesi için Koymasaydık
             * AcipKapatılabilir bloğuna girip şifresiz girişe olanak verilebilirdi
             */
        }

        // Genel Aç Kapat (Diğer cihazlar için)
        if (secilen instanceof AcipKapatilabilir acKapa) {
            System.out.println("1. Aç  |  2. Kapat");
            System.out.print("İşlem (atlamak için Enter): ");
            String islem = scanner.nextLine().trim();
            if (islem.equals("1")) {
                acKapa.ac();
                loglayici.logla(secilen.getIsim() + " açıldı.");
            } else if (islem.equals("2")) {
                acKapa.kapat();
                loglayici.logla(secilen.getIsim() + " kapatıldı.");
            }
        }

        // Parlaklık ayarı (Aydınlatma)
        if (secilen instanceof ParlaklikAyarlanabilir parlaklik) {
            boolean geceModuAcildi = false;
            // Abajur için gece modu kontrolü
            if (secilen instanceof Abajur abajur) {
                System.out.print("Gece modu açılsın mı? (e/h, atlamak için Enter): ");
                String cevap = scanner.nextLine().trim();
                if (cevap.equalsIgnoreCase("e")) {
                    abajur.geceModuAc();
                    loglayici.logla(abajur.getIsim() + " gece modu açıldı.");
                    geceModuAcildi = true;
                }
            }

            if (!geceModuAcildi) {
                System.out.print("Yeni parlaklık (0-100, atlamak için Enter): ");
                String girdi = scanner.nextLine().trim();
                if (!girdi.isEmpty()) {
                    try {
                        int seviye = Integer.parseInt(girdi);
                        parlaklik.parlaklikAyarla(seviye);
                        loglayici.logla(secilen.getIsim() + " parlaklık %" + seviye + " yapıldı.");
                    } catch (NumberFormatException e) {
                        throw new GecersizDeger("Parlaklık sayı olmalıdır.");
                    }
                }
            }
        }

        // Ses ayarı (Hoparlör ve Zil)
        if (secilen instanceof SesAyarlanabilir ses) {
            System.out.print("Yeni ses seviyesi (0-100, atlamak için Enter): ");
            String girdi = scanner.nextLine().trim();
            if (!girdi.isEmpty()) {
                try {
                    int seviye = Integer.parseInt(girdi);
                    ses.sesAyarla(seviye);
                    loglayici.logla(secilen.getIsim() + " ses seviyesi %" + seviye + " yapıldı.");
                } catch (NumberFormatException e) {
                    throw new GecersizDeger("Ses seviyesi sayı olmalıdır.");
                }
            }
        }

        // Hoparlör ve zil için özel işlemler
        if (secilen instanceof Hoparlor hoparlor) {
            System.out.println("1. İçerik Çal  |  2. Durdur");
            System.out.print("İşlem (atlamak için Enter): ");
            String islem = scanner.nextLine().trim();
            if (islem.equals("1")) {
                System.out.print("Çalınacak içerik: ");
                String icerik = scanner.nextLine().trim();
                hoparlor.cal(icerik);
                loglayici.logla(hoparlor.getIsim() + " çalıyor: " + icerik);
            } else if (islem.equals("2")) {
                hoparlor.durdur();
                loglayici.logla(hoparlor.getIsim() + " durduruldu.");
            }
        } else if (secilen instanceof Zil zil) {
            System.out.print("Zil çaldırılsın mı? (e/h): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("e")) {
                zil.caldir();
                loglayici.logla(zil.getIsim() + " çaldırıldı.");
            }
        }

        // Sensör simülasyonları (kullanıcıdan çok test amaçlı kullanım)
        if (secilen instanceof AciklikSensoru aciklik) {
            System.out.print(
                    "Sensör açık (tetiklenmiş) olarak işaretlensin mi? (e/h) (susturma işlemi için 'h' basın): ");
            String cevap = scanner.nextLine().trim();
            if (cevap.equalsIgnoreCase("e")) {
                aciklik.durumGuncelle(true);
                loglayici.logla(aciklik.getIsim() + " açıklık simülasyonu tetiklendi.");
            } else if (cevap.equalsIgnoreCase("h")) {
                aciklik.durumGuncelle(false);
                aciklik.alarmiSustur();
                loglayici.logla(aciklik.getIsim() + " normal duruma döndü ve alarm susturuldu.");
            }
        } else if (secilen instanceof DumanSensoru duman) {
            System.out.print("Duman simülasyonu tetiklensin mi? (e/h) (susturma işlemi için 'h' basın): ");
            String cevap = scanner.nextLine().trim();
            if (cevap.equalsIgnoreCase("e")) {
                duman.dumanDurumuGuncelle(true);
                loglayici.logla(duman.getIsim() + " duman simülasyonu tetiklendi.");
            } else if (cevap.equalsIgnoreCase("h")) {
                duman.dumanDurumuGuncelle(false);
                duman.alarmiSustur();
            }
        } else if (secilen instanceof HareketSensoru hareket) {
            System.out.print("Hareket simülasyonu tetiklensin mi? (e/h) (susturma işlemi için 'h' basın): ");
            String cevap = scanner.nextLine().trim();
            if (cevap.equalsIgnoreCase("e")) {
                hareket.hareketDurumuGuncelle(true);
                loglayici.logla(hareket.getIsim() + " hareket simülasyonu tetiklendi.");
            } else if (cevap.equalsIgnoreCase("h")) {
                hareket.hareketDurumuGuncelle(false);
                hareket.alarmiSustur();
            }
        } else if (secilen instanceof SuBaskiniSensoru su) {
            System.out.print("Su baskını simülasyonu tetiklensin mi? (e/h) (susturma işlemi için 'h' basın): ");
            String cevap = scanner.nextLine().trim();
            if (cevap.equalsIgnoreCase("e")) {
                su.suDurumuGuncelle(true);
                loglayici.logla(su.getIsim() + " su baskını simülasyonu tetiklendi.");
            } else if (cevap.equalsIgnoreCase("h")) {
                su.suDurumuGuncelle(false);
                su.alarmiSustur();
            }
        }
    }
}
