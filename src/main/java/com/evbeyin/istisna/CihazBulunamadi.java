package com.evbeyin.istisna;

/**
 * Var olmayan bir cihaz sorgulanırsa bu kısım çalışacak
 */
public class CihazBulunamadi extends Exception {

    public CihazBulunamadi(String mesaj) {
        super(mesaj);
    }
}
