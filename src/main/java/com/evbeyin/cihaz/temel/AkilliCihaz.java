package com.evbeyin.cihaz.temel;

import com.evbeyin.arayuz.DurumBildirebilir;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Tüm akıllı ev cihazları için ortak temel sınıf.
 */
public abstract class AkilliCihaz implements DurumBildirebilir, Comparable<AkilliCihaz> {

    private static final byte VARSAYILAN_KAT_NO = 1;
    private static final short MAX_CIHAZ_NO = 9999;
    private static final float VARSAYILAN_NOMINAL_VOLTAJ = 220.0f;

    private final String isim;
    private byte katNo = VARSAYILAN_KAT_NO;
    private short cihazNo;
    private float nominalVoltaj = VARSAYILAN_NOMINAL_VOLTAJ;
    private static int sonCihazNo = 0;

    /**
     * Cihaz ismiyle yeni bir akıllı cihaz oluşturur.
     *
     * @param isim
     *            cihazın adı
     */
    protected AkilliCihaz(String isim) {
        this.isim = isim;
        if (sonCihazNo >= MAX_CIHAZ_NO) {
            sonCihazNo = 0;
        }
        this.cihazNo = (short) ++sonCihazNo;
    }

    /**
     * Cihazın ismini döndürür.
     *
     * @return cihaz ismi
     */
    public String getIsim() {
        return isim;
    }

    /**
     * Cihazın cihaz türünü döndürür.
     *
     * @return cihaz türü
     */
    public abstract String cihazTuru();

    /**
     * Cihazın enerji profilini döndürür.
     *
     * @return enerji profili
     */
    public abstract String enerjiProfili();

    /**
     * Kayıtlı temel cihaz bilgilerini doğrulayarak sessizce yükler.
     *
     * @param katNo
     *            kat numarası
     * @param cihazNo
     *            cihaz numarası
     * @param nominalVoltaj
     *            nominal voltaj (volt)
     * @throws GecersizDeger
     *             değerlerden biri aralık dışındaysa
     */
    public void durumYukle(byte katNo, short cihazNo, float nominalVoltaj) throws GecersizDeger {
        if (katNo < 1 || katNo > 100) {
            throw new GecersizDeger("Kat numarası 1 ile 100 arasında olmalıdır. Girilen: " + katNo);
        }
        if (cihazNo < 1 || cihazNo > MAX_CIHAZ_NO) {
            throw new GecersizDeger(
                    "Cihaz numarası 1 ile " + MAX_CIHAZ_NO + " arasında olmalıdır. Girilen: " + cihazNo);
        }
        if (nominalVoltaj < 100.0f || nominalVoltaj > 240.0f) {
            throw new GecersizDeger("Nominal voltaj 100 ile 240 arasında olmalıdır. Girilen: " + nominalVoltaj);
        }
        this.katNo = katNo;
        this.cihazNo = cihazNo;
        this.nominalVoltaj = nominalVoltaj;
        if (cihazNo > sonCihazNo) {
            sonCihazNo = cihazNo;
        }
    }

    /**
     * Cihazın kayıtlı bulunduğu kat numarasını döndürür.
     *
     * @return kat numarası
     */
    public byte getKatNo() {
        return katNo;
    }

    /**
     * Cihazın kat numarasını doğrulayarak ayarlar.
     *
     * @param katNo
     *            kat numarası
     * @throws GecersizDeger
     *             kat numarası boşsa veya 1-100 aralığı dışındaysa
     */
    public void setKatNo(Byte katNo) throws GecersizDeger {
        if (katNo == null) {
            throw new GecersizDeger("Kat numarası boş olamaz.");
        }
        if (katNo < 1 || katNo > 100) {
            throw new GecersizDeger("Kat numarası 1 ile 100 arasında olmalıdır. Girilen: " + katNo);
        }
        this.katNo = katNo;
    }

    /**
     * Cihazın benzersiz numarasını döndürür.
     *
     * @return cihaz numarası
     */
    public short getCihazNo() {
        return cihazNo;
    }

    /**
     * Cihaz numarasını doğrulayarak ayarlar.
     *
     * @param cihazNo
     *            cihaz numarası
     * @throws GecersizDeger
     *             cihaz numarası boşsa veya 1-9999 aralığı dışındaysa
     */
    public void setCihazNo(Short cihazNo) throws GecersizDeger {
        if (cihazNo == null) {
            throw new GecersizDeger("Cihaz numarası boş olamaz.");
        }
        if (cihazNo < 1 || cihazNo > MAX_CIHAZ_NO) {
            throw new GecersizDeger(
                    "Cihaz numarası 1 ile " + MAX_CIHAZ_NO + " arasında olmalıdır. Girilen: " + cihazNo);
        }
        this.cihazNo = cihazNo;
        if (cihazNo > sonCihazNo) {
            sonCihazNo = cihazNo;
        }
    }

    /**
     * Cihazın nominal çalışma voltajını döndürür.
     *
     * @return nominal voltaj (volt)
     */
    public float getNominalVoltaj() {
        return nominalVoltaj;
    }

    /**
     * Cihazın nominal voltajını doğrulayarak ayarlar.
     *
     * @param voltaj
     *            nominal voltaj (volt)
     * @throws GecersizDeger
     *             voltaj boşsa veya 100-240 aralığı dışındaysa
     */
    public void setNominalVoltaj(Float voltaj) throws GecersizDeger {
        if (voltaj == null) {
            throw new GecersizDeger("Nominal voltaj boş olamaz.");
        }
        if (voltaj < 100.0f || voltaj > 240.0f) {
            throw new GecersizDeger("Nominal voltaj 100 ile 240 arasında olmalıdır. Girilen: " + voltaj);
        }
        this.nominalVoltaj = voltaj;
    }

    /**
     * Cihazın durumunu metin olarak döndürür.
     *
     * @return cihazın durum bilgisi
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz donanımsal veya yazılımsal olarak yanıt vermezse
     */
    @Override
    public String durumBildir() throws BaglantiHatasi, CihazTakilmasi {
        return isim;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{isim='" + isim + "', katNo=" + katNo + ", cihazNo=" + cihazNo + "}";
    }

    /**
     * Cihazları isimlerine göre alfabetik olarak karşılaştırır
     */
    @Override
    public int compareTo(AkilliCihaz diger) {
        if (diger == null) {
            return 1;
        }
        return this.isim.compareToIgnoreCase(diger.isim);
    }
}
