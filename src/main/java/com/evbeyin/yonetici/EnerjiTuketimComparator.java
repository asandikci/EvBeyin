package com.evbeyin.yonetici;

import java.util.Comparator;

import com.evbeyin.cihaz.temel.AkilliCihaz;
import com.evbeyin.istisna.GecersizDeger;
import com.evbeyin.yardimci.EnerjiHesaplayici;

/**
 * Cihazları anlık enerji tüketimine göre büyükten küçüğe sıralar
 */
public class EnerjiTuketimComparator implements Comparator<AkilliCihaz> {

    @Override
    public int compare(AkilliCihaz c1, AkilliCihaz c2) {
        try {
            double guc1 = EnerjiHesaplayici.anlikGucWatt(c1);
            double guc2 = EnerjiHesaplayici.anlikGucWatt(c2);
            int sonuc = Double.compare(guc2, guc1);
            return sonuc != 0 ? sonuc : c1.compareTo(c2);
        } catch (GecersizDeger e) {
            return 0;
        }
    }
}
