package com.evbeyin.cihaz.ses;

import com.evbeyin.arayuz.AcipKapatilabilir;
import com.evbeyin.arayuz.SesAyarlanabilir;
import com.evbeyin.cihaz.temel.AkilliCihaz;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Tüm ses cihazları için ortak temel sınıf
 */
public class SesSistemi extends AkilliCihaz implements AcipKapatilabilir, SesAyarlanabilir {

    private boolean acik;
    private int sesSeviyesi;
    private int sonSesSeviyesi;
    private boolean sessizde;

    /**
     * Yeni bir ses sistemi tanımlanırken kullanılacak olan constractor metod
     *
     * @param isim
     *            isim değişkenini tutan parametre
     */
    public SesSistemi(String isim) {
        super(isim);
        this.acik = false;
        this.sesSeviyesi = MIN_SES;
        this.sonSesSeviyesi = VARSAYILAN_SES;
        this.sessizde = false;
    }

    @Override
    public String cihazTuru() {
        return getClass().getSimpleName();
    }

    @Override
    public String enerjiProfili() {
        return "Orta";
    }

    /**
     * Ses seviyesini doğrulayarak ayarlar.
     *
     * @param seviye
     *            ses seviyesi
     * @throws GecersizDeger
     *             ses seviyesi boşsa veya 0-100 aralığı dışındaysa
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     */
    public void setSesSeviyesi(Integer seviye) throws GecersizDeger, BaglantiHatasi {
        if (seviye == null) {
            throw new GecersizDeger("Ses seviyesi boş olamaz.");
        }
        sesAyarla(seviye);
    }

    /**
     * Cihazın kapalı olması durumunda açma işlemini yapıp durum bilgisini yazar
     *
     * @throws BaglantiHatasi
     *             cihazla bağlantı kurulamaması durumunda
     * @throws CihazTakilmasi
     *             cihazın takılması durumunda
     */
    @Override
    public void ac() throws BaglantiHatasi, CihazTakilmasi {
        if (!acik) {
            acik = true;
            sessizde = false;
            sesSeviyesi = sonSesSeviyesi;
            System.out.println(getIsim() + " açıldı. Ses seviyesi: %" + sesSeviyesi);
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
            sesSeviyesi = MIN_SES;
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
     * Cihazın ses durumunu ayarlayan metod
     *
     * @param seviye
     *            MIN_SES ile MAX_SES arasında ses değeri alan bir parametre
     * @throws GecersizDeger
     *             MIN_SES ile MAX_SES arasında bir değer girilmemesi durumu veya
     *             sayı değeri girilmemesi durumunda
     * @throws BaglantiHatasi
     *             cihaza bağlanılamaması durumunda
     */
    @Override
    public void sesAyarla(int seviye) throws GecersizDeger, BaglantiHatasi {
        if (seviye < MIN_SES || seviye > MAX_SES) {
            throw new GecersizDeger(
                    "Ses seviyesi " + MIN_SES + " ile " + MAX_SES + " arasında olmalıdır. Girilen: " + seviye);
        }

        // Sesin sıfır olması durumunda kafa karışıklığını önlemek için otomatikmen
        // sessiz moda alıyoruz
        sesSeviyesi = seviye;
        if (seviye == MIN_SES) {
            sessizde = true;
            System.out.println(getIsim() + " sessize alındı (0).");
        } else {
            acik = true;
            sessizde = false;
            sonSesSeviyesi = seviye;
            System.out.println(getIsim() + " ses seviyesi %" + sesSeviyesi + " olarak ayarlandı.");
        }
    }

    /**
     * Ses değişkenini kontrol eden metod
     *
     * @return ses değişkenini döndürür
     */
    @Override
    public int sesGetir() {
        return sesSeviyesi;
    }

    /**
     * Cihazı sessize alma metodu
     *
     * @throws BaglantiHatasi
     *             cihazla bağlanılamaması durumunda
     */
    @Override
    public void sessizeAl() throws BaglantiHatasi {
        if (!sessizde) {
            sessizde = true;
            sesSeviyesi = MIN_SES;
            System.out.println(getIsim() + " sessize alındı.");
        }
    }

    /**
     * Cihazın sessizde olup olmadığını kontrol eder
     *
     * @return sessizde olup olmadığı durumunu döndürür
     */
    @Override
    public boolean sessizdeMi() {
        return sessizde;
    }

    /**
     * Son kullanılan ses seviyesini döndürür.
     *
     * @return son ses seviyesi
     */
    public int sonSesSeviyesiGetir() {
        return sonSesSeviyesi;
    }

    /**
     * Kayıtlı ses sistemi durumunu sessizce yükler.
     *
     * @param acik
     *            açık olma durumu
     * @param sonSesSeviyesi
     *            son ses seviyesi
     * @param sessizde
     *            sessizde olma durumu
     * @throws GecersizDeger
     *             ses seviyesi aralık dışındaysa
     */
    public void durumYukle(boolean acik, int sonSesSeviyesi, boolean sessizde) throws GecersizDeger {
        if (sonSesSeviyesi < MIN_SES || sonSesSeviyesi > MAX_SES) {
            throw new GecersizDeger("Kayıtlı ses seviyesi geçersiz: " + sonSesSeviyesi);
        }
        this.sonSesSeviyesi = sonSesSeviyesi == MIN_SES ? VARSAYILAN_SES : sonSesSeviyesi;
        this.sessizde = sessizde;
        this.acik = acik;
        this.sesSeviyesi = acik && !sessizde ? this.sonSesSeviyesi : MIN_SES;
    }

    @Override
    public String durumBildir() {
        String durum = acikMi() ? "Açık" : "Kapalı";
        String sessiz = sessizdeMi() ? " (Sessizde)" : "";
        return String.format("%s - Durum: %s, Ses: %%%d%s", getIsim(), durum, sesGetir(), sessiz);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{isim='" + getIsim() + "', acik=" + acik + ", ses=" + sesSeviyesi + "}";
    }
}
