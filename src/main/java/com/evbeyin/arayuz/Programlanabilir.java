package com.evbeyin.arayuz;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.evbeyin.arayuz.model.Program;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Programlanabilir tüm akıllı ev cihazları için temel arayüz.
 */
public interface Programlanabilir {
    /**
     * Cihaza yeni bir program ekler.
     *
     * @param program
     *            eklenecek program tanımı
     * @throws GecersizDeger
     *             program bilgileri geçersizse
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz donanımsal veya yazılımsal olarak yanıt vermezse
     */
    void programEkle(Program program) throws GecersizDeger, BaglantiHatasi, CihazTakilmasi;

    /**
     * Cihazdaki kayıtlı programları döndürür.
     *
     * @return değiştirilemez program listesi
     */
    List<Program> programlariAl();

    /**
     * ID'si verilen programı siler.
     *
     * @param ID
     *            silinecek programın kimliği
     * @return program silindiyse true, bulunamadıysa false
     * @throws GecersizDeger
     *             ID geçersizse
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz donanımsal veya yazılımsal olarak yanıt vermezse
     */
    boolean programSil(String ID) throws GecersizDeger, BaglantiHatasi, CihazTakilmasi;

    /**
     * Cihazdaki tüm programları temizler.
     *
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz donanımsal veya yazılımsal olarak yanıt vermezse
     */
    void tumProgramlariTemizle() throws BaglantiHatasi, CihazTakilmasi;

    /**
     * Aktif programların sayısını döndürür.
     *
     * @return aktif program sayısı
     */
    default int aktifProgramSayisi() {
        int sayac = 0;
        for (Program p : programlariAl()) {
            if (p.isAktif()) {
                sayac++;
            }
        }
        return sayac;
    }

    /**
     * Cihazdaki programların tekrarsız kümesini döndürür.
     *
     * @return benzersiz programlar
     */
    default Set<Program> benzersizProgramlar() {
        return new HashSet<>(programlariAl());
    }
}
