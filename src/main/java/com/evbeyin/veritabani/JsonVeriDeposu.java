package com.evbeyin.veritabani;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.evbeyin.istisna.GecersizDeger;

/**
 * Cihaz kayıtlarını JSON dosyasında saklayan depo.
 */
public class JsonVeriDeposu implements VeriDeposu {

    @Override
    public List<CihazKaydi> oku(Path dosya) throws GecersizDeger {
        if (!Files.exists(dosya)) {
            return List.of();
        }
        String icerik;
        try {
            icerik = VeritabaniDosya.oku(dosya);
        } catch (IOException e) {
            throw new GecersizDeger("JSON veritabanı okunamadı: " + e.getMessage(), e);
        }
        if (icerik.isBlank()) {
            return List.of();
        }

        Object kok = JsonYardimci.oku(icerik);
        if (!(kok instanceof Map<?, ?> kokHaritasi)) {
            throw new GecersizDeger("JSON kökü nesne olmalıdır.");
        }
        Object surum = kokHaritasi.get("surum");
        if (surum != null && (!(surum instanceof Number sayi) || sayi.doubleValue() != 1.0)) {
            throw new GecersizDeger("Desteklenmeyen JSON veritabanı sürümü: " + surum);
        }
        Object cihazlarDegeri = kokHaritasi.get("cihazlar");
        if (cihazlarDegeri == null) {
            return List.of();
        }
        if (!(cihazlarDegeri instanceof List<?> cihazListesi)) {
            throw new GecersizDeger("JSON içindeki 'cihazlar' alanı liste olmalıdır.");
        }

        List<CihazKaydi> kayitlar = new ArrayList<>();
        for (Object eleman : cihazListesi) {
            if (!(eleman instanceof Map<?, ?> cihazHaritasi)) {
                throw new GecersizDeger("Her cihaz kaydı JSON nesnesi olmalıdır.");
            }
            String tur = metinOku(cihazHaritasi, "tur", true);
            String isim = metinOku(cihazHaritasi, "isim", true);
            Map<String, Object> ozellikler = new LinkedHashMap<>();
            Object ozelliklerDegeri = cihazHaritasi.get("ozellikler");
            if (ozelliklerDegeri != null) {
                if (!(ozelliklerDegeri instanceof Map<?, ?> ozellikHaritasi)) {
                    throw new GecersizDeger("Cihazın 'ozellikler' alanı nesne olmalıdır: " + isim);
                }
                for (Map.Entry<?, ?> giris : ozellikHaritasi.entrySet()) {
                    ozellikler.put(String.valueOf(giris.getKey()), giris.getValue());
                }
            }
            kayitlar.add(new CihazKaydi(tur, isim, ozellikler));
        }
        return kayitlar;
    }

    @Override
    public void yaz(Path dosya, List<CihazKaydi> kayitlar) throws GecersizDeger {
        Map<String, Object> kok = new LinkedHashMap<>();
        kok.put("surum", 1);
        List<Object> cihazlar = new ArrayList<>();
        for (CihazKaydi kayit : kayitlar) {
            Map<String, Object> cihaz = new LinkedHashMap<>();
            cihaz.put("tur", kayit.getTur());
            cihaz.put("isim", kayit.getIsim());
            cihaz.put("ozellikler", kayit.getOzellikler());
            cihazlar.add(cihaz);
        }
        kok.put("cihazlar", cihazlar);

        String icerik = JsonYardimci.yaz(kok);
        try {
            VeritabaniDosya.atomikYaz(dosya, icerik);
        } catch (IOException e) {
            throw new GecersizDeger("JSON veritabanı yazılamadı: " + e.getMessage(), e);
        }
    }

    private String metinOku(Map<?, ?> harita, String anahtar, boolean zorunlu) throws GecersizDeger {
        Object deger = harita.get(anahtar);
        if (deger == null) {
            if (zorunlu) {
                throw new GecersizDeger("JSON cihaz kaydında '" + anahtar + "' alanı eksik.");
            }
            return null;
        }
        if (!(deger instanceof String metin)) {
            throw new GecersizDeger("JSON cihaz kaydında '" + anahtar + "' alanı metin olmalıdır.");
        }
        return metin;
    }
}
