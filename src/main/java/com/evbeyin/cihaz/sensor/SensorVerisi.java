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
        if (aciklama == null || aciklama.isBlank()) {
            throw new IllegalArgumentException("Açıklama boş olamaz.");
        }
        this.aciklama = aciklama;
        this.tetiklendi = tetiklendi;
        this.zaman = zaman == null ? LocalDateTime.now() : zaman;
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

    @Override
    public boolean equals(Object diger) {
        return this == diger || (diger instanceof SensorVerisi veri && tetiklendi == veri.tetiklendi
                && aciklama.equals(veri.aciklama) && zaman.equals(veri.zaman));
    }

    @Override
    public int hashCode() {
        return Objects.hash(aciklama, tetiklendi, zaman);
    }

    /** Veriyi metin olarak döndürür. */
    @Override
    public String toString() {
        return zaman + " - " + aciklama + (tetiklendi ? " [tetiklendi]" : "");
    }
}
