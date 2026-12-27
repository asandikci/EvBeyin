package com.evbeyin.cihaz.ekran;

import java.util.Locale;

import com.evbeyin.arayuz.AcipKapatilabilir;
import com.evbeyin.arayuz.ParlaklikAyarlanabilir;
import com.evbeyin.arayuz.UzaktanKontrolEdilebilir;
import com.evbeyin.cihaz.temel.AkilliCihaz;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Tüm ekran cihazları için ortak temel sınıf.
 */
public class Ekran extends AkilliCihaz implements AcipKapatilabilir, ParlaklikAyarlanabilir, UzaktanKontrolEdilebilir {

    private boolean acik;
    private int parlaklik;
    private int sonParlaklik;
    private boolean bagli;

    /**
     * Yeni bir ekran cihazı oluşturur.
     *
     * @param isim
     *            cihaz ismi
     */
    public Ekran(String isim) {
        super(isim);
        this.acik = false;
        this.parlaklik = MIN_PARLAKLIK;
        this.sonParlaklik = VARSAYILAN_PARLAKLIK;
        this.bagli = true;
    }

    @Override
    public String cihazTuru() {
        return getClass().getSimpleName();
    }

    @Override
    public String enerjiProfili() {
        return "Orta";
    }

    @Override
    public void ac() throws BaglantiHatasi, CihazTakilmasi {
        if (!acik) {
            acik = true;
            parlaklik = sonParlaklik;
            System.out.println(getIsim() + " açıldı. Parlaklık: %" + parlaklik);
        }
    }

    @Override
    public void kapat() throws BaglantiHatasi, CihazTakilmasi {
        if (acik) {
            acik = false;
            parlaklik = MIN_PARLAKLIK;
            System.out.println(getIsim() + " kapatıldı.");
        }
    }

    @Override
    public boolean acikMi() {
        return acik;
    }

    @Override
    public void parlaklikAyarla(int seviye) throws GecersizDeger, BaglantiHatasi {
        if (seviye < MIN_PARLAKLIK || seviye > MAX_PARLAKLIK) {
            throw new GecersizDeger(
                    "Parlaklık " + MIN_PARLAKLIK + " ile " + MAX_PARLAKLIK + " arasında olmalıdır. Girilen: " + seviye);
        }
        if (seviye == MIN_PARLAKLIK) {
            acik = false;
            parlaklik = MIN_PARLAKLIK;
            System.out.println(getIsim() + " parlaklık 0 yapıldığı için kapatıldı.");
        } else {
            acik = true;
            parlaklik = seviye;
            sonParlaklik = seviye;
            System.out.println(getIsim() + " parlaklığı %" + parlaklik + " olarak ayarlandı.");
        }
    }

    @Override
    public int parlaklikGetir() {
        return parlaklik;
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
            } else if (normalize.startsWith("parlaklik ")) {
                int seviye = Integer.parseInt(normalize.substring("parlaklik ".length()).trim());
                parlaklikAyarla(seviye);
            } else {
                ozelKomutGonder(normalize);
            }
        } catch (CihazTakilmasi e) {
            throw new BaglantiHatasi("Komut iletilemedi: " + e.getMessage(), e);
        } catch (NumberFormatException e) {
            throw new GecersizDeger("Parlaklık değeri sayı olmalıdır.", e);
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
        return getIsim() + ": " + (acik ? "açık" : "kapalı") + ", parlaklık: %" + parlaklik;
    }

    /**
     * Son kullanılan parlaklık seviyesini döndürür.
     *
     * @return son parlaklık değeri
     */
    public int sonParlaklikGetir() {
        return sonParlaklik;
    }

    /**
     * Kayıtlı ekran durumunu sessizce yükler.
     *
     * @param acik
     *            açık olma durumu
     * @param sonParlaklik
     *            son parlaklık değeri
     * @param bagli
     *            ağ bağlantısı durumu
     * @throws GecersizDeger
     *             parlaklık aralık dışındaysa
     */
    public void durumYukle(boolean acik, int sonParlaklik, boolean bagli) throws GecersizDeger {
        if (sonParlaklik < MIN_PARLAKLIK || sonParlaklik > MAX_PARLAKLIK) {
            throw new GecersizDeger("Kayıtlı parlaklık geçersiz: " + sonParlaklik);
        }
        this.sonParlaklik = sonParlaklik == MIN_PARLAKLIK ? VARSAYILAN_PARLAKLIK : sonParlaklik;
        this.acik = acik && this.sonParlaklik > MIN_PARLAKLIK;
        this.parlaklik = this.acik ? this.sonParlaklik : MIN_PARLAKLIK;
        this.bagli = bagli;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{isim='" + getIsim() + "', acik=" + acik + ", parlaklik=" + parlaklik
                + "}";
    }
}
