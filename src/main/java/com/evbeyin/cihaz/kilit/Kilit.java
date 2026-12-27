package com.evbeyin.cihaz.kilit;

import com.evbeyin.arayuz.AcipKapatilabilir;
import com.evbeyin.cihaz.temel.AkilliCihaz;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Tüm kilit cihazları için ortak temel sınıf.
 */
public abstract class Kilit extends AkilliCihaz implements AcipKapatilabilir {

    protected static final String VARSAYILAN_SIFRE = "1234";
    private static final int MIN_SIFRE_UZUNLUGU = 4;

    private String sifre;
    private boolean kilitli;

    /** Varsayılan şifreyle kilit oluşturur. */
    protected Kilit(String isim) throws GecersizDeger {
        this(isim, VARSAYILAN_SIFRE);
    }

    /** İsim ve şifreyle kilit oluşturur. */
    protected Kilit(String isim, String sifre) throws GecersizDeger {
        super(isim);
        if (isim == null || isim.isBlank()) {
            throw new GecersizDeger("Kilit ismi boş olamaz.");
        }
        if (sifre == null || sifre.isBlank() || sifre.length() < MIN_SIFRE_UZUNLUGU) {
            throw new GecersizDeger("Şifre en az " + MIN_SIFRE_UZUNLUGU + " karakter olmalı.");
        }
        this.sifre = sifre;
        this.kilitli = true;
    }

    /** Kilit türünü döndürür. */
    public abstract String kilitTuru();

    /** Kilit durumu değiştiğinde çalışır. */
    protected abstract void kilitDurumuDegisti(boolean kilitli);

    @Override
    public String cihazTuru() {
        return kilitTuru();
    }

    @Override
    public String enerjiProfili() {
        return "Düşük";
    }

    /** Kilidi açar. */
    @Override
    public void ac() throws BaglantiHatasi, CihazTakilmasi {
        kilitAcInternal();
    }

    /** Kilidi kilitler. */
    @Override
    public void kapat() throws BaglantiHatasi, CihazTakilmasi {
        kilitle();
    }

    /** Şifreyle kilidi açar. */
    public void kilitAc(String sifre) throws GecersizDeger, BaglantiHatasi, CihazTakilmasi {
        if (sifre == null || !this.sifre.equals(sifre)) {
            throw new GecersizDeger("Şifre hatalı.");
        }
        kilitAcInternal();
    }

    /** Kilidi kilitler. */
    public void kilitle() throws BaglantiHatasi, CihazTakilmasi {
        if (kilitli) {
            return;
        }
        kilitli = true;
        kilitDurumuDegisti(true);
    }

    private void kilitAcInternal() throws BaglantiHatasi, CihazTakilmasi {
        if (!kilitli) {
            return;
        }
        kilitli = false;
        kilitDurumuDegisti(false);
    }

    /** Şifreyi değiştirir. */
    public void sifreDegistir(String eskiSifre, String yeniSifre) throws GecersizDeger {
        if (eskiSifre == null || !sifre.equals(eskiSifre)) {
            throw new GecersizDeger("Mevcut şifre hatalı.");
        }
        if (yeniSifre == null || yeniSifre.isBlank() || yeniSifre.length() < MIN_SIFRE_UZUNLUGU) {
            throw new GecersizDeger("Yeni şifre en az " + MIN_SIFRE_UZUNLUGU + " karakter olmalı.");
        }
        sifre = yeniSifre;
    }

    /** Kilit açık mı? */
    @Override
    public boolean acikMi() {
        return !kilitli;
    }

    /** Kilitli mi? */
    public boolean kilitliMi() {
        return kilitli;
    }

    /**
     * Kilit şifresini döndürür.
     *
     * @return kayıtlı şifre
     */
    public String sifreGetir() {
        return sifre;
    }

    /**
     * Kayıtlı kilit durumunu sessizce yükler.
     *
     * @param kilitli
     *            kilitli olma durumu
     */
    public void durumYukle(boolean kilitli) {
        this.kilitli = kilitli;
    }

    /** Şifreyi varsayılan değere döndürür. */
    public void sifreSifirla() {
        this.sifre = VARSAYILAN_SIFRE;
    }

    /** Kilit durumunu metin olarak döndürür. */
    @Override
    public String durumBildir() throws BaglantiHatasi, CihazTakilmasi {
        return getIsim() + ": " + (kilitli ? "kilitli" : "açık");
    }

    @Override
    public String toString() {
        return "Kilit{isim='" + getIsim() + "', kilitli=" + kilitli + "}";
    }
}
