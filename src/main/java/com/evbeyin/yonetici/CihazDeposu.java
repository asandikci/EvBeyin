package com.evbeyin.yonetici;

import java.util.ArrayList;
import java.util.List;

import com.evbeyin.cihaz.temel.AkilliCihaz;

/**
 * AkilliCihaz ve alt sınıflarını tip güvenli şekilde saklayan generic depo.
 *
 * @param <T>
 *            AkilliCihaz sınıfından türeyen cihaz türü
 */
public class CihazDeposu<T extends AkilliCihaz> {

    private final List<T> ogeler = new ArrayList<>();

    public void ekle(T oge) {
        if (oge != null) {
            ogeler.add(oge);
        }
    }

    public T sil(int indeks) {
        return ogeler.remove(indeks);
    }

    public T getir(int indeks) {
        return ogeler.get(indeks);
    }

    /** Koleksiyon üzerinde güncelleme örneği */
    public T guncelle(int indeks, T yeniOge) {
        return ogeler.set(indeks, yeniOge);
    }

    public boolean bosMu() {
        return ogeler.isEmpty();
    }

    public int boyut() {
        return ogeler.size();
    }

    /** Değiştirilemez liste döndürür */
    public List<T> hepsiniAl() {
        return List.copyOf(ogeler);
    }

    /**
     * Sıralama gibi işlemler için değiştirilebilir kopya liste döndürür. Bu metot
     * yalnızca aynı paketteki CihazYoneticisi tarafından kullanılır; dışarıdan
     * değiştirilebilir depo kopyası alınmasını engellemek için paket içi
     * erişimdedir.
     */
    List<T> siralamayaHazirListeAl() {
        return new ArrayList<>(ogeler);
    }

    /**
     * Depodaki cihazları istenen alt sınıfa göre filtreler
     */
    public <U extends T> List<U> tureGoreFiltrele(Class<U> tur) {
        List<U> sonuc = new ArrayList<>();
        for (T oge : ogeler) {
            if (tur.isInstance(oge)) {
                sonuc.add(tur.cast(oge));
            }
        }
        return sonuc;
    }

    /**
     * Herhangi bir türdeki listeyi numaralandırarak ekrana yazar
     */
    public static <E> void listeyiYazdir(List<E> liste, String baslik) {
        System.out.println("\n--- " + baslik + " ---");
        for (int i = 0; i < liste.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, liste.get(i));
        }
        System.out.println();
    }

    /**
     * Herhangi bir listenin eleman sayısını raporlar
     */
    public static void ozetYazdir(List<?> liste) {
        System.out.println("Toplam kayıt sayısı: " + (liste == null ? 0 : liste.size()));
    }
}
