package com.evbeyin.yonetici;

import java.util.Comparator;

import com.evbeyin.cihaz.temel.AkilliCihaz;

/**
 * Cihazları önce sınıf türüne, aynı türde ise ismine göre alfabetik sıralar
 */
public class CihazTuruComparator implements Comparator<AkilliCihaz> {

    @Override
    public int compare(AkilliCihaz c1, AkilliCihaz c2) {
        int turKarsilastirma = c1.getClass().getSimpleName()
            .compareToIgnoreCase(c2.getClass().getSimpleName());
        return turKarsilastirma != 0 ? turKarsilastirma : c1.compareTo(c2);
    }
}
