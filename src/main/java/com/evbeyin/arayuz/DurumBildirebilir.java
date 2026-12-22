package com.evbeyin.arayuz;

/**
 * DurumBildirebilir
 */
public interface DurumBildirebilir {
    /**
     * Cihazın o anki durumunu kısa metin olarak verir
     */
    String durumBildir();

    /**
     * Cihazın şu an çevrim içi olup olmadığını verir.
     * Varsayılan olarak çevrim içi
     */
    default boolean cevrimiciMi() {
        return true;
    }
}
