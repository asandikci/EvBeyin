package com.evbeyin.kullanici;

import com.evbeyin.istisna.GecersizDeger;

/**
 * Sisteme giriş yapan kullanıcı bilgilerini alır
 */
public class Kullanici {

    private static long sonKullaniciNo = 0;

    private final long kullaniciNo;
    private final String isim;
    private final KullaniciRol rol;
    private String eposta;

    /**
     * Yeni bir kullanıcı nesnesi oluşturur.
     *
     * @param isim
     *            kullanıcının adı
     * @param rol
     *            kullanıcının rolü
     */
    public Kullanici(String isim, KullaniciRol rol) {
        this(isim, rol, null, 0L);
    }

    /**
     * E-posta bilgisiyle yeni bir kullanıcı nesnesi oluşturur.
     *
     * @param isim
     *            kullanıcının adı
     * @param rol
     *            kullanıcının rolü
     * @param eposta
     *            kullanıcının e-postası; boş bırakılabilir
     */
    public Kullanici(String isim, KullaniciRol rol, String eposta) {
        this(isim, rol, eposta, 0L);
    }

    /**
     * Kayıtlı numarasıyla birlikte kullanıcı nesnesi oluşturur.
     *
     * @param isim
     *            kullanıcının adı
     * @param rol
     *            kullanıcının rolü
     * @param eposta
     *            kullanıcının e-postası; boş bırakılabilir
     * @param kullaniciNo
     *            kullanıcının kalıcı numarası; 0 verilirse yeni numara üretilir
     */
    public Kullanici(String isim, KullaniciRol rol, String eposta, long kullaniciNo) {
        if (isim == null || isim.isBlank()) {
            throw new IllegalArgumentException("Kullanıcı ismi boş olamaz.");
        }
        if (rol == null) {
            throw new IllegalArgumentException("Kullanıcı rolü boş olamaz.");
        }
        this.isim = isim;
        this.rol = rol;
        if (kullaniciNo > 0) {
            this.kullaniciNo = kullaniciNo;
            if (kullaniciNo > sonKullaniciNo) {
                sonKullaniciNo = kullaniciNo;
            }
        } else {
            this.kullaniciNo = ++sonKullaniciNo;
        }
        if (eposta != null && !eposta.isBlank()) {
            try {
                setEposta(eposta);
            } catch (GecersizDeger e) {
                throw new IllegalArgumentException(e.getMessage(), e);
            }
        }
    }

    /**
     * Kullanıcının kalıcı numarasını döndürür.
     *
     * @return kullanıcı numarası
     */
    public long getKullaniciNo() {
        return kullaniciNo;
    }

    public String getIsim() {
        return isim;
    }

    /**
     * Kullanıcının rolünün görünen adını döndürür.
     *
     * @return rolün görünen adı
     */
    public String getRol() {
        return rol.getGorunenAd();
    }

    /**
     * Kullanıcının rolünü enum olarak döndürür.
     *
     * @return kullanıcı rolü
     */
    public KullaniciRol getRolEnum() {
        return rol;
    }

    /**
     * Kullanıcının e-posta adresini döndürür.
     *
     * @return e-posta adresi, tanımlı değilse null
     */
    public String getEposta() {
        return eposta;
    }

    /**
     * Kullanıcının e-posta adresini doğrulayarak ayarlar.
     *
     * @param eposta
     *            e-posta adresi
     * @throws GecersizDeger
     *             e-posta boşsa veya geçersiz biçimdeyse
     */
    public void setEposta(String eposta) throws GecersizDeger {
        if (eposta == null || eposta.isBlank()) {
            throw new GecersizDeger("E-posta boş olamaz.");
        }
        String temiz = eposta.trim();
        int at = temiz.indexOf('@');
        if (at <= 0 || at != temiz.lastIndexOf('@') || at == temiz.length() - 1 || temiz.contains(" ")) {
            throw new GecersizDeger("Geçersiz e-posta adresi: " + eposta);
        }
        this.eposta = temiz;
    }

    /**
     * Kullanıcının ev sahibi olup olmadığını döndürür.
     *
     * @return ev sahibiyse true
     */
    public boolean evSahibiMi() {
        return rol == KullaniciRol.EV_SAHIBI;
    }

    /**
     * Kullanıcının rolüne göre yetki açıklaması döndürür.
     *
     * @return yetki açıklaması
     */
    public String rolAciklamasi() {
        return switch (rol) {
            case EV_SAHIBI -> "Ev Sahibi: cihaz ekleme, silme ve sıfırlama yetkilerine sahiptir.";
            case MISAFIR -> "Misafir: cihazları görüntüleyebilir, ekleme/silme yapamaz.";
        };
    }

    @Override
    public String toString() {
        return isim + " (" + rol.getGorunenAd() + ")";
    }
}
