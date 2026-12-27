package com.evbeyin.cihaz.temel;

import com.evbeyin.arayuz.DurumBildirebilir;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;

/**
 * Tüm akıllı ev cihazları için ortak temel sınıf.
 */
public abstract class AkilliCihaz implements DurumBildirebilir, Comparable<AkilliCihaz> {

    private final String isim;

    /**
     * Cihaz ismiyle yeni bir akıllı cihaz oluşturur.
     *
     * @param isim
     *            cihazın adı
     */
    protected AkilliCihaz(String isim) {
        this.isim = isim;
    }

    /**
     * Cihazın ismini döndürür.
     *
     * @return cihaz ismi
     */
    public String getIsim() {
        return isim;
    }

    /**
     * Cihazın durumunu metin olarak döndürür.
     *
     * @return cihazın durum bilgisi
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz donanımsal veya yazılımsal olarak yanıt vermezse
     */
    @Override
    public String durumBildir() throws BaglantiHatasi, CihazTakilmasi {
        return isim;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{isim='" + isim + "'}";
    }

    /**
     * Cihazları isimlerine göre alfabetik olarak karşılaştırır
     */
    @Override
    public int compareTo(AkilliCihaz diger) {
        if (diger == null) {
            return 1;
        }
        return this.isim.compareToIgnoreCase(diger.isim);
    }
}
