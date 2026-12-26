package com.evbeyin.kullanici;

/**
 * Sisteme giriş yapan kullanıcı bilgilerini alır
 */
public class Kullanici {

    private final String isim;
    private final String rol;

    /**
     * Yeni bir kullanıcı nesnesi oluşturur
     *
     * @param isim
     *            kullanıcının adı
     * @param rol
     *            kullanıcının rolü
     */
    public Kullanici(String isim, String rol) {
        this.isim = isim;
        this.rol = rol;
    }

    public String getIsim() {
        return isim;
    }

    public String getRol() {
        return rol;
    }

    public boolean evSahibiMi() {
        return "Ev Sahibi".equalsIgnoreCase(rol);
    }

    @Override
    public String toString() {
        return isim + " (" + rol + ")";
    }
}
