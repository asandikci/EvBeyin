package com.evbeyin.gorev;

import com.evbeyin.yardimci.Loglayici;
import com.evbeyin.yonetici.CihazYoneticisi;

/**
 * Arka planda belirli aralıklarla cihaz verilerini otomatik kaydeden thread.
 */
public class OtomatikKayitThread extends Thread {

    private static final long KAYIT_ARALIGI_MS = 30_000L;

    private final CihazYoneticisi cihazYoneticisi;
    private final Loglayici loglayici;
    private volatile boolean calisiyor = true;

    public OtomatikKayitThread(CihazYoneticisi cihazYoneticisi, Loglayici loglayici) {
        super("OtomatikKayit-Thread");
        this.cihazYoneticisi = cihazYoneticisi;
        this.loglayici = loglayici;
    }

    @Override
    public void run() {
        while (calisiyor) {
            try {
                Thread.sleep(KAYIT_ARALIGI_MS);
                if (!calisiyor) {
                    break;
                }
                cihazYoneticisi.otomatikKaydet();
            } catch (InterruptedException e) {
                // Uygulama kapanırken interrupt() ile uyandırıldığında döngüden güvenle çık
                Thread.currentThread().interrupt();
                break;
            }
        }
        loglayici.logla("Otomatik kayıt thread'i sonlandı.");
    }

    /** Thread'i güvenli şekilde durdurur. */
    public void durdur() {
        this.calisiyor = false;
        this.interrupt();
    }
}
