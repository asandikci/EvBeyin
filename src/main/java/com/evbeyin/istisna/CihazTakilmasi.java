package com.evbeyin.istisna;
//cihaz komutlara yanıt vermediğinde kitlendiğinde veya zaman aşımı olduğunda bu kısım çalışır
public class CihazTakilmasi extends Exception {
    public CihazTakilmasi(String mesaj) {
        super(mesaj);
    }
}