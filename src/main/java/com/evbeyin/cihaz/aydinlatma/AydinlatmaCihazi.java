package com.evbeyin.cihaz.aydinlatma;

import com.evbeyin.arayuz.AcipKapatilabilir;
import com.evbeyin.arayuz.ParlaklikAyarlanabilir;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Tüm aydınlatma cihazları için ortak temel sınıf
 */
public abstract class AydinlatmaCihazi implements AcipKapatilabilir, ParlaklikAyarlanabilir {

    private final String isim;
    private boolean acik;
    private int parlaklik;
    private int sonParlaklik;

    /**
     * Yeni bir aydınlatma cihaz tanımlarken kullanılacak constractor metodu
     *
     * @param isim dışardan gelen isim tanımlanıyor
     */
    public AydinlatmaCihazi(String isim) {
        this.isim = isim;
        this.acik = false;
        this.parlaklik = MIN_PARLAKLIK;
        this.sonParlaklik = VARSAYILAN_PARLAKLIK;
    }

    /**
     * İsim değişkenini görmek için bir metod
     *
     * @return isim değerini döndürür
     */
    public String getIsim() {
        return isim;
    }

    /**
     * Cihazın kapalı olması durumunda açma işlemini yapıp durum bilgisini yazar
     *
     * @throws BaglantiHatasi Cihazla iletişim kurulamaması durumunda
     * @throws CihazTakilmasi Cihaz donanımsal veya yazılımsal olarak yanıt vermezse
     */
    @Override
    public void ac() throws BaglantiHatasi, CihazTakilmasi {
        if (!acik) {
            acik = true;
            parlaklik = sonParlaklik;
            System.out.println(isim + " açıldı. Parlaklık: %" + parlaklik);
        }
    }

    /**
     * Cihazın açık olması durumunda kapatma işlemini yapar
     *
     * @throws BaglantiHatasi Cihazla iletişim kurulamaması durumunda
     * @throws CihazTakilmasi Cihaz donanımsal veya yazılımsal olarak yanıt vermezse
     */
    @Override
    public void kapat() throws BaglantiHatasi, CihazTakilmasi {
        if (acik) {
            acik = false;
            parlaklik = MIN_PARLAKLIK;
            System.out.println(isim + " kapatıldı.");
        }
    }

    /**
     * Açık olma durumunu döndürür
     */
    @Override
    public boolean acikMi() {
        return acik;
    }

    /**
     * Parlaklığın ayarlanması için bir metod
     *
     * @param seviye 0 ile 100 arasında parlaklık değeri
     * @throws GecersizDeger seviye değişkeninin 0 ile 100 arasında veya sayı değeri olmaması durumunda
     * @throws BaglantiHatasi Cihazla iletişim kurulamaması durumunda
     */
    @Override
    public void parlaklikAyarla(int seviye) throws GecersizDeger, BaglantiHatasi {
        if (seviye < MIN_PARLAKLIK || seviye > MAX_PARLAKLIK) {
            throw new GecersizDeger(
                    "Parlaklık " + MIN_PARLAKLIK + " ile " + MAX_PARLAKLIK + " arasında olmalıdır. Girilen: " + seviye
            );
        }

        //parlaklığın sıfır (0) olması durumunda karışıklığı önlemek için cihazı kapatıyoruz
        if (seviye == MIN_PARLAKLIK) {
            acik = false;
            parlaklik = MIN_PARLAKLIK;
            System.out.println(isim + " parlaklık 0 yapıldığı için kapatıldı.");
        } else {
            acik = true;
            parlaklik = seviye;
            sonParlaklik = seviye;
            System.out.println(isim + " parlaklığı %" + parlaklik + " olarak ayarlandı.");
        }
    }

    /**
     * parlaklik değişkenini görmek için bir metod
     *
     * @return parlaklik değerini döndürür
     */
    @Override
    public int parlaklikGetir() {
        return parlaklik;
    }
}