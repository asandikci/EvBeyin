package com.evbeyin.cihaz.iklimlendirme;

import java.util.Locale;

import com.evbeyin.arayuz.AcipKapatilabilir;
import com.evbeyin.arayuz.UzaktanKontrolEdilebilir;
import com.evbeyin.cihaz.temel.AkilliCihaz;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Tüm iklimlendirme cihazları için ortak temel sınıf.
 */
public class Iklimlendirme extends AkilliCihaz implements AcipKapatilabilir, UzaktanKontrolEdilebilir {

    private boolean acik;
    private boolean bagli;

    /**
     * Yeni bir iklimlendirme cihazı oluşturur.
     *
     * @param isim
     *            cihaz ismi
     */
    public Iklimlendirme(String isim) {
        super(isim);
        this.acik = false;
        this.bagli = true;
    }

    @Override
    public String cihazTuru() {
        return getClass().getSimpleName();
    }

    @Override
    public String enerjiProfili() {
        return "Yüksek";
    }

    @Override
    public void ac() throws BaglantiHatasi, CihazTakilmasi {
        if (!acik) {
            acik = true;
            System.out.println(getIsim() + " açıldı.");
        }
    }

    @Override
    public void kapat() throws BaglantiHatasi, CihazTakilmasi {
        if (acik) {
            acik = false;
            System.out.println(getIsim() + " kapatıldı.");
        }
    }

    @Override
    public boolean acikMi() {
        return acik;
    }

    @Override
    public boolean bagliMi() {
        return bagli;
    }

    /** Bağlantı durumunu çevrim içi duruma getirir. */
    @Override
    public boolean cevrimiciMi() {
        return bagliMi();
    }

    @Override
    public void baglantiDurumuAyarla(boolean bagli) {
        this.bagli = bagli;
    }

    /** Ağ bağlantısını keser. */
    public void baglantiKes() {
        baglantiDurumuAyarla(false);
    }

    /** Ağ bağlantısını kurar. */
    public void baglantiKur() {
        baglantiDurumuAyarla(true);
    }

    @Override
    public void uzaktanKomutGonder(String komut) throws BaglantiHatasi, GecersizDeger {
        if (!bagli) {
            throw new BaglantiHatasi(getIsim() + " cihazına bağlantı yok.");
        }
        if (komut == null || komut.isBlank()) {
            throw new GecersizDeger("Uzaktan komut boş olamaz.");
        }
        String normalize = komut.trim().toLowerCase(Locale.ROOT);
        try {
            if (normalize.equals("ac")) {
                ac();
            } else if (normalize.equals("kapat")) {
                kapat();
            } else {
                ozelKomutGonder(normalize);
            }
        } catch (CihazTakilmasi e) {
            throw new BaglantiHatasi("Komut iletilemedi: " + e.getMessage(), e);
        }
    }

    /**
     * Alt sınıfların desteklediği ek uzaktan komutları işler.
     *
     * @param komut
     *            küçük harfe çevrilmiş komut
     * @throws GecersizDeger
     *             komut desteklenmiyorsa
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     */
    protected void ozelKomutGonder(String komut) throws GecersizDeger, BaglantiHatasi {
        throw new GecersizDeger("Desteklenmeyen uzaktan komut: " + komut);
    }

    @Override
    public String durumBildir() throws BaglantiHatasi, CihazTakilmasi {
        return getIsim() + ": " + (acik ? "açık" : "kapalı");
    }

    /**
     * Kayıtlı iklimlendirme durumunu sessizce yükler.
     *
     * @param acik
     *            açık olma durumu
     * @param bagli
     *            ğ bağlantısı durumu
     */
    public void durumYukle(boolean acik, boolean bagli) {
        this.acik = acik;
        this.bagli = bagli;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{isim='" + getIsim() + "', acik=" + acik + "}";
    }
}
