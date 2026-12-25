package com.evbeyin.cihaz.ses;

import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;

/**
 * Ses çalabilen akıllı hoparlör.
 */
public class Hoparlor extends SesSistemi {

    private String calanIcerik;

    /**
     *
     * @param isim
     *            Hoparlorün ismi üst sınıf olan SesSisteminden alınıyor
     */
    public Hoparlor(String isim) {
        super(isim);
        this.calanIcerik = null;
    }

    /**
     * Hoparlorun içerik çalması için metod
     *
     * @param icerik
     *            içerik değişkenini tutan parametre
     * @throws BaglantiHatasi
     *             cihaza bğlanılamaması durumu
     * @throws CihazTakilmasi
     *             cihazın tekılması durumunda
     */
    public void cal(String icerik) throws BaglantiHatasi, CihazTakilmasi {
        if (!acikMi()) {
            ac();
        }
        this.calanIcerik = icerik;
        System.out.println(getIsim() + " çalıyor: " + icerik);
    }

    /**
     * Çalan içeriği durduran metod
     */
    public void durdur() {
        if (calanIcerik != null) {
            System.out.println(getIsim() + " durduruldu: " + calanIcerik);
            this.calanIcerik = null;
        }
    }

    public String getCalanIcerik() {
        return calanIcerik;
    }

    /**
     * Kayıtlı çalan içerik bilgisini sessizce yükler.
     *
     * @param calanIcerik
     *            çalan içerik
     */
    public void durumYukle(String calanIcerik) {
        this.calanIcerik = calanIcerik == null || calanIcerik.isBlank() ? null : calanIcerik;
    }
}
