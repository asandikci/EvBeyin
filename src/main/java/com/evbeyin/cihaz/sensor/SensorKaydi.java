package com.evbeyin.cihaz.sensor;

import java.util.ArrayList;
import java.util.List;

/**
 * Bir sensörün olay geçmişini tutan kayıt.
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

    /** Tüm kayıtları temizler. */
    public void temizle() {
        veriler.clear();
    }
}
