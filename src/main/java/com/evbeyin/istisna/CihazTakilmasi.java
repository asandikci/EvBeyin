package com.evbeyin.istisna;

/**
 * Cihaz komutlara yanıt vermediğinde kitlendiğinde veya zaman aşımı olduğunda
 * bu kısım çalışır
 */
public class CihazTakilmasi extends Exception {

    public CihazTakilmasi(String mesaj) {
        super(mesaj);
    }
}
