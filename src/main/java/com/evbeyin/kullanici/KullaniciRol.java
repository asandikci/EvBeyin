package com.evbeyin.kullanici;

import com.evbeyin.istisna.GecersizDeger;

/**
 * Sistemdeki kullanıcı rollerini ve görünen adlarını tanımlar.
 */
public enum KullaniciRol {

    /** Tüm cihazları yönetebilen ev sahibi rolü. */
    EV_SAHIBI("Ev Sahibi"),

    /** Yalnızca sınırlı işlem yapabilen misafir rolü. */
    MISAFIR("Misafir");

    private final String gorunenAd;

    KullaniciRol(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    /**
     * Rolün ekranda gösterilen adını döndürür.
     *
     * @return görünen ad
     */
    public String getGorunenAd() {
        return gorunenAd;
    }

    /**
     * Metin veya enum adından rol çözümler.
     *
     * @param deger
     *            rol adı veya görünen adı
     * @return çözümlenen rol
     * @throws GecersizDeger
     *             değer bilinen bir rolle eşleşmezse
     */
    public static KullaniciRol cozumle(String deger) throws GecersizDeger {
        if (deger == null || deger.isBlank()) {
            throw new GecersizDeger("Kullanıcı rolü boş olamaz.");
        }
        String normalize = deger.trim();
        for (KullaniciRol rol : values()) {
            if (rol.gorunenAd.equalsIgnoreCase(normalize) || rol.name().equalsIgnoreCase(normalize)) {
                return rol;
            }
        }
        throw new GecersizDeger("Geçersiz kullanıcı rolü: " + deger);
    }
}
