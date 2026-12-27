package com.evbeyin.yardimci;

import java.util.List;

import com.evbeyin.arayuz.ParlaklikAyarlanabilir;
import com.evbeyin.arayuz.Programlanabilir;
import com.evbeyin.arayuz.SesAyarlanabilir;
import com.evbeyin.cihaz.aydinlatma.AydinlatmaCihazi;
import com.evbeyin.cihaz.ekran.Ekran;
import com.evbeyin.cihaz.ekran.Televizyon;
import com.evbeyin.cihaz.ev_aleti.Buzdolabi;
import com.evbeyin.cihaz.ev_aleti.EvAleti;
import com.evbeyin.cihaz.ev_aleti.Firin;
import com.evbeyin.cihaz.ev_aleti.KahveMakinesi;
import com.evbeyin.cihaz.ev_aleti.Mikser;
import com.evbeyin.cihaz.ev_aleti.RobotSupurge;
import com.evbeyin.cihaz.ev_aleti.firin.MikrodalgaFirini;
import com.evbeyin.cihaz.iklimlendirme.Iklimlendirme;
import com.evbeyin.cihaz.iklimlendirme.Klima;
import com.evbeyin.cihaz.iklimlendirme.Vantilator;
import com.evbeyin.cihaz.iklimlendirme.kombi.Kombi;
import com.evbeyin.cihaz.kilit.DisKapiKilidi;
import com.evbeyin.cihaz.kilit.Kilit;
import com.evbeyin.cihaz.kilit.OdaKilidi;
import com.evbeyin.cihaz.sensor.Sensor;
import com.evbeyin.cihaz.sensor.aciklik.AciklikSensoru;
import com.evbeyin.cihaz.sensor.duman.DumanSensoru;
import com.evbeyin.cihaz.sensor.hareket.HareketSensoru;
import com.evbeyin.cihaz.sensor.su_baskini.SuBaskiniSensoru;
import com.evbeyin.cihaz.ses.Hoparlor;
import com.evbeyin.cihaz.ses.SesSistemi;
import com.evbeyin.cihaz.temel.AkilliCihaz;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Cihazları fabrika durumuna döndüren yardımcı sınıf.
 */
public final class CihazSifirlayici {

    private static final double VARSAYILAN_BUZDOLABI_SICAKLIGI = 4.0;
    private static final double VARSAYILAN_FIRIN_SICAKLIGI = 180.0;
    private static final double VARSAYILAN_KLIMA_SICAKLIGI = 22.0;
    private static final double VARSAYILAN_KOMBI_SICAKLIGI = 50.0;
    private static final int VARSAYILAN_MIKRODALGA_GUCU = 5;
    private static final String VARSAYILAN_KAHVE_TURU = "Türk Kahvesi";

    private CihazSifirlayici() {
    }

    /**
     * Tek bir cihazı başlangıç durumuna sıfırlar.
     *
     * @param cihaz
     *            sıfırlanacak cihaz
     * @throws GecersizDeger
     *             cihaz boşsa veya kayıtlı varsayılan değer geçersizse
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz yanıt vermezse
     */
    public static void sifirla(AkilliCihaz cihaz) throws GecersizDeger, BaglantiHatasi, CihazTakilmasi {
        if (cihaz == null) {
            throw new GecersizDeger("Sıfırlanacak cihaz boş olamaz.");
        }

        cihaz.setKatNo((byte) 1);
        cihaz.setNominalVoltaj(220.0f);

        if (cihaz instanceof Kilit kilit) {
            kilit.sifreSifirla();
            kilit.durumYukle(true);
            if (kilit instanceof DisKapiKilidi disKapi) {
                disKapi.otomatikKilitAyarla(true);
            } else if (kilit instanceof OdaKilidi oda) {
                oda.doluAyarla(false);
            }
        } else if (cihaz instanceof Televizyon televizyon) {
            televizyon.durumYukle(false, ParlaklikAyarlanabilir.VARSAYILAN_PARLAKLIK, true, SesAyarlanabilir.MIN_SES,
                    SesAyarlanabilir.VARSAYILAN_SES, false, 1);
        } else if (cihaz instanceof Ekran ekran) {
            ekran.durumYukle(false, ParlaklikAyarlanabilir.VARSAYILAN_PARLAKLIK, true);
        } else if (cihaz instanceof AydinlatmaCihazi aydinlatma) {
            aydinlatma.durumYukle(false, ParlaklikAyarlanabilir.VARSAYILAN_PARLAKLIK);
        } else if (cihaz instanceof SesSistemi sesSistemi) {
            sesSistemi.durumYukle(false, SesAyarlanabilir.VARSAYILAN_SES, false);
            if (sesSistemi instanceof Hoparlor hoparlor) {
                hoparlor.durumYukle(null);
            }
        } else if (cihaz instanceof EvAleti evAleti) {
            evAleti.durumYukle(false, true);
        } else if (cihaz instanceof Iklimlendirme iklimlendirme) {
            iklimlendirme.durumYukle(false, true);
        }

        if (cihaz instanceof Buzdolabi buzdolabi) {
            buzdolabi.durumYukle(VARSAYILAN_BUZDOLABI_SICAKLIGI);
        } else if (cihaz instanceof Firin firin) {
            firin.durumYukle(VARSAYILAN_FIRIN_SICAKLIGI);
        } else if (cihaz instanceof Klima klima) {
            klima.durumYukle(VARSAYILAN_KLIMA_SICAKLIGI);
        } else if (cihaz instanceof Kombi kombi) {
            kombi.durumYukle(VARSAYILAN_KOMBI_SICAKLIGI);
        }

        if (cihaz instanceof MikrodalgaFirini mikrodalga) {
            mikrodalga.durumYukle(VARSAYILAN_MIKRODALGA_GUCU);
        }
        if (cihaz instanceof Mikser mikser) {
            mikser.durumYukle(Mikser.MIN_HIZ);
        } else if (cihaz instanceof Vantilator vantilator) {
            vantilator.durumYukle(Vantilator.MIN_HIZ);
        }
        if (cihaz instanceof RobotSupurge robot) {
            robot.durumYukle(RobotSupurge.MAX_SARJ, false);
        }
        if (cihaz instanceof KahveMakinesi kahve) {
            kahve.durumYukle(VARSAYILAN_KAHVE_TURU);
        }
        if (cihaz instanceof Sensor sensor) {
            sensor.aktiflikYukle(true);
            sensor.kaydiAl().temizle();
            if (sensor instanceof AciklikSensoru aciklik) {
                aciklik.durumYukle(false, null);
            } else if (sensor instanceof DumanSensoru duman) {
                duman.durumYukle(false);
            } else if (sensor instanceof HareketSensoru hareket) {
                hareket.durumYukle(false, null);
            } else if (sensor instanceof SuBaskiniSensoru su) {
                su.durumYukle(false);
            }
        }
        if (cihaz instanceof Programlanabilir programlanabilir) {
            programlanabilir.tumProgramlariTemizle();
        }
    }

    /**
     * Listedeki tüm cihazları sıfırlar.
     *
     * @param cihazlar
     *            sıfırlanacak cihazlar
     * @return sıfırlanan cihaz sayısı
     * @throws GecersizDeger
     *             cihaz listesi boşsa veya cihaz değerleri geçersizse
     * @throws BaglantiHatasi
     *             cihazla iletişim kurulamazsa
     * @throws CihazTakilmasi
     *             cihaz yanıt vermezse
     */
    public static int tumunuSifirla(List<AkilliCihaz> cihazlar) throws GecersizDeger, BaglantiHatasi, CihazTakilmasi {
        if (cihazlar == null) {
            throw new GecersizDeger("Cihaz listesi boş olamaz.");
        }
        int sayac = 0;
        for (AkilliCihaz cihaz : cihazlar) {
            sifirla(cihaz);
            sayac++;
        }
        return sayac;
    }
}
