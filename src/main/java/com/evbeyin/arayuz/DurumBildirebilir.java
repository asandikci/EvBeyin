package com.evbeyin.arayuz;

import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;

/** Durum bildirebilen cihazlar için arayüz. */
public interface DurumBildirebilir {
    /** Cihazın durumunu metin olarak döndürür. */
    String durumBildir() throws BaglantiHatasi, CihazTakilmasi;

    /** Cihaz çevrim içi mi? */
    default boolean cevrimiciMi() {
        return true;
    }
}
