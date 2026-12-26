package com.evbeyin.kullanici;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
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
import com.evbeyin.yardimci.Loglayici;

/**
 * Kullanıcı kayıt, JSON dosyasında saklama ve aktif oturum işlemlerini yönetir.
 */
public class KullaniciYoneticisi {

    private static final Path KULLANICI_DOSYASI = Path.of("kullanicilar.json");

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
        String isim = scanner.nextLine().trim();
        if (isim.isBlank()) {
            isim = "Misafir";
        }

        String anahtar = isim.toLowerCase(Locale.ROOT);
        Kullanici mevcut = kullanicilar.get(anahtar);
        if (mevcut != null) {
            this.aktifKullanici = mevcut;
            loglayici.logla("Kayıtlı kullanıcı giriş yaptı: " + aktifKullanici);
            System.out.println("Tekrar hoş geldiniz, " + aktifKullanici + "!\n");
            return;
        }

        System.out.print("Rolünüz (1: Ev Sahibi, 2: Misafir): ");
        String rolSecim = scanner.nextLine().trim();
        String rol = rolSecim.equals("1") ? "Ev Sahibi" : "Misafir";

        Kullanici yeniKullanici = new Kullanici(isim, rol);
        this.aktifKullanici = yeniKullanici;
        kullanicilar.put(anahtar, yeniKullanici);
        kullanicilariKaydet();

        loglayici.logla("Yeni kullanıcı kaydedildi ve oturum başlatıldı: " + aktifKullanici);
        System.out.println("Kaydınız tamamlandı. Hoş geldiniz, " + aktifKullanici + "!\n");
    }

    private void kullanicilariYukle() {
        if (!Files.exists(KULLANICI_DOSYASI)) {
            return;
        }
        try {
            String icerik = Files.readString(KULLANICI_DOSYASI, StandardCharsets.UTF_8);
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
                if (isimObj instanceof String isim && rolObj instanceof String rol && !isim.isBlank()
                        && !rol.isBlank()) {
                    kullanicilar.put(isim.toLowerCase(Locale.ROOT), new Kullanici(isim, rol));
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
            kayit.put("isim", kullanici.getIsim());
            kayit.put("rol", kullanici.getRol());
            liste.add(kayit);
        }
        kok.put("kullanicilar", liste);

        try {
            String json = JsonYardimci.yaz(kok);
            Files.writeString(KULLANICI_DOSYASI, json, StandardCharsets.UTF_8);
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
