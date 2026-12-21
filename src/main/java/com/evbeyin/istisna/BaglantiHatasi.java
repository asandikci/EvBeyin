package com.evbeyin.istisna;

/**
 * Cihazla bağlantı koparsa bu kısım çalışacak
 */
public class BaglantiHatasi extends Exception {

    public BaglantiHatasi(String mesaj) {
        super(mesaj);
    }

    public BaglantiHatasi(String mesaj, Throwable sebep) {
        super(mesaj, sebep);
    }
}
