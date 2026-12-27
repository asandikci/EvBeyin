package com.evbeyin.kullanici;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

import com.evbeyin.istisna.GecersizDeger;
import com.evbeyin.veritabani.JsonYardimci;
import com.evbeyin.veritabani.VeritabaniDosya;
import com.evbeyin.yardimci.Loglayici;

/**
 * Kullanıcı kayıt, JSON dosyasında saklama ve aktif oturum işlemlerini yönetir.
 */
public class KullaniciYoneticisi {

    private static final Path KULLANICI_DOSYASI = Path.of("veritabani", "kullanicilar.json");

    private final Loglayici loglayici;
    private final Map<String, Kullanici> kullanicilar = new LinkedHashMap<>();
    private Kullanici aktifKullanici;

    public KullaniciYoneticisi(Loglayici loglayici) {
        this.loglayici = loglayici;
        kullanicilariYukle();
    }

    /**
     * Konsoldan kullanıcı bilgilerini alarak oturumu başlatır; yeni kullanıcıysa
     * JSON dosyasına kaydeder.
     *
     * @param scanner
     *            kullanıcı girdilerini okuyan tarayıcı
     */
    public void oturumBaslat(Scanner scanner) {
        System.out.println("=== Ev Beyin Akıllı Ev Yönetim Sistemi ===");

        if (!kullanicilar.isEmpty()) {
            List<String> isimler = new ArrayList<>();
            for (Kullanici k : kullanicilar.values()) {
                isimler.add(k.getIsim());
            }
            System.out.println("Kayıtlı kullanıcılar: " + String.join(", ", isimler));
        }

        System.out.print("Adınız: ");
        if (!scanner.hasNextLine()) {
            System.out.println("\nGirdi akışı sonlandı, oturum başlatılamadı.");
            return;
        }
        String isim = scanner.nextLine().trim();
        if (isim.isBlank()) {
            isim = "Misafir";
        }

        String anahtar = isim.toLowerCase(Locale.ROOT);
        Kullanici mevcut = kullanicilar.get(anahtar);
        if (mevcut != null) {
            this.aktifKullanici = mevcut;
            loglayici.logla("Kayıtlı kullanıcı giriş yaptı: " + aktifKullanici);
            System.out.println("Tekrar hoş geldiniz, " + aktifKullanici + "!");
            System.out.println(mevcut.rolAciklamasi() + "\n");
            return;
        }

        KullaniciRol rol = null;
        while (rol == null) {
            System.out.print("Rolünüz (1: Ev Sahibi, 2: Misafir): ");
            if (!scanner.hasNextLine()) {
                System.out.println("\nGirdi akışı sonlandı, oturum başlatılamadı.");
                return;
            }
            String rolSecim = scanner.nextLine().trim();
            if (rolSecim.equals("1")) {
                rol = KullaniciRol.EV_SAHIBI;
            } else if (rolSecim.equals("2")) {
                rol = KullaniciRol.MISAFIR;
            } else {
                System.out.println("Hata: Geçersiz rol seçimi: '" + rolSecim + "'. Lütfen 1 veya 2 girin.");
                loglayici.logla("Geçersiz rol seçimi: " + rolSecim);
            }
        }

        Kullanici yeniKullanici = new Kullanici(isim, rol);
        this.aktifKullanici = yeniKullanici;
        kullanicilar.put(anahtar, yeniKullanici);
        kullanicilariKaydet();

        loglayici.logla("Yeni kullanıcı kaydedildi ve oturum başlatıldı: " + aktifKullanici);
        System.out.println("Kaydınız tamamlandı. Hoş geldiniz, " + aktifKullanici + "!");
        System.out.println(yeniKullanici.rolAciklamasi() + "\n");
    }

    private void kullanicilariYukle() {
        if (!Files.exists(KULLANICI_DOSYASI)) {
            return;
        }
        try {
            String icerik = VeritabaniDosya.oku(KULLANICI_DOSYASI);
            if (icerik.isBlank()) {
                return;
            }

            Object kok = JsonYardimci.oku(icerik);
            if (!(kok instanceof Map<?, ?> kokHaritasi)) {
                return;
            }

            Object listeNesnesi = kokHaritasi.get("kullanicilar");
            if (!(listeNesnesi instanceof List<?> liste)) {
                return;
            }

            for (Object eleman : liste) {
                if (!(eleman instanceof Map<?, ?> kayit)) {
                    continue;
                }
                Object isimObj = kayit.get("isim");
                Object rolObj = kayit.get("rol");
                if (isimObj instanceof String isim && rolObj instanceof String rolMetni && !isim.isBlank()
                        && !rolMetni.isBlank()) {
                    try {
                        KullaniciRol rol = KullaniciRol.cozumle(rolMetni);
                        Object noObj = kayit.get("kullaniciNo");
                        long kullaniciNo = noObj instanceof Number sayi ? sayi.longValue() : 0L;
                        Kullanici kullanici = new Kullanici(isim, rol, null, kullaniciNo);
                        Object epostaObj = kayit.get("eposta");
                        if (epostaObj instanceof String eposta && !eposta.isBlank()) {
                            try {
                                kullanici.setEposta(eposta);
                            } catch (GecersizDeger e) {
                                loglayici.logla("Kullanıcı e-postası geçersiz, atlandı: " + e.getMessage());
                            }
                        }
                        kullanicilar.put(isim.toLowerCase(Locale.ROOT), kullanici);
                    } catch (GecersizDeger e) {
                        loglayici.logla("Kullanıcı kaydı atlandı: " + e.getMessage());
                    }
                }
            }
        } catch (IOException | GecersizDeger e) {
            System.err.println("Kullanıcı dosyası okunamadı: " + e.getMessage());
            loglayici.logla("Kullanıcı dosyası okuma hatası: " + e.getMessage());
        }
    }

    private void kullanicilariKaydet() {
        Map<String, Object> kok = new LinkedHashMap<>();
        kok.put("surum", 1);

        List<Map<String, Object>> liste = new ArrayList<>();
        for (Kullanici kullanici : kullanicilar.values()) {
            Map<String, Object> kayit = new LinkedHashMap<>();
            kayit.put("kullaniciNo", kullanici.getKullaniciNo());
            kayit.put("isim", kullanici.getIsim());
            kayit.put("rol", kullanici.getRolEnum().name());
            kayit.put("eposta", kullanici.getEposta());
            liste.add(kayit);
        }
        kok.put("kullanicilar", liste);

        try {
            String json = JsonYardimci.yaz(kok);
            VeritabaniDosya.atomikYaz(KULLANICI_DOSYASI, json);
        } catch (IOException | GecersizDeger e) {
            System.err.println("Kullanıcı dosyası yazılamadı: " + e.getMessage());
            loglayici.logla("Kullanıcı dosyası yazma hatası: " + e.getMessage());
        }
    }

    public Kullanici getAktifKullanici() {
        return aktifKullanici;
    }

    public String getAktifKullaniciMetni() {
        return aktifKullanici == null ? "Oturum yok" : aktifKullanici.toString();
    }
}
