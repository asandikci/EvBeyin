package com.evbeyin.cihaz.ekran;

import com.evbeyin.arayuz.SesAyarlanabilir;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Ses ayarı ve kanal değiştirme özellikli akıllı televizyon.
 */
public class Televizyon extends Ekran implements SesAyarlanabilir {

    private int sesSeviyesi;
    private int sonSesSeviyesi;
    private boolean sessizde;
    private int kanal;

    /**
     * Yeni bir televizyon oluşturur.
     *
     * @param isim
     *            televizyon ismi
     */
    public Televizyon(String isim) {
        super(isim);
        this.sesSeviyesi = MIN_SES;
        this.sonSesSeviyesi = VARSAYILAN_SES;
        this.sessizde = false;
        this.kanal = 1;
    }

    @Override
    public void sesAyarla(int seviye) throws GecersizDeger, BaglantiHatasi {
        if (seviye < MIN_SES || seviye > MAX_SES) {
            throw new GecersizDeger(
                    "Ses seviyesi " + MIN_SES + " ile " + MAX_SES + " arasında olmalıdır. Girilen: " + seviye);
        }
        sesSeviyesi = seviye;
        if (seviye == MIN_SES) {
            sessizde = true;
            System.out.println(getIsim() + " sessize alındı (0).");
        } else {
            sessizde = false;
            sonSesSeviyesi = seviye;
            System.out.println(getIsim() + " ses seviyesi %" + sesSeviyesi + " olarak ayarlandı.");
        }
    }

    @Override
    public int sesGetir() {
        return sesSeviyesi;
    }

    @Override
    public void sessizeAl() throws BaglantiHatasi {
        if (!sessizde) {
            sessizde = true;
            sesSeviyesi = MIN_SES;
            System.out.println(getIsim() + " sessize alındı.");
        }
    }

    @Override
    public boolean sessizdeMi() {
        return sessizde;
    }

    /**
     * Televizyonun kanalını değiştirir.
     *
     * @param kanal
     *            yeni kanal numarası
     * @throws GecersizDeger
     *             kanal numarası sıfır veya negatifse
     */
    public void kanalDegistir(int kanal) throws GecersizDeger {
        if (kanal < 1) {
            throw new GecersizDeger("Kanal numarası 1 veya daha büyük olmalıdır.");
        }
        this.kanal = kanal;
        System.out.println(getIsim() + " kanal " + kanal + "'a geçti.");
    }

    /** Aktif kanal numarasını döndürür. */
    public int kanalGetir() {
        return kanal;
    }

    @Override
    protected void ozelKomutGonder(String komut) throws GecersizDeger, BaglantiHatasi {
        if (komut.startsWith("ses ")) {
            try {
                sesAyarla(Integer.parseInt(komut.substring("ses ".length()).trim()));
            } catch (NumberFormatException e) {
                throw new GecersizDeger("Ses seviyesi sayı olmalıdır.", e);
            }
        } else if (komut.startsWith("kanal ")) {
            try {
                kanalDegistir(Integer.parseInt(komut.substring("kanal ".length()).trim()));
            } catch (NumberFormatException e) {
                throw new GecersizDeger("Kanal numarası sayı olmalıdır.", e);
            }
        } else {
            super.ozelKomutGonder(komut);
        }
    }

    @Override
    public String durumBildir() throws BaglantiHatasi, CihazTakilmasi {
        return super.durumBildir() + ", ses: %" + sesSeviyesi + (sessizde ? " (sessizde)" : "") + ", kanal: " + kanal;
    }
}
