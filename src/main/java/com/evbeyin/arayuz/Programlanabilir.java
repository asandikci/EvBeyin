package com.evbeyin.arayuz;

import com.evbeyin.arayuz.model.Program;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;
import java.util.List;

/** Programlanabilir cihazlar için arayüz. */
public interface Programlanabilir {
    /** Yeni bir program ekler. */
    void programEkle(Program program)
        throws GecersizDeger, BaglantiHatasi, CihazTakilmasi;

    /** Kayıtlı programları değiştirilemez liste olarak döndürür. */
    List<Program> programlariAl();

    /** ID'si verilen programı siler. */
    boolean programSil(String ID)
        throws GecersizDeger, BaglantiHatasi, CihazTakilmasi;

    /** Tüm programları temizler. */
    void tumProgramlariTemizle() throws BaglantiHatasi, CihazTakilmasi;

    /** Aktif program sayısını döndürür. */
    default int aktifProgramSayisi() {
        int sayac = 0;
        for (Program p : programlariAl()) {
            if (p.isAktif()) {
                sayac++;
            }
        }
        return sayac;
    }
}
