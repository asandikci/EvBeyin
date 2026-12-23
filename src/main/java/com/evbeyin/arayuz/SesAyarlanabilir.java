package com.evbeyin.arayuz;

import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Ses seviyesi ayarlanabilen ve sessize alınabilen cihazlar için temel arayüz
 */
public interface SesAyarlanabilir {

    int MIN_SES = 0;
    int MAX_SES = 100;
    int VARSAYILAN_SES = 50;

    /**
     * Cihazın ses seviyesini ayarlayan bir metod
     *
     * @param seviye
     *            MIN_SES ile MAX_SES arasında ses değeri alan bir parametre
     * @throws GecersizDeger
     *             seviye geçerli aralık dışında ise
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     */
    void sesAyarla(int seviye) throws GecersizDeger, BaglantiHatasi;

    /**
     * Cihazın mevcut ses seviyesini döndürür
     *
     * @return 0 ile 100 arasında ses seviyesi
     */
    int sesGetir();

    /**
     * Cihazı sessize alan bir metod
     *
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     */
    void sessizeAl() throws BaglantiHatasi;

    /**
     * Cihazın sessizde olup olmadığını döndüren bir metod
     *
     * @return sessizde ise true, değilse false
     */
    boolean sessizdeMi();
}
