package com.evbeyin.arayuz.model;

/**
 * Zamanlanmış görev tanımı.
 */
public final class Program {

    private final String ID;
    private final String ad;
    private final String zamanlama;
    private final String eylem;
    private final boolean aktif;

    /** Program tanımı oluşturur. */
    public Program(
        String ID,
        String ad,
        String zamanlama,
        String eylem,
        boolean aktif
    ) {
        this.ID = zorunlu(ID, "Program ID boş olamaz.");
        this.ad = ad;
        this.zamanlama = zorunlu(zamanlama, "Zamanlama ifadesi boş olamaz.");
        this.eylem = zorunlu(eylem, "Eylem boş olamaz.");
        this.aktif = aktif;
    }

    private static String zorunlu(String deger, String mesaj) {
        if (deger == null || deger.isBlank()) {
            throw new IllegalArgumentException(mesaj);
        }
        return deger;
    }

    /** Program ID'sini döndürür. */
    public String getID() {
        return ID;
    }

    /** Program adını döndürür. */
    public String getAd() {
        return ad;
    }

    /** Zamanlamayı döndürür. */
    public String getZamanlama() {
        return zamanlama;
    }

    /** Eylemi döndürür. */
    public String getEylem() {
        return eylem;
    }

    /** Program aktif mi? */
    public boolean isAktif() {
        return aktif;
    }

    /** ID'ye göre karşılaştırır. */
    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Program p && ID.equals(p.ID));
    }

    /** ID'ye göre hash üretir. */
    @Override
    public int hashCode() {
        return ID.hashCode();
    }

    /** Programı metin olarak döndürür. */
    @Override
    public String toString() {
        return (
            "Program{" +
            "ID='" +
            ID +
            '\'' +
            ", ad='" +
            ad +
            '\'' +
            ", zamanlama='" +
            zamanlama +
            '\'' +
            ", eylem='" +
            eylem +
            '\'' +
            ", aktif=" +
            aktif +
            '}'
        );
    }
}
