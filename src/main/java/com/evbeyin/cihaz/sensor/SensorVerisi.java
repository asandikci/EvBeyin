package com.evbeyin.cihaz.sensor;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Bir sensör olayına ait açıklama, tetiklenme durumu ve zamanı tutar.
 */
public final class SensorVerisi {

    private final String aciklama;
    private final boolean tetiklendi;
    private final LocalDateTime zaman;
    private final byte siddet;

    /**
     * Yeni bir sensör verisi oluşturur.
     *
     * @param aciklama
     *            olay açıklaması
     * @param tetiklendi
     *            olayın tetiklenme durumu
     * @param zaman
     *            olay zamanı; boşsa şimdiki zaman kullanılır
     */
    public SensorVerisi(String aciklama, boolean tetiklendi, LocalDateTime zaman) {
        this(aciklama, tetiklendi, zaman, (byte) 50);
    }

    /**
     * Şiddet bilgisiyle yeni bir sensör verisi oluşturur.
     *
     * @param aciklama
     *            olay açıklaması
     * @param tetiklendi
     *            olayın tetiklenme durumu
     * @param zaman
     *            olay zamanı; boşsa şimdiki zaman kullanılır
     * @param siddet
     *            0-100 arası olay şiddeti
     */
    public SensorVerisi(String aciklama, boolean tetiklendi, LocalDateTime zaman, byte siddet) {
        if (aciklama == null || aciklama.isBlank()) {
            throw new IllegalArgumentException("Açıklama boş olamaz.");
        }
        if (siddet < 0 || siddet > 100) {
            throw new IllegalArgumentException("Şiddet 0 ile 100 arasında olmalıdır. Girilen: " + siddet);
        }
        this.aciklama = aciklama;
        this.tetiklendi = tetiklendi;
        this.zaman = zaman == null ? LocalDateTime.now() : zaman;
        this.siddet = siddet;
    }

    /** Olay açıklamasını döndürür. */
    public String getAciklama() {
        return aciklama;
    }

    /** Olayın tetiklenme durumunu döndürür. */
    public boolean isTetiklendi() {
        return tetiklendi;
    }

    /** Olayın zamanını döndürür. */
    public LocalDateTime getZaman() {
        return zaman;
    }

    /** Olayın 0-100 arası şiddetini döndürür. */
    public byte getSiddet() {
        return siddet;
    }

    @Override
    public boolean equals(Object diger) {
        return this == diger || (diger instanceof SensorVerisi veri && tetiklendi == veri.tetiklendi
                && siddet == veri.siddet && aciklama.equals(veri.aciklama) && zaman.equals(veri.zaman));
    }

    @Override
    public int hashCode() {
        return Objects.hash(aciklama, tetiklendi, zaman, siddet);
    }

    /** Veriyi metin olarak döndürür. */
    @Override
    public String toString() {
        return zaman + " - " + aciklama + (tetiklendi ? " [tetiklendi]" : "") + " (şiddet: " + siddet + ")";
    }
}
