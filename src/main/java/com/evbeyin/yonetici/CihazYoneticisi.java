package com.evbeyin.yonetici;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;

import com.evbeyin.arayuz.AcipKapatilabilir;
import com.evbeyin.arayuz.HareketAlgilayabilir;
import com.evbeyin.arayuz.ParlaklikAyarlanabilir;
import com.evbeyin.arayuz.Programlanabilir;
import com.evbeyin.arayuz.SesAyarlanabilir;
import com.evbeyin.arayuz.SicaklikAyarlanabilir;
import com.evbeyin.arayuz.UzaktanKontrolEdilebilir;
import com.evbeyin.arayuz.model.Program;
import com.evbeyin.cihaz.aydinlatma.Abajur;
import com.evbeyin.cihaz.aydinlatma.AydinlatmaCihazi;
import com.evbeyin.cihaz.aydinlatma.TavanLambasi;
import com.evbeyin.cihaz.ekran.Ekran;
import com.evbeyin.cihaz.ekran.Monitor;
import com.evbeyin.cihaz.ekran.Televizyon;
import com.evbeyin.cihaz.ev_aleti.BulasikMakinesi;
import com.evbeyin.cihaz.ev_aleti.Buzdolabi;
import com.evbeyin.cihaz.ev_aleti.CamasirMakinesi;
import com.evbeyin.cihaz.ev_aleti.EvAleti;
import com.evbeyin.cihaz.ev_aleti.Firin;
import com.evbeyin.cihaz.ev_aleti.KahveMakinesi;
import com.evbeyin.cihaz.ev_aleti.Mikser;
import com.evbeyin.cihaz.ev_aleti.RobotSupurge;
import com.evbeyin.cihaz.ev_aleti.firin.MikrodalgaFirini;
import com.evbeyin.cihaz.iklimlendirme.Iklimlendirme;
import com.evbeyin.cihaz.iklimlendirme.Klima;
import com.evbeyin.cihaz.iklimlendirme.Vantilator;
import com.evbeyin.cihaz.iklimlendirme.kombi.Kombi;
import com.evbeyin.cihaz.iklimlendirme.kombi.YogusmaliKombi;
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
import com.evbeyin.veritabani.CihazDonusturucu;
import com.evbeyin.veritabani.Veritabani;
import com.evbeyin.yardimci.CihazSifirlayici;
import com.evbeyin.yardimci.EnerjiHesaplayici;
import com.evbeyin.yardimci.Loglayici;

/**
 * Akıllı ev cihazlarının eklenmesi, silinmesi ve özelliklerinin
 * değiştirilmesini yönetir.
 */
public class CihazYoneticisi {

    private final CihazDeposu<AkilliCihaz> cihazDeposu = new CihazDeposu<>();
    private final Loglayici loglayici;
    private final Alarm sistemAlarmi;
    private final Veritabani veritabani;

    /**
     * Yöneticiyi oluşturur ve merkezi alarmı hazırlar.
     *
     * @param loglayici
     *            olay kayıtlarını yazan yardımcı
     */
    public CihazYoneticisi(Loglayici loglayici) {
        this(loglayici, null);
    }

    /**
     * Yöneticiyi oluşturur, merkezi alarmı hazırlar ve kayıtlı cihazları yükler.
     *
     * @param loglayici
     *            olay kayıtlarını yazan yardımcı
     * @param veritabani
     *            cihazların saklandığı veritabanı; null olabilir
     */
    public CihazYoneticisi(Loglayici loglayici, Veritabani veritabani) {
        this.loglayici = loglayici;
        this.veritabani = veritabani;
        this.sistemAlarmi = new Alarm("Merkez Alarm");
        this.sistemAlarmi.loglayiciBagla(loglayici);
        veritabaniYukle();
    }

    /**
     * Sisteme yeni bir cihaz ekler; sensörlere merkezi alarmı bağlar.
     *
     * @param cihaz
     *            eklenecek cihaz
     * @throws GecersizDeger
     *             cihaz veya ismi geçersizse
     */
    public synchronized void cihazEkle(AkilliCihaz cihaz) throws GecersizDeger {
        if (cihaz == null) {
            throw new GecersizDeger("Cihaz boş olamaz.");
        }
        String isim = cihaz.getIsim();
        if (isim == null || isim.isBlank()) {
            throw new GecersizDeger("Cihaz ismi boş olamaz.");
        }
        for (AkilliCihaz mevcut : cihazDeposu.hepsiniAl()) {
            if (mevcut.getIsim().equalsIgnoreCase(isim)) {
                throw new GecersizDeger("Bu isimde bir cihaz zaten var: " + isim);
            }
        }
        if (cihaz instanceof Sensor sensor) {
            sensor.alarmBagla(sistemAlarmi);
        }
        cihazDeposu.ekle(cihaz);
        loglayici.logla("Yeni cihaz eklendi: " + isim + " [" + cihaz.getClass().getSimpleName() + "]");
        System.out.println("Başarılı: '" + isim + "' sisteme eklendi.");
        kaydet();
    }

    /**
     * İndeksteki cihazı siler; sensörse alarmını susturur.
     *
     * @param indeks
     *            silinecek cihazın sıfır tabanlı indeksi
     * @return silinen cihaz
     * @throws CihazBulunamadi
     *             indeks geçersizse
     */
    public synchronized AkilliCihaz cihazSil(int indeks) throws CihazBulunamadi {
        AkilliCihaz silinen = cihazBul(indeks);
        if (silinen instanceof Sensor sensor) {
            sensor.alarmiSustur();
        }
        cihazDeposu.sil(indeks);
        loglayici.logla("Cihaz silindi: " + silinen.getIsim() + " [" + silinen.getClass().getSimpleName() + "]");
        kaydet();
        return silinen;
    }

    /**
     * Kayıtlı cihazların değiştirilemez listesini döndürür.
     *
     * @return cihaz listesi
     */
    public synchronized List<AkilliCihaz> cihazlariAl() {
        return cihazDeposu.hepsiniAl();
    }

    /**
     * Kayıtlı cihaz sayısını döndürür.
     *
     * @return cihaz sayısı
     */
    public int cihazSayisi() {
        return cihazDeposu.boyut();
    }

    /**
     * Kayıtlı cihazları cihaz türüne göre gruplar.
     *
     * @return cihaz türü ile o türdeki cihaz listesini eşleyen harita
     */
    public synchronized Map<String, List<AkilliCihaz>> kategoriyeGoreGrupla() {
        Map<String, List<AkilliCihaz>> sonuc = new TreeMap<>();
        for (AkilliCihaz cihaz : cihazDeposu.tureGoreFiltrele(AkilliCihaz.class)) {
            sonuc.computeIfAbsent(cihaz.cihazTuru(), k -> new ArrayList<>()).add(cihaz);
        }
        return sonuc;
    }

    /**
     * İndekse göre cihaz bulur.
     *
     * @param indeks
     *            sıfır tabanlı indeks
     * @return bulunan cihaz
     * @throws CihazBulunamadi
     *             indeks geçersizse
     */
    public AkilliCihaz cihazBul(int indeks) throws CihazBulunamadi {
        if (indeks < 0 || indeks >= cihazDeposu.boyut()) {
            throw new CihazBulunamadi("Cihaz bulunamadı: indeks " + indeks);
        }
        return cihazDeposu.getir(indeks);
    }

    /**
     * İsme göre cihaz bulur.
     *
     * @param isim
     *            aranacak cihaz ismi
     * @return bulunan cihaz
     * @throws CihazBulunamadi
     *             cihaz bulunamazsa
     */
    public AkilliCihaz cihazBul(String isim) throws CihazBulunamadi {
        if (isim == null || isim.isBlank()) {
            throw new CihazBulunamadi("Cihaz ismi boş olamaz.");
        }
        for (AkilliCihaz cihaz : cihazDeposu.hepsiniAl()) {
            if (cihaz.getIsim().equalsIgnoreCase(isim)) {
                return cihaz;
            }
        }
        throw new CihazBulunamadi("Cihaz bulunamadı: " + isim);
    }

    /**
     * Kullanıcıdan kategori ve tür seçimi alarak yeni cihaz ekler.
     *
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws GecersizDeger
     *             seçim veya isim geçersizse
     */
    public void cihazEkle(Scanner scanner) throws GecersizDeger {
        int kategori = secimOku(scanner, "Yeni Cihaz Ekle", "Geçersiz kategori seçimi", "Aydınlatma", "Kilit", "Ses",
                "Sensör", "Ekran", "Ev Aleti", "İklimlendirme");
        switch (kategori) {
            case 1 -> aydinlatmaEkle(scanner);
            case 2 -> kilitEkle(scanner);
            case 3 -> sesEkle(scanner);
            case 4 -> sensorEkle(scanner);
            case 5 -> ekranEkle(scanner);
            case 6 -> evAletiEkle(scanner);
            case 7 -> iklimlendirmeEkle(scanner);
            default -> throw new GecersizDeger("Geçersiz kategori seçimi.");
        }
    }

    /**
     * Kullanıcıdan cihaz seçimi alarak silme işlemini yürütür.
     *
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws GecersizDeger
     *             sayısal seçim geçersizse
     * @throws CihazBulunamadi
     *             seçilen cihaz bulunamazsa
     */
    public void cihazSil(Scanner scanner) throws GecersizDeger, CihazBulunamadi {
        if (cihazDeposu.bosMu()) {
            System.out.println("Silinecek cihaz yok. Önce 'cihazekle' ile cihaz ekleyin.");
            return;
        }

        System.out.println("\n--- Silinecek Cihazı Seçin ---");
        for (int i = 0; i < cihazDeposu.boyut(); i++) {
            AkilliCihaz cihaz = cihazDeposu.getir(i);
            System.out.printf("%d. %s [%s]%n", i + 1, cihaz.getIsim(), cihaz.getClass().getSimpleName());
        }

        int secim = aralikliSayiOku(scanner, "Silmek istediğiniz cihaz numarası (iptal için 0): ",
                "Lütfen geçerli bir cihaz numarası girin.", 0, cihazDeposu.boyut());
        if (secim == 0) {
            System.out.println("Silme işlemi iptal edildi.");
            return;
        }

        AkilliCihaz hedef = cihazBul(secim - 1);
        System.out.print("'" + hedef.getIsim() + "' silinsin mi? (e/h): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("e")) {
            System.out.println("Silme işlemi iptal edildi.");
            return;
        }

        cihazSil(secim - 1);
        System.out.println("Başarılı: '" + hedef.getIsim() + "' sistemden silindi.");
    }

    /**
     * Kullanıcıdan cihaz seçimi alarak cihaz durumlarını sıfırlar.
     *
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws GecersizDeger
     *             seçim geçersizse
     * @throws CihazBulunamadi
     *             seçilen cihaz bulunamazsa
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz yanıt vermezse
     */
    public void cihazSifirla(Scanner scanner) throws GecersizDeger, CihazBulunamadi, BaglantiHatasi, CihazTakilmasi {
        if (cihazDeposu.bosMu()) {
            System.out.println("Sıfırlanacak cihaz yok. Önce 'cihazekle' ile cihaz ekleyin.");
            return;
        }

        System.out.println("\n--- Sıfırlanacak Cihazı Seçin ---");
        for (int i = 0; i < cihazDeposu.boyut(); i++) {
            AkilliCihaz cihaz = cihazDeposu.getir(i);
            System.out.printf("%d. %s [%s]%n", i + 1, cihaz.getIsim(), cihaz.getClass().getSimpleName());
        }

        int secim = aralikliSayiOku(scanner, "Sıfırlanacak cihaz numarası (tümü için 0, iptal için -1): ",
                "Lütfen geçerli bir cihaz numarası girin.", -1, cihazDeposu.boyut());
        if (secim == -1) {
            System.out.println("Sıfırlama işlemi iptal edildi.");
            return;
        }
        if (secim == 0) {
            int adet = CihazSifirlayici.tumunuSifirla(cihazDeposu.hepsiniAl());
            loglayici.logla("Tüm cihazlar sıfırlandı (" + adet + ").");
            System.out.println("Başarılı: " + adet + " cihaz sıfırlandı.");
            kaydet();
            return;
        }

        AkilliCihaz hedef = cihazBul(secim - 1);
        CihazSifirlayici.sifirla(hedef);
        cihazDeposu.guncelle(secim - 1, hedef);
        loglayici.logla("Cihaz sıfırlandı: " + hedef.getIsim());
        System.out.println("Başarılı: '" + hedef.getIsim() + "' sıfırlandı.");
        kaydet();
    }

    /**
     * Kayıtlı cihazların tahmini enerji tüketimini yazdırır.
     *
     * @throws GecersizDeger
     *             cihaz verisi geçersizse
     */
    public void enerjiRaporu() throws GecersizDeger {
        if (cihazDeposu.bosMu()) {
            System.out.println("Enerji raporu için cihaz yok. Önce 'cihazekle' ile cihaz ekleyin.");
            return;
        }

        System.out.println("\n--- Tahmini Enerji Tüketimi ---");
        double saatlikToplam = 0.0;
        for (int i = 0; i < cihazDeposu.boyut(); i++) {
            AkilliCihaz cihaz = cihazDeposu.getir(i);
            double guc = EnerjiHesaplayici.anlikGucWatt(cihaz);
            double saatlik = EnerjiHesaplayici.saatlikTuketimKwh(cihaz);
            saatlikToplam += saatlik;
            System.out.printf("%d. %s [%s]: %.1f W, %.3f kWh/saat%n", i + 1, cihaz.getIsim(),
                    cihaz.getClass().getSimpleName(), guc, saatlik);
        }
        System.out.printf("Toplam: %.3f kWh/saat, %.3f kWh/gün%n%n", saatlikToplam, saatlikToplam * 24);
    }

    /**
     * Cihaz seçtirip özelliklerinin değiştirilmesini sağlar.
     *
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws GecersizDeger
     *             girilen değer veya seçim geçersizse
     * @throws CihazBulunamadi
     *             seçilen cihaz bulunamazsa
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz yanıt vermezse
     */
    public void cihazKontrol(Scanner scanner) throws GecersizDeger, CihazBulunamadi, BaglantiHatasi, CihazTakilmasi {
        if (cihazDeposu.bosMu()) {
            System.out.println("Kontrol edilecek cihaz yok. Önce 'cihazekle' ile cihaz ekleyin.");
            return;
        }

        System.out.println("\n--- Cihaz Seçin ---");
        for (int i = 0; i < cihazDeposu.boyut(); i++) {
            AkilliCihaz cihaz = cihazDeposu.getir(i);
            System.out.printf("%d. %s [%s]%n", i + 1, cihaz.getIsim(), cihaz.getClass().getSimpleName());
        }

        int secim = aralikliSayiOku(scanner, "Seçiminiz: ", "Lütfen geçerli bir cihaz numarası girin.", 1,
                cihazDeposu.boyut());
        AkilliCihaz secilen = cihazBul(secim - 1);
        System.out.println("\nSeçilen: " + secilen.getIsim() + " | " + secilen.durumBildir());
        System.out.println("--- İşlemler ---");
        Map<String, Object> oncekiOzellikler = CihazDonusturucu.kayitlaraCevir(List.of(secilen)).get(0).getOzellikler();

        try {
            if (secilen instanceof Kilit kilit) {
                kilitIslemleri(kilit, scanner);
                return;
            }

            acKapatIsle(secilen, scanner);
            parlaklikIsle(secilen, scanner);
            sesIsle(secilen, scanner);
            sicaklikIsle(secilen, scanner);
            programIsle(secilen, scanner);
            uzaktanKomutIsle(secilen, scanner);
            cihazaOzelIslemler(secilen, scanner);
            sensorIslemleri(secilen, scanner);
        } finally {
            Map<String, Object> sonrakiOzellikler = CihazDonusturucu.kayitlaraCevir(List.of(secilen)).get(0)
                    .getOzellikler();
            if (!oncekiOzellikler.equals(sonrakiOzellikler)) {
                cihazDeposu.guncelle(secim - 1, secilen);
                kaydet();
            }
        }
    }

    /**
     * Kilit türüne göre ekleme akışını yürütür.
     *
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws GecersizDeger
     *             tür veya isim geçersizse
     */
    private void kilitEkle(Scanner scanner) throws GecersizDeger {
        int tur = secimOku(scanner, "Kilit Türü", "Geçersiz kilit türü seçimi", "Dış Kapı Kilidi", "Oda Kilidi");
        String isim = isimOku(scanner);
        Kilit yeniCihaz = switch (tur) {
            case 1 -> new DisKapiKilidi(isim);
            case 2 -> new OdaKilidi(isim);
            default -> throw new GecersizDeger("Geçersiz kilit türü.");
        };
        cihazEkle(yeniCihaz);
    }

    /**
     * Aydınlatma türüne göre ekleme akışını yürütür.
     *
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws GecersizDeger
     *             tür veya isim geçersizse
     */
    private void aydinlatmaEkle(Scanner scanner) throws GecersizDeger {
        int tur = secimOku(scanner, "Aydınlatma Türü", "Geçersiz aydınlatma türü seçimi", "Abajur", "Tavan Lambası");
        String isim = isimOku(scanner);
        AydinlatmaCihazi yeniCihaz = switch (tur) {
            case 1 -> new Abajur(isim);
            case 2 -> new TavanLambasi(isim);
            default -> throw new GecersizDeger("Geçersiz aydınlatma türü.");
        };
        cihazEkle(yeniCihaz);
    }

    /**
     * Ses cihazı türüne göre ekleme akışını yürütür.
     *
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws GecersizDeger
     *             tür veya isim geçersizse
     */
    private void sesEkle(Scanner scanner) throws GecersizDeger {
        int tur = secimOku(scanner, "Ses Cihazı Türü", "Geçersiz ses cihazı türü seçimi", "Hoparlör", "Zil");
        String isim = isimOku(scanner);
        SesSistemi yeniCihaz = switch (tur) {
            case 1 -> new Hoparlor(isim);
            case 2 -> new Zil(isim);
            default -> throw new GecersizDeger("Geçersiz ses cihazı türü.");
        };
        cihazEkle(yeniCihaz);
    }

    /**
     * Sensör türüne göre ekleme akışını yürütür.
     *
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws GecersizDeger
     *             tür veya isim geçersizse
     */
    private void sensorEkle(Scanner scanner) throws GecersizDeger {
        int tur = secimOku(scanner, "Sensör Türü", "Geçersiz sensör türü seçimi", "Kapı Sensörü", "Pencere Sensörü",
                "Duman Sensörü", "Hareket Sensörü", "Su Baskını Sensörü");
        String isim = isimOku(scanner);
        Sensor yeniSensor = switch (tur) {
            case 1 -> new KapiSensoru(isim);
            case 2 -> new PencereSensoru(isim);
            case 3 -> new DumanSensoru(isim);
            case 4 -> new HareketSensoru(isim);
            case 5 -> new SuBaskiniSensoru(isim);
            default -> throw new GecersizDeger("Geçersiz sensör türü.");
        };
        cihazEkle(yeniSensor);
    }

    /**
     * Ekran türüne göre ekleme akışını yürütür.
     *
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws GecersizDeger
     *             tür veya isim geçersizse
     */
    private void ekranEkle(Scanner scanner) throws GecersizDeger {
        int tur = secimOku(scanner, "Ekran Türü", "Geçersiz ekran türü seçimi", "Monitör", "Televizyon");
        String isim = isimOku(scanner);
        Ekran yeniCihaz = switch (tur) {
            case 1 -> new Monitor(isim);
            case 2 -> new Televizyon(isim);
            default -> throw new GecersizDeger("Geçersiz ekran türü.");
        };
        cihazEkle(yeniCihaz);
    }

    /**
     * Ev aleti türüne göre ekleme akışını yürütür.
     *
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws GecersizDeger
     *             tür veya isim geçersizse
     */
    private void evAletiEkle(Scanner scanner) throws GecersizDeger {
        int tur = secimOku(scanner, "Ev Aleti Türü", "Geçersiz ev aleti türü seçimi", "Bulaşık Makinesi", "Buzdolabı",
                "Çamaşır Makinesi", "Fırın", "Mikrodalga Fırını", "Kahve Makinesi", "Mikser", "Robot Süpürge");
        String isim = isimOku(scanner);
        EvAleti yeniCihaz = switch (tur) {
            case 1 -> new BulasikMakinesi(isim);
            case 2 -> new Buzdolabi(isim);
            case 3 -> new CamasirMakinesi(isim);
            case 4 -> new Firin(isim);
            case 5 -> new MikrodalgaFirini(isim);
            case 6 -> new KahveMakinesi(isim);
            case 7 -> new Mikser(isim);
            case 8 -> new RobotSupurge(isim);
            default -> throw new GecersizDeger("Geçersiz ev aleti türü.");
        };
        cihazEkle(yeniCihaz);
    }

    /**
     * İklimlendirme türüne göre ekleme akışını yürütür.
     *
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws GecersizDeger
     *             tür veya isim geçersizse
     */
    private void iklimlendirmeEkle(Scanner scanner) throws GecersizDeger {
        int tur = secimOku(scanner, "İklimlendirme Türü", "Geçersiz iklimlendirme türü seçimi", "Klima", "Vantilatör",
                "Kombi", "Yoğuşmalı Kombi");
        String isim = isimOku(scanner);
        Iklimlendirme yeniCihaz = switch (tur) {
            case 1 -> new Klima(isim);
            case 2 -> new Vantilator(isim);
            case 3 -> new Kombi(isim);
            case 4 -> new YogusmaliKombi(isim);
            default -> throw new GecersizDeger("Geçersiz iklimlendirme türü.");
        };
        cihazEkle(yeniCihaz);
    }

    /**
     * Kilit cihazına özel işlemleri yürütür.
     *
     * @param kilit
     *            işlem yapılacak kilit
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws GecersizDeger
     *             seçim veya şifre geçersizse
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz yanıt vermezse
     */
    private void kilitIslemleri(Kilit kilit, Scanner scanner) throws GecersizDeger, BaglantiHatasi, CihazTakilmasi {
        System.out.println("1. Kilidi Aç (Şifreyle)");
        System.out.println("2. Kilitle");
        System.out.println("3. Şifre Değiştir");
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
                    loglayici.logla(disKapi.getIsim() + " otomatik kilit " + (yeniDurum ? "açıldı." : "kapatıldı."));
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
    }

    /**
     * Aç/kapat destekleyen cihazlar için işlem yapar.
     *
     * @param secilen
     *            seçilen cihaz
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz yanıt vermezse
     */
    private void acKapatIsle(AkilliCihaz secilen, Scanner scanner) throws BaglantiHatasi, CihazTakilmasi {
        if (!(secilen instanceof AcipKapatilabilir acKapa)) {
            return;
        }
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

    /**
     * Parlaklık ayarlanabilen cihazlar için parlaklık işlemini yürütür.
     *
     * @param secilen
     *            seçilen cihaz
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws GecersizDeger
     *             parlaklık değeri geçersizse
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     */
    private void parlaklikIsle(AkilliCihaz secilen, Scanner scanner) throws GecersizDeger, BaglantiHatasi {
        if (!(secilen instanceof ParlaklikAyarlanabilir parlaklik)) {
            return;
        }
        boolean geceModuAcildi = false;
        if (secilen instanceof Abajur abajur) {
            System.out.print("Gece modu açılsın mı? (e/h, atlamak için Enter): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("e")) {
                abajur.geceModuAc();
                loglayici.logla(abajur.getIsim() + " gece modu açıldı.");
                geceModuAcildi = true;
            }
        }
        if (geceModuAcildi) {
            return;
        }
        degerOku(scanner, "Yeni parlaklık (0-100, atlamak için Enter): ", girdi -> {
            int seviye = tamSayiOku(girdi, "Parlaklık sayı olmalıdır.");
            if (secilen instanceof AydinlatmaCihazi aydinlatma) {
                aydinlatma.setParlaklik(seviye);
            } else {
                parlaklik.parlaklikAyarla(seviye);
            }
            loglayici.logla(secilen.getIsim() + " parlaklık %" + seviye + " yapıldı.");
        });
    }

    /**
     * Ses ayarlanabilen cihazlar için ses işlemini yürütür.
     *
     * @param secilen
     *            seçilen cihaz
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws GecersizDeger
     *             ses seviyesi geçersizse
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz yanıt vermezse
     */
    private void sesIsle(AkilliCihaz secilen, Scanner scanner) throws GecersizDeger, BaglantiHatasi, CihazTakilmasi {
        if (secilen instanceof SesAyarlanabilir ses) {
            degerOku(scanner, "Yeni ses seviyesi (0-100, atlamak için Enter): ", girdi -> {
                int seviye = tamSayiOku(girdi, "Ses seviyesi sayı olmalıdır.");
                if (secilen instanceof SesSistemi sesSistemi) {
                    sesSistemi.setSesSeviyesi(seviye);
                } else {
                    ses.sesAyarla(seviye);
                }
                loglayici.logla(secilen.getIsim() + " ses seviyesi %" + seviye + " yapıldı.");
            });
        }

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
    }

    /**
     * Sıcaklık ayarlanabilen cihazlar için sıcaklık işlemini yürütür.
     *
     * @param secilen
     *            seçilen cihaz
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws GecersizDeger
     *             sıcaklık değeri geçersizse
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     */
    private void sicaklikIsle(AkilliCihaz secilen, Scanner scanner) throws GecersizDeger, BaglantiHatasi {
        if (!(secilen instanceof SicaklikAyarlanabilir sicaklik)) {
            return;
        }
        degerOku(scanner, "Yeni sıcaklık (atlamak için Enter): ", girdi -> {
            double derece = ondalikSayiOku(girdi, "Sıcaklık sayı olmalıdır.");
            sicaklik.sicaklikAyarla(derece);
            loglayici.logla(secilen.getIsim() + " sıcaklık " + derece + " yapıldı.");
        });
    }

    /**
     * Programlanabilir cihazlar için program ekleme, silme ve temizleme işlemini
     * yürütür.
     *
     * @param secilen
     *            seçilen cihaz
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws GecersizDeger
     *             program bilgisi geçersizse
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz yanıt vermezse
     */
    private void programIsle(AkilliCihaz secilen, Scanner scanner)
            throws GecersizDeger, BaglantiHatasi, CihazTakilmasi {
        if (!(secilen instanceof Programlanabilir programlanabilir)) {
            return;
        }
        Set<Program> programlar = programlanabilir.benzersizProgramlar();
        System.out.println("--- Programlar (" + programlar.size() + ") ---");
        for (Program program : programlar) {
            System.out.println("  " + program);
        }
        System.out.println("1. Program Ekle  |  2. Program Sil  |  3. Tümünü Temizle");
        System.out.print("İşlem (atlamak için Enter): ");
        String islem = scanner.nextLine().trim();

        switch (islem) {
            case "1" -> {
                System.out.print("Program ID: ");
                String id = scanner.nextLine().trim();
                System.out.print("Program adı: ");
                String ad = scanner.nextLine().trim();
                System.out.print("Zamanlama: ");
                String zamanlama = scanner.nextLine().trim();
                System.out.print("Eylem: ");
                String eylem = scanner.nextLine().trim();
                System.out.print("Aktif mi? (e/h): ");
                boolean aktif = scanner.nextLine().trim().equalsIgnoreCase("e");
                try {
                    programlanabilir.programEkle(new Program(id, ad, zamanlama, eylem, aktif));
                } catch (IllegalArgumentException e) {
                    throw new GecersizDeger(e.getMessage(), e);
                }
                loglayici.logla(secilen.getIsim() + " program eklendi: " + id);
            }
            case "2" -> {
                System.out.print("Silinecek program ID: ");
                String id = scanner.nextLine().trim();
                boolean silindi = programlanabilir.programSil(id);
                System.out.println(silindi ? "Program silindi." : "Program bulunamadı.");
                if (silindi) {
                    loglayici.logla(secilen.getIsim() + " program silindi: " + id);
                }
            }
            case "3" -> {
                programlanabilir.tumProgramlariTemizle();
                System.out.println("Tüm programlar temizlendi.");
                loglayici.logla(secilen.getIsim() + " tüm programları temizlendi.");
            }
            case "" -> {
            }
            default -> throw new GecersizDeger("Geçersiz program işlemi: " + islem);
        }
    }

    /**
     * Uzaktan kontrol edilebilen cihazlara komut gönderilmesini sağlar.
     *
     * @param secilen
     *            seçilen cihaz
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws GecersizDeger
     *             komut geçersizse
     */
    private void uzaktanKomutIsle(AkilliCihaz secilen, Scanner scanner) throws BaglantiHatasi, GecersizDeger {
        if (!(secilen instanceof UzaktanKontrolEdilebilir uzaktan)) {
            return;
        }
        System.out.print("Bağlantı durumu (1: Bağla, 2: Kes, atlamak için Enter): ");
        String baglantiSecimi = scanner.nextLine().trim();
        if (baglantiSecimi.equals("1")) {
            uzaktan.baglantiDurumuAyarla(true);
            loglayici.logla(secilen.getIsim() + " bağlantısı kuruldu.");
        } else if (baglantiSecimi.equals("2")) {
            uzaktan.baglantiDurumuAyarla(false);
            loglayici.logla(secilen.getIsim() + " bağlantısı kesildi.");
        }
        System.out.print("Uzaktan komut (atlamak için Enter): ");
        String komut = scanner.nextLine().trim();
        if (komut.isEmpty()) {
            return;
        }
        uzaktan.uzaktanKomutGonder(komut);
        loglayici.logla(secilen.getIsim() + " uzaktan komut gönderildi: " + komut);
    }

    /**
     * Cihaz türüne özel ek özellik işlemlerini yürütür.
     *
     * @param secilen
     *            seçilen cihaz
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @throws GecersizDeger
     *             girilen değer geçersizse
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz yanıt vermezse
     */
    private void cihazaOzelIslemler(AkilliCihaz secilen, Scanner scanner)
            throws GecersizDeger, BaglantiHatasi, CihazTakilmasi {
        if (secilen instanceof Televizyon televizyon) {
            degerOku(scanner, "Yeni kanal numarası (atlamak için Enter): ", girdi -> {
                int kanal = tamSayiOku(girdi, "Kanal numarası sayı olmalıdır.");
                televizyon.kanalDegistir(kanal);
                loglayici.logla(televizyon.getIsim() + " kanalı " + kanal + " yapıldı.");
            });
        } else if (secilen instanceof MikrodalgaFirini mikrodalga) {
            degerOku(scanner, "Yeni güç seviyesi (atlamak için Enter): ", girdi -> {
                int guc = tamSayiOku(girdi, "Güç seviyesi sayı olmalıdır.");
                mikrodalga.gucAyarla(guc);
                loglayici.logla(mikrodalga.getIsim() + " gücü " + guc + " yapıldı.");
            });
        } else if (secilen instanceof Mikser mikser) {
            degerOku(scanner, "Yeni hız (atlamak için Enter): ", girdi -> {
                int hiz = tamSayiOku(girdi, "Hız sayı olmalıdır.");
                mikser.hizAyarla(hiz);
                loglayici.logla(mikser.getIsim() + " hızı " + hiz + " yapıldı.");
            });
        } else if (secilen instanceof Vantilator vantilator) {
            degerOku(scanner, "Yeni hız (atlamak için Enter): ", girdi -> {
                int hiz = tamSayiOku(girdi, "Hız sayı olmalıdır.");
                vantilator.hizAyarla(hiz);
                loglayici.logla(vantilator.getIsim() + " hızı " + hiz + " yapıldı.");
            });
        } else if (secilen instanceof RobotSupurge robot) {
            System.out.println("1. Temizliği Başlat  |  2. Temizliği Durdur  |  3. Şarj Et");
            System.out.print("İşlem (atlamak için Enter): ");
            String islem = scanner.nextLine().trim();
            switch (islem) {
                case "1" -> {
                    robot.temizlikBaslat();
                    loglayici.logla(robot.getIsim() + " temizliğe başladı.");
                }
                case "2" -> {
                    robot.temizlikDurdur();
                    loglayici.logla(robot.getIsim() + " temizliği durdurdu.");
                }
                case "3" -> {
                    robot.sarjEt();
                    loglayici.logla(robot.getIsim() + " şarj edildi.");
                }
                case "" -> {
                }
                default -> throw new GecersizDeger("Geçersiz Robot Süpürge işlemi: " + islem);
            }
        } else if (secilen instanceof KahveMakinesi kahve) {
            System.out.print("Kahve türü (atlamak için Enter): ");
            String tur = scanner.nextLine().trim();
            if (!tur.isEmpty()) {
                kahve.kahveYap(tur);
                loglayici.logla(kahve.getIsim() + " " + tur + " hazırladı.");
            }
        }
    }

    /**
     * Sensör simülasyonu işlemlerini yürütür.
     *
     * @param secilen
     *            seçilen cihaz
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     */
    private void sensorIslemleri(AkilliCihaz secilen, Scanner scanner) {
        if (!(secilen instanceof Sensor sensor)) {
            return;
        }

        System.out.print("Sensör aktif mi? (e/h, atlamak için Enter): ");
        String aktifCevabi = scanner.nextLine().trim();
        if (aktifCevabi.equalsIgnoreCase("e")) {
            sensor.aktifEt();
            loglayici.logla(sensor.getIsim() + " aktif edildi.");
        } else if (aktifCevabi.equalsIgnoreCase("h")) {
            sensor.devreDisiBirak();
            loglayici.logla(sensor.getIsim() + " devre dışı bırakıldı.");
        }

        if (sensor instanceof AciklikSensoru aciklik) {
            System.out.print(
                    "Sensör açık (tetiklenmiş) olarak işaretlensin mi? (e/h) (susturma işlemi için 'h' basın): ");
            String cevap = scanner.nextLine().trim();
            if (cevap.equalsIgnoreCase("e")) {
                aciklik.durumGuncelle(true);
                aciklik.kayitEkle("Açıklık algılandı.", true);
                loglayici.logla(aciklik.getIsim() + " açıklık simülasyonu tetiklendi.");
            } else if (cevap.equalsIgnoreCase("h")) {
                aciklik.durumGuncelle(false);
                aciklik.alarmiSustur();
                aciklik.kayitEkle("Normal duruma döndü.", false);
                loglayici.logla(aciklik.getIsim() + " normal duruma döndü ve alarm susturuldu.");
            }
        } else if (sensor instanceof DumanSensoru duman) {
            System.out.print("Duman simülasyonu tetiklensin mi? (e/h) (susturma işlemi için 'h' basın): ");
            String cevap = scanner.nextLine().trim();
            if (cevap.equalsIgnoreCase("e")) {
                duman.dumanDurumuGuncelle(true);
                duman.kayitEkle("Duman algılandı.", true);
                loglayici.logla(duman.getIsim() + " duman simülasyonu tetiklendi.");
            } else if (cevap.equalsIgnoreCase("h")) {
                duman.dumanDurumuGuncelle(false);
                duman.alarmiSustur();
                duman.kayitEkle("Duman normale döndü.", false);
                loglayici.logla(duman.getIsim() + " normal duruma döndü ve alarm susturuldu.");
            }
        } else if (sensor instanceof HareketSensoru hareket) {
            System.out.print("Hareket simülasyonu tetiklensin mi? (e/h) (susturma işlemi için 'h' basın): ");
            String cevap = scanner.nextLine().trim();
            if (cevap.equalsIgnoreCase("e")) {
                hareket.hareketDurumuGuncelle(true);
                hareket.kayitEkle("Hareket algılandı.", true);
                loglayici.logla(hareket.getIsim() + " hareket simülasyonu tetiklendi.");
            } else if (cevap.equalsIgnoreCase("h")) {
                hareket.hareketDurumuGuncelle(false);
                hareket.alarmiSustur();
                hareket.kayitEkle("Hareket normale döndü.", false);
                loglayici.logla(hareket.getIsim() + " normal duruma döndü ve alarm susturuldu.");
            }
        } else if (sensor instanceof SuBaskiniSensoru su) {
            System.out.print("Su baskını simülasyonu tetiklensin mi? (e/h) (susturma işlemi için 'h' basın): ");
            String cevap = scanner.nextLine().trim();
            if (cevap.equalsIgnoreCase("e")) {
                su.suDurumuGuncelle(true);
                su.kayitEkle("Su baskını algılandı.", true);
                loglayici.logla(su.getIsim() + " su baskını simülasyonu tetiklendi.");
            } else if (cevap.equalsIgnoreCase("h")) {
                su.suDurumuGuncelle(false);
                su.alarmiSustur();
                su.kayitEkle("Su baskını normale döndü.", false);
                loglayici.logla(su.getIsim() + " normal duruma döndü ve alarm susturuldu.");
            }
        }

        if (sensor instanceof HareketAlgilayabilir hareketAlgilayabilir) {
            System.out.println(
                    "Son 24 saatte hareket: " + (hareketAlgilayabilir.son24SaatteHareketVarMi() ? "Evet" : "Hayır"));
        }
        System.out
                .println(sensor.getIsim() + " son 7 gün kayıt sayısı: " + sensor.kaydiAl().sonHaftakiVeriler().size());
    }

    /**
     * Veritabanı varsa kayıtlı cihazları yükler; hata durumunda uyarı verir.
     */
    private void veritabaniYukle() {
        if (veritabani == null) {
            return;
        }
        try {
            List<AkilliCihaz> yuklenenler = veritabani.cihazlariYukle();
            for (AkilliCihaz cihaz : yuklenenler) {
                if (cihaz instanceof Sensor sensor) {
                    sensor.alarmBagla(sistemAlarmi);
                }
                cihazDeposu.ekle(cihaz);
            }
            if (!yuklenenler.isEmpty()) {
                loglayici.logla("Veritabanından " + yuklenenler.size() + " cihaz yüklendi.");
            }
        } catch (GecersizDeger e) {
            Path yedek = veritabani.bozukDosyayiYedekle();
            String yedekBilgisi = yedek == null ? "" : " Bozuk dosya yedeklendi: " + yedek;
            System.err.println("Veritabanı okunamadı: " + e.getMessage() + yedekBilgisi);
            loglayici.logla("Veritabanı okuma hatası: " + e.getMessage() + yedekBilgisi);
        }
    }

    /**
     * Cihaz listesini veritabanına kaydeder; hata durumunda uyarı verir.
     */
    private void kaydet() {
        if (veritabani == null) {
            return;
        }
        try {
            veritabani.cihazlariKaydet(cihazDeposu.hepsiniAl());
        } catch (GecersizDeger e) {
            System.err.println("Veritabanı kaydedilemedi: " + e.getMessage());
            loglayici.logla("Veritabanı kaydetme hatası: " + e.getMessage());
        }
    }

    /**
     * Kullanıcıdan numaralı seçenek listesinden bir seçim okur.
     *
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @param baslik
     *            menü başlığı
     * @param hataMesaji
     *            geçersiz seçim mesajı
     * @param secenekler
     *            menü seçenekleri
     * @return seçilen seçeneğin bir tabanlı numarası
     * @throws GecersizDeger
     *             seçim geçersizse
     */
    private int secimOku(Scanner scanner, String baslik, String hataMesaji, String... secenekler) throws GecersizDeger {
        System.out.println("\n--- " + baslik + " ---");
        for (int i = 0; i < secenekler.length; i++) {
            System.out.printf("%d. %s%n", i + 1, secenekler[i]);
        }
        while (true) {
            System.out.printf("Seçiminiz (1-%d): ", secenekler.length);
            if (!scanner.hasNextLine()) {
                throw new GecersizDeger("Girdi akışı sonlandı.");
            }
            String girdi = scanner.nextLine().trim();
            try {
                int secim = tamSayiOku(girdi, hataMesaji);
                if (secim >= 1 && secim <= secenekler.length) {
                    return secim;
                }
                System.out.println("Hata: " + hataMesaji + ": " + girdi + " Lütfen tekrar deneyin.");
            } catch (GecersizDeger e) {
                System.out.println("Hata: " + e.getMessage() + " Lütfen tekrar deneyin.");
            }
        }
    }

    /**
     * Kullanıcıdan cihaz ismi okur.
     *
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @return cihaz ismi
     * @throws GecersizDeger
     *             isim boşsa
     */
    private String isimOku(Scanner scanner) throws GecersizDeger {
        System.out.print("Cihaz ismi giriniz: ");
        String isim = scanner.nextLine().trim();
        if (isim.isBlank()) {
            throw new GecersizDeger("Cihaz ismi boş olamaz.");
        }
        return isim;
    }

    /**
     * İstemi yazdırıp kullanıcıdan tam sayı okur.
     *
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @param soru
     *            kullanıcıya gösterilecek istem
     * @param hataMesaji
     *            geçersiz sayı mesajı
     * @return okunan tam sayı
     * @throws GecersizDeger
     *             girdi sayı değilse
     */
    private int sayiOku(Scanner scanner, String soru, String hataMesaji) throws GecersizDeger {
        while (true) {
            System.out.print(soru);
            if (!scanner.hasNextLine()) {
                throw new GecersizDeger("Girdi akışı sonlandı.");
            }
            String girdi = scanner.nextLine().trim();
            try {
                return tamSayiOku(girdi, hataMesaji);
            } catch (GecersizDeger e) {
                System.out.println("Hata: " + e.getMessage() + " Lütfen tekrar deneyin.");
            }
        }
    }

    /**
     * İstemi yazdırıp kullanıcıdan belirli aralıkta bir tam sayı okur.
     *
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @param soru
     *            kullanıcıya gösterilecek istem
     * @param hataMesaji
     *            geçersiz değer mesajı
     * @param min
     *            kabul edilen en küçük değer
     * @param max
     *            kabul edilen en büyük değer
     * @return aralık içindeki sayı
     * @throws GecersizDeger
     *             girdi akışı sonlanırsa
     */
    private int aralikliSayiOku(Scanner scanner, String soru, String hataMesaji, int min, int max)
            throws GecersizDeger {
        while (true) {
            int secim = sayiOku(scanner, soru, hataMesaji);
            if (secim >= min && secim <= max) {
                return secim;
            }
            System.out.println("Hata: " + hataMesaji + ": " + secim + " Lütfen tekrar deneyin.");
        }
    }

    /**
     * Kullanıcıdan isteğe bağlı bir değer okuyup geçerli olana kadar işler.
     *
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     * @param soru
     *            kullanıcıya gösterilecek istem
     * @param isleyici
     *            girilen değeri uygulayan işleyici
     * @throws GecersizDeger
     *             girdi akışı sonlanırsa
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     */
    private void degerOku(Scanner scanner, String soru, GirisIsleyici isleyici) throws GecersizDeger, BaglantiHatasi {
        while (true) {
            System.out.print(soru);
            if (!scanner.hasNextLine()) {
                throw new GecersizDeger("Girdi akışı sonlandı.");
            }
            String girdi = scanner.nextLine().trim();
            if (girdi.isEmpty()) {
                return;
            }
            try {
                isleyici.isle(girdi);
                return;
            } catch (GecersizDeger e) {
                System.out.println("Hata: " + e.getMessage() + " Lütfen tekrar deneyin.");
            }
        }
    }

    /** Kullanıcı girdisini uygulayan işleyici arayüzü. */
    @FunctionalInterface
    private interface GirisIsleyici {
        void isle(String girdi) throws GecersizDeger, BaglantiHatasi;
    }

    /**
     * Metni tam sayıya çevirir.
     *
     * @param girdi
     *            sayı metni
     * @param hataMesaji
     *            geçersiz sayı mesajı
     * @return tam sayı değeri
     * @throws GecersizDeger
     *             metin sayı değilse
     */
    private int tamSayiOku(String girdi, String hataMesaji) throws GecersizDeger {
        try {
            return Integer.parseInt(girdi);
        } catch (NumberFormatException e) {
            throw new GecersizDeger(hataMesaji, e);
        }
    }

    /**
     * Metni ondalıklı sayıya çevirir.
     *
     * @param girdi
     *            sayı metni
     * @param hataMesaji
     *            geçersiz sayı mesajı
     * @return ondalıklı sayı değeri
     * @throws GecersizDeger
     *             metin sayı değilse
     */
    private double ondalikSayiOku(String girdi, String hataMesaji) throws GecersizDeger {
        try {
            return Double.parseDouble(girdi.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new GecersizDeger(hataMesaji, e);
        }
    }

    /**
     * Kullanıcıdan sıralama ölçütü alarak cihazları sıralar ve listeler.
     */
    public void cihazlariSirala(Scanner scanner) throws GecersizDeger {
        if (cihazDeposu.bosMu()) {
            System.out.println("Sıralanacak cihaz yok. Önce 'cihazekle' ile cihaz ekleyin.");
            return;
        }

        int secim = secimOku(scanner, "Sıralama Ölçütü Seçin", "Geçersiz sıralama seçimi",
                "İsme göre (A-Z / Doğal sıralama)", "Enerji tüketimine göre (Yüksekten düşüğe)",
                "Cihaz türüne göre (A-Z)", "Kat numarasına göre");

        List<AkilliCihaz> siraliListe = cihazDeposu.siralamayaHazirListeAl();
        String baslik;

        switch (secim) {
            case 1 -> {
                Collections.sort(siraliListe);
                baslik = "İsme Göre Sıralı Cihazlar";
            }
            case 2 -> {
                siraliListe.sort(new EnerjiTuketimComparator());
                baslik = "Enerji Tüketimine Göre Sıralı Cihazlar";
            }
            case 3 -> {
                siraliListe.sort(new CihazTuruComparator());
                baslik = "Türe Göre Sıralı Cihazlar";
            }
            case 4 -> {
                Comparator<AkilliCihaz> katKarsilastirici = new Comparator<>() {
                    @Override
                    public int compare(AkilliCihaz a, AkilliCihaz b) {
                        int sonuc = Byte.compare(a.getKatNo(), b.getKatNo());
                        return sonuc != 0 ? sonuc : a.compareTo(b);
                    }
                };
                siraliListe.sort(katKarsilastirici);
                baslik = "Kat Numarasına Göre Sıralı Cihazlar";
            }
            default -> throw new GecersizDeger("Geçersiz sıralama seçimi.");
        }

        CihazDeposu.listeyiYazdir(siraliListe, baslik);
        CihazDeposu.ozetYazdir(siraliListe);
    }

    /**
     * Arka plan threadi tarafından çağrılan eş zamanlı kayıt metodu
     */
    public synchronized void otomatikKaydet() {
        if (!cihazDeposu.bosMu()) {
            kaydet();
            loglayici.logla("Otomatik kayıt tamamlandı (" + cihazDeposu.boyut() + " cihaz).");
        }
    }
}
