package com.evbeyin.veritabani;

import java.nio.file.Path;
import java.util.List;

import com.evbeyin.istisna.GecersizDeger;

/**
 * Cihaz kayıtlarını bir dosyadan okuyup dosyaya yazan depo arayüzü.
 */
public interface VeriDeposu {

    /**
     * Dosyadaki cihaz kayıtlarını okur.
     *
     * @param dosya
     *            veritabanı dosyası
     * @return cihaz kayıtları
     * @throws GecersizDeger
     *             dosya okunamaz veya içerik geçersizse
     */
    List<CihazKaydi> oku(Path dosya) throws GecersizDeger;

    /**
     * Cihaz kayıtlarını dosyaya yazar.
     *
     * @param dosya
     *            veritabanı dosyası
     * @param kayitlar
     *            yazılacak kayıtlar
     * @throws GecersizDeger
     *             dosya yazılamaz veya içerik dönüştürülemezse
     */
    void yaz(Path dosya, List<CihazKaydi> kayitlar) throws GecersizDeger;

    /**
     * Dosyada hiç cihaz kaydı olup olmadığını döndürür.
     *
     * @param dosya
     *            veritabanı dosyası
     * @return kayıt yoksa true
     * @throws GecersizDeger
     *             dosya okunamaz veya içerik geçersizse
     */
    default boolean bosMu(Path dosya) throws GecersizDeger {
        return oku(dosya).isEmpty();
    }
}
