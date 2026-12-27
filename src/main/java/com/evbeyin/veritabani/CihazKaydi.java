package com.evbeyin.veritabani;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Bir cihazın türü, ismi ve özelliklerini taşıyan veritabanı kaydı. Bu sınıf
 * bir varlık modeli değil, kalıcılık katmanı için değişmez alanlara sahip bir
 * veri taşıyıcı (DTO) kayıttır; bu nedenle alanları finaldir ve setter yerine
 * getter sunar.
 */
public final class CihazKaydi {

    private final String tur;
    private final String isim;
    private final Map<String, Object> ozellikler;

    /**
     * Yeni bir cihaz kaydı oluşturur.
     *
     * @param tur
     *            cihaz sınıfının adı
     * @param isim
     *            cihaz ismi
     * @param ozellikler
     *            cihaz özellikleri
     */
    public CihazKaydi(String tur, String isim, Map<String, Object> ozellikler) {
        this.tur = tur;
        this.isim = isim;
        this.ozellikler = ozellikler == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(ozellikler));
    }

    /** Cihaz türünü döndürür. */
    public String getTur() {
        return tur;
    }

    /** Cihaz ismini döndürür. */
    public String getIsim() {
        return isim;
    }

    /** Cihaz özelliklerini döndürür. */
    public Map<String, Object> getOzellikler() {
        return ozellikler;
    }

    @Override
    public String toString() {
        return "CihazKaydi{tur='" + tur + "', isim='" + isim + "', ozellikler=" + ozellikler + "}";
    }
}
