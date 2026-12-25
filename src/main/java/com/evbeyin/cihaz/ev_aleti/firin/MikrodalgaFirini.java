package com.evbeyin.cihaz.ev_aleti.firin;

import com.evbeyin.cihaz.ev_aleti.Firin;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Güç seviyesi ayarlanabilen mikrodalga fırını.
 */
public class MikrodalgaFirini extends Firin {

    public static final int MIN_GUC = 1;
    public static final int MAX_GUC = 10;

    private int guc;

    /**
     * Yeni bir mikrodalga fırını oluşturur.
     *
     * @param isim
     *            mikrodalga fırını ismi
     */
    public MikrodalgaFirini(String isim) {
        super(isim);
        this.guc = 5;
    }

    /**
     * Mikrodalga güç seviyesini ayarlar.
     *
     * @param guc
     *            yeni güç seviyesi
     * @throws GecersizDeger
     *             güç seviyesi aralık dışındaysa
     */
    public void gucAyarla(int guc) throws GecersizDeger {
        gucDogrula(guc);
        this.guc = guc;
        System.out.println(getIsim() + " gücü " + guc + " olarak ayarlandı.");
    }

    /**
     * Kayıtlı güç seviyesini sessizce yükler.
     *
     * @param guc
     *            güç seviyesi
     * @throws GecersizDeger
     *             güç seviyesi aralık dışındaysa
     */
    public void durumYukle(int guc) throws GecersizDeger {
        gucDogrula(guc);
        this.guc = guc;
    }

    private void gucDogrula(int guc) throws GecersizDeger {
        if (guc < MIN_GUC || guc > MAX_GUC) {
            throw new GecersizDeger(
                    "Güç seviyesi " + MIN_GUC + " ile " + MAX_GUC + " arasında olmalıdır. Girilen: " + guc);
        }
    }

    /** Mevcut güç seviyesini döndürür. */
    public int gucGetir() {
        return guc;
    }

    @Override
    protected void ozelKomutGonder(String komut) throws GecersizDeger, BaglantiHatasi {
        if (komut.startsWith("guc ")) {
            try {
                gucAyarla(Integer.parseInt(komut.substring("guc ".length()).trim()));
            } catch (NumberFormatException e) {
                throw new GecersizDeger("Güç seviyesi sayı olmalıdır.", e);
            }
        } else {
            super.ozelKomutGonder(komut);
        }
    }

    @Override
    public String durumBildir() throws BaglantiHatasi, CihazTakilmasi {
        return super.durumBildir() + ", güç: " + guc;
    }
}
