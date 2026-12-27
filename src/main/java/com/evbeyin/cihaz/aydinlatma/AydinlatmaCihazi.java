package com.evbeyin.cihaz.aydinlatma;

import com.evbeyin.arayuz.AcipKapatilabilir;
import com.evbeyin.arayuz.ParlaklikAyarlanabilir;
import com.evbeyin.cihaz.temel.AkilliCihaz;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Tüm aydınlatma cihazları için ortak temel sınıf
 */
public class AydinlatmaCihazi extends AkilliCihaz implements AcipKapatilabilir, ParlaklikAyarlanabilir {

    private boolean acik;
    private int parlaklik;
    private int sonParlaklik;

    /**
     * Yeni bir aydınlatma cihaz tanımlarken kullanılacak constractor metodu
     *
     * @param isim
     *            dışardan gelen isim tanımlanıyor
     */
    public AydinlatmaCihazi(String isim) {
        super(isim);
        this.acik = false;
        this.parlaklik = MIN_PARLAKLIK;
        this.sonParlaklik = VARSAYILAN_PARLAKLIK;
    }

    @Override
    public String cihazTuru() {
        return getClass().getSimpleName();
    }

    @Override
    public String enerjiProfili() {
        return "Düşük";
    }

    /**
     * Parlaklığı doğrulayarak ayarlar.
     *
     * @param seviye
     *            parlaklık seviyesi
     * @throws GecersizDeger
     *             parlaklık boşsa veya 0-100 aralığı dışındaysa
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     */
    public void setParlaklik(Integer seviye) throws GecersizDeger, BaglantiHatasi {
        if (seviye == null) {
            throw new GecersizDeger("Parlaklık boş olamaz.");
        }
        parlaklikAyarla(seviye);
    }

    /**
     * Cihazın kapalı olması durumunda açma işlemini yapıp durum bilgisini yazar
     *
     * @throws BaglantiHatasi
     *             Cihazla iletişim kurulamaması durumunda
     * @throws CihazTakilmasi
     *             Cihaz donanımsal veya yazılımsal olarak yanıt vermezse
     */
    @Override
    public void ac() throws BaglantiHatasi, CihazTakilmasi {
        if (!acik) {
            acik = true;
            parlaklik = sonParlaklik;
            System.out.println(getIsim() + " açıldı. Parlaklık: %" + parlaklik);
        }
    }

    /**
     * Cihazın açık olması durumunda kapatma işlemini yapar
     *
     * @throws BaglantiHatasi
     *             Cihazla iletişim kurulamaması durumunda
     * @throws CihazTakilmasi
     *             Cihaz donanımsal veya yazılımsal olarak yanıt vermezse
     */
    @Override
    public void kapat() throws BaglantiHatasi, CihazTakilmasi {
        if (acik) {
            acik = false;
            parlaklik = MIN_PARLAKLIK;
            System.out.println(getIsim() + " kapatıldı.");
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
     * @param seviye
     *            0 ile 100 arasında parlaklık değeri
     * @throws GecersizDeger
     *             seviye değişkeninin 0 ile 100 arasında veya sayı değeri olmaması
     *             durumunda
     * @throws BaglantiHatasi
     *             Cihazla iletişim kurulamaması durumunda
     */
    @Override
    public void parlaklikAyarla(int seviye) throws GecersizDeger, BaglantiHatasi {
        if (seviye < MIN_PARLAKLIK || seviye > MAX_PARLAKLIK) {
            throw new GecersizDeger(
                    "Parlaklık " + MIN_PARLAKLIK + " ile " + MAX_PARLAKLIK + " arasında olmalıdır. Girilen: " + seviye);
        }

        // parlaklığın sıfır (0) olması durumunda karışıklığı önlemek için cihazı
        // kapatıyoruz
        if (seviye == MIN_PARLAKLIK) {
            acik = false;
            parlaklik = MIN_PARLAKLIK;
            System.out.println(getIsim() + " parlaklık 0 yapıldığı için kapatıldı.");
        } else {
            acik = true;
            parlaklik = seviye;
            sonParlaklik = seviye;
            System.out.println(getIsim() + " parlaklığı %" + parlaklik + " olarak ayarlandı.");
        }
    }

    /**
     * Cihazın durumunu metin olarak döndürür.
     *
     * @return cihazın açık/kapalı durumu ve parlaklık bilgisi
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz donanımsal veya yazılımsal olarak yanıt vermezse
     */
    @Override
    public String durumBildir() throws BaglantiHatasi, CihazTakilmasi {
        return (getIsim() + ": " + (acik ? "açık" : "kapalı") + ", parlaklık: %" + parlaklik);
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

    /**
     * Son kullanılan parlaklık seviyesini döndürür.
     *
     * @return son parlaklık değeri
     */
    public int sonParlaklikGetir() {
        return sonParlaklik;
    }

    /**
     * Kayıtlı durumu sessizce yükler.
     *
     * @param acik
     *            açık olma durumu
     * @param sonParlaklik
     *            son parlaklık değeri
     * @throws GecersizDeger
     *             parlaklık aralık dışındaysa
     */
    public void durumYukle(boolean acik, int sonParlaklik) throws GecersizDeger {
        if (sonParlaklik < MIN_PARLAKLIK || sonParlaklik > MAX_PARLAKLIK) {
            throw new GecersizDeger("Kayıtlı parlaklık geçersiz: " + sonParlaklik);
        }
        this.sonParlaklik = sonParlaklik == MIN_PARLAKLIK ? VARSAYILAN_PARLAKLIK : sonParlaklik;
        this.acik = acik && this.sonParlaklik > MIN_PARLAKLIK;
        this.parlaklik = this.acik ? this.sonParlaklik : MIN_PARLAKLIK;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{isim='" + getIsim() + "', acik=" + acik + ", parlaklik=" + parlaklik
                + "}";
    }
}
