package com.evbeyin.istisna;

/**
 * Yetkisi olmayan bir kullanıcı (mesela misafir) kritik bir işlem yapmaya
 * çalıştığında fırlatılan istisna
 */
public class YetkisizIslemHatasi extends RuntimeException {

    public YetkisizIslemHatasi(String mesaj) {
        super(mesaj);
    }
}
