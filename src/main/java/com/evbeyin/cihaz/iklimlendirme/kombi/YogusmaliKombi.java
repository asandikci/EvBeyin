package com.evbeyin.cihaz.iklimlendirme.kombi;

import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;

/**
 * Yoğuşma verimi bilgisi sunan kombi.
 */
public class YogusmaliKombi extends Kombi {

    private final int yogusmaVerimi;

    /**
     * Yeni bir yoğuşmalı kombi oluşturur.
     *
     * @param isim
     *            kombi ismi
     */
    public YogusmaliKombi(String isim) {
        super(isim);
        this.yogusmaVerimi = 95;
    }

    /** Yoğuşma verimini döndürür. */
    public int yogusmaVerimiGetir() {
        return yogusmaVerimi;
    }

    @Override
    public String durumBildir() throws BaglantiHatasi, CihazTakilmasi {
        return super.durumBildir() + ", yoğuşma verimi: %" + yogusmaVerimi;
    }
}
