package com.evbeyin.cihaz.sensor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Bir sensörün olay geçmişini tutan kayıt. Bu sınıf bir varlık modeli değil,
 * SensorVerisi nesnelerini saran koleksiyon sarmalayıcıdır; veri listesi final
 * olarak tutulur ve dışarıya değiştirilemez kopya döndürülür.
 */
public class SensorKaydi {

    private final List<SensorVerisi> veriler = new ArrayList<>();

    /** Yeni ve boş bir sensör kaydı oluşturur. */
    public SensorKaydi() {
    }

    /**
     * Kayda yeni bir sensör verisi ekler.
     *
     * @param veri
     *            eklenecek veri
     */
    public void ekle(SensorVerisi veri) {
        if (veri != null) {
            veriler.add(veri);
        }
    }

    /** Kayıtlı verilerin değiştirilemez listesini döndürür. */
    public List<SensorVerisi> verileriAl() {
        return List.copyOf(veriler);
    }

    /** Kayıtlı veri sayısını döndürür. */
    public int boyut() {
        return veriler.size();
    }

    /**
     * Son 7 gün içindeki sensör verilerini döndürür.
     *
     * @return son haftaya ait değiştirilemez veri listesi
     */
    public List<SensorVerisi> sonHaftakiVeriler() {
        LocalDateTime sinir = LocalDateTime.now().minusDays(7);
        List<SensorVerisi> sonuc = new ArrayList<>();
        for (SensorVerisi veri : veriler) {
            if (!veri.getZaman().isBefore(sinir)) {
                sonuc.add(veri);
            }
        }
        return List.copyOf(sonuc);
    }

    /** Tüm kayıtları temizler. */
    public void temizle() {
        veriler.clear();
    }

    @Override
    public String toString() {
        return "SensorKaydi{boyut=" + veriler.size() + ", veriler=" + veriler + "}";
    }
}
