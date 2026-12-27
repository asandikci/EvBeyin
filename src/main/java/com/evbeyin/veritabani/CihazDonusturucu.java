package com.evbeyin.veritabani;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.evbeyin.arayuz.AcipKapatilabilir;
import com.evbeyin.arayuz.ParlaklikAyarlanabilir;
import com.evbeyin.arayuz.Programlanabilir;
import com.evbeyin.arayuz.SesAyarlanabilir;
import com.evbeyin.arayuz.SicaklikAyarlanabilir;
import com.evbeyin.arayuz.UzaktanKontrolEdilebilir;
import com.evbeyin.arayuz.model.Program;
import com.evbeyin.cihaz.aydinlatma.Abajur;
import com.evbeyin.cihaz.aydinlatma.AydinlatmaCihazi;
import com.evbeyin.cihaz.aydinlatma.TavanLambasi;
import com.evbeyin.cihaz.ekran.Ekran;
import com.evbeyin.cihaz.ekran.Monitor;
import com.evbeyin.cihaz.ekran.Televizyon;
import com.evbeyin.cihaz.ev_aleti.BulasikMakinesi;
import com.evbeyin.cihaz.ev_aleti.Buzdolabi;
import com.evbeyin.cihaz.ev_aleti.CamasirMakinesi;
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
import com.evbeyin.cihaz.iklimlendirme.kombi.YogusmaliKombi;
import com.evbeyin.cihaz.kilit.DisKapiKilidi;
import com.evbeyin.cihaz.kilit.Kilit;
import com.evbeyin.cihaz.kilit.OdaKilidi;
import com.evbeyin.cihaz.sensor.Sensor;
import com.evbeyin.cihaz.sensor.SensorVerisi;
import com.evbeyin.cihaz.sensor.aciklik.AciklikSensoru;
import com.evbeyin.cihaz.sensor.aciklik.KapiSensoru;
import com.evbeyin.cihaz.sensor.aciklik.PencereSensoru;
import com.evbeyin.cihaz.sensor.duman.DumanSensoru;
import com.evbeyin.cihaz.sensor.hareket.HareketSensoru;
import com.evbeyin.cihaz.sensor.su_baskini.SuBaskiniSensoru;
import com.evbeyin.cihaz.ses.Hoparlor;
import com.evbeyin.cihaz.ses.SesSistemi;
import com.evbeyin.cihaz.ses.Zil;
import com.evbeyin.cihaz.temel.AkilliCihaz;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Cihaz nesneleri ile veritabanı kayıtları arasında dönüşüm yapar.
 */
public final class CihazDonusturucu {

    private CihazDonusturucu() {
    }

    /**
     * Cihaz nesnelerini veritabanı kayıtlarına çevirir.
     *
     * @param cihazlar
     *            ihaz listesi
     * @return veritabanı kayıtları
     */
    public static List<CihazKaydi> kayitlaraCevir(List<AkilliCihaz> cihazlar) {
        List<CihazKaydi> kayitlar = new ArrayList<>();
        for (AkilliCihaz cihaz : cihazlar) {
            Map<String, Object> ozellikler = new LinkedHashMap<>();
            ozellikler.put("katNo", cihaz.getKatNo());
            ozellikler.put("cihazNo", cihaz.getCihazNo());
            ozellikler.put("nominalVoltaj", cihaz.getNominalVoltaj());
            if (cihaz instanceof Kilit kilit) {
                ozellikler.put("sifre", kilit.sifreGetir());
                ozellikler.put("kilitli", kilit.kilitliMi());
                if (kilit instanceof DisKapiKilidi disKapi) {
                    ozellikler.put("otomatikKilit", disKapi.otomatikKilitMi());
                } else if (kilit instanceof OdaKilidi oda) {
                    ozellikler.put("dolu", oda.doluMu());
                }
            } else if (cihaz instanceof AcipKapatilabilir acKapa) {
                ozellikler.put("acik", acKapa.acikMi());
            }

            if (cihaz instanceof AydinlatmaCihazi aydinlatma) {
                ozellikler.put("sonParlaklik", aydinlatma.sonParlaklikGetir());
            } else if (cihaz instanceof Ekran ekran) {
                ozellikler.put("sonParlaklik", ekran.sonParlaklikGetir());
            }

            if (cihaz instanceof UzaktanKontrolEdilebilir uzaktan) {
                ozellikler.put("bagli", uzaktan.bagliMi());
            }

            if (cihaz instanceof Televizyon televizyon) {
                ozellikler.put("ses", televizyon.sesGetir());
                ozellikler.put("sonSes", televizyon.sonSesSeviyesiGetir());
                ozellikler.put("sessizde", televizyon.sessizdeMi());
                ozellikler.put("kanal", televizyon.kanalGetir());
            } else if (cihaz instanceof SesSistemi sesSistemi) {
                ozellikler.put("sonSes", sesSistemi.sonSesSeviyesiGetir());
                ozellikler.put("sessizde", sesSistemi.sessizdeMi());
                if (sesSistemi instanceof Hoparlor hoparlor && hoparlor.getCalanIcerik() != null) {
                    ozellikler.put("calanIcerik", hoparlor.getCalanIcerik());
                }
            }

            if (cihaz instanceof SicaklikAyarlanabilir sicaklik) {
                ozellikler.put("sicaklik", sicaklik.sicaklikGetir());
            }

            if (cihaz instanceof Programlanabilir programlanabilir) {
                ozellikler.put("programlar", programlariKaydet(programlanabilir.programlariAl()));
            }

            if (cihaz instanceof MikrodalgaFirini mikrodalga) {
                ozellikler.put("guc", mikrodalga.gucGetir());
            }

            if (cihaz instanceof Mikser mikser) {
                ozellikler.put("hiz", mikser.hizGetir());
            } else if (cihaz instanceof Vantilator vantilator) {
                ozellikler.put("hiz", vantilator.hizGetir());
            }

            if (cihaz instanceof RobotSupurge robot) {
                ozellikler.put("sarj", robot.sarjSeviyesiGetir());
                ozellikler.put("temizlikYapiyor", robot.temizlikYapiyorMu());
            }

            if (cihaz instanceof KahveMakinesi kahve) {
                ozellikler.put("kahveTuru", kahve.kahveTuruGetir());
            }

            if (cihaz instanceof Sensor sensor) {
                ozellikler.put("aktif", sensor.aktifMi());
                if (sensor instanceof AciklikSensoru aciklik) {
                    ozellikler.put("acik", aciklik.acikMi());
                    if (aciklik.getSonDegisimZamani() != null) {
                        ozellikler.put("sonDegisimZamani", aciklik.getSonDegisimZamani().toString());
                    }
                } else if (sensor instanceof DumanSensoru duman) {
                    ozellikler.put("dumanAlgilandi", duman.dumanAlgilandiMi());
                } else if (sensor instanceof HareketSensoru hareket) {
                    ozellikler.put("hareketVar", hareket.hareketVarMi());
                    if (hareket.sonHareketZamani() != null) {
                        ozellikler.put("sonHareketZamani", hareket.sonHareketZamani().toString());
                    }
                } else if (sensor instanceof SuBaskiniSensoru su) {
                    ozellikler.put("suAlgilandi", su.suAlgilandiMi());
                }
                List<Map<String, Object>> sensorKayitlari = new ArrayList<>();
                for (SensorVerisi veri : sensor.kaydiAl().verileriAl()) {
                    Map<String, Object> kayit = new LinkedHashMap<>();
                    kayit.put("aciklama", veri.getAciklama());
                    kayit.put("tetiklendi", veri.isTetiklendi());
                    kayit.put("zaman", veri.getZaman().toString());
                    kayit.put("siddet", veri.getSiddet());
                    sensorKayitlari.add(kayit);
                }
                if (!sensorKayitlari.isEmpty()) {
                    ozellikler.put("kayitlar", sensorKayitlari);
                }
            }

            kayitlar.add(new CihazKaydi(cihaz.getClass().getSimpleName(), cihaz.getIsim(), ozellikler));
        }
        return kayitlar;
    }

    /**
     * Veritabanı kayıtlarını cihaz nesnelerine çevirir.
     *
     * @param kayitlar
     *            ihaz kayıtları
     * @return cihaz listesi
     * @throws GecersizDeger
     *             kayıt içeriği veya cihaz türü geçersizse
     */
    public static List<AkilliCihaz> cihazlaraCevir(List<CihazKaydi> kayitlar) throws GecersizDeger {
        List<AkilliCihaz> cihazlar = new ArrayList<>();
        for (CihazKaydi kayit : kayitlar) {
            AkilliCihaz cihaz = cihazOlustur(kayit);
            durumuUygula(cihaz, kayit.getOzellikler());
            cihazlar.add(cihaz);
        }
        return cihazlar;
    }

    private static AkilliCihaz cihazOlustur(CihazKaydi kayit) throws GecersizDeger {
        String tur = kayit.getTur();
        String isim = kayit.getIsim();
        if (tur == null || tur.isBlank()) {
            throw new GecersizDeger("Cihaz türü boş olamaz.");
        }
        if (isim == null || isim.isBlank()) {
            throw new GecersizDeger("Cihaz ismi boş olamaz: " + tur);
        }
        Map<String, Object> ozellikler = kayit.getOzellikler();
        return switch (tur) {
            case "AydinlatmaCihazi" -> new AydinlatmaCihazi(isim);
            case "Abajur" -> new Abajur(isim);
            case "TavanLambasi" -> new TavanLambasi(isim);
            case "DisKapiKilidi" -> kilitOlustur(true, isim, ozellikler);
            case "OdaKilidi" -> kilitOlustur(false, isim, ozellikler);
            case "SesSistemi" -> new SesSistemi(isim);
            case "Hoparlor" -> new Hoparlor(isim);
            case "Zil" -> new Zil(isim);
            case "AciklikSensoru" -> new AciklikSensoru(isim);
            case "KapiSensoru" -> new KapiSensoru(isim);
            case "PencereSensoru" -> new PencereSensoru(isim);
            case "DumanSensoru" -> new DumanSensoru(isim);
            case "HareketSensoru" -> new HareketSensoru(isim);
            case "SuBaskiniSensoru" -> new SuBaskiniSensoru(isim);
            case "Ekran" -> new Ekran(isim);
            case "Monitor" -> new Monitor(isim);
            case "Televizyon" -> new Televizyon(isim);
            case "EvAleti" -> new EvAleti(isim);
            case "BulasikMakinesi" -> new BulasikMakinesi(isim);
            case "Buzdolabi" -> new Buzdolabi(isim);
            case "CamasirMakinesi" -> new CamasirMakinesi(isim);
            case "Firin" -> new Firin(isim);
            case "MikrodalgaFirini" -> new MikrodalgaFirini(isim);
            case "KahveMakinesi" -> new KahveMakinesi(isim);
            case "Mikser" -> new Mikser(isim);
            case "RobotSupurge" -> new RobotSupurge(isim);
            case "Iklimlendirme" -> new Iklimlendirme(isim);
            case "Klima" -> new Klima(isim);
            case "Vantilator" -> new Vantilator(isim);
            case "Kombi" -> new Kombi(isim);
            case "YogusmaliKombi" -> new YogusmaliKombi(isim);
            default -> throw new GecersizDeger("Bilinmeyen cihaz türü: " + tur);
        };
    }

    private static Kilit kilitOlustur(boolean disKapi, String isim, Map<String, Object> ozellikler)
            throws GecersizDeger {
        String sifre = metinDeger(ozellikler, "sifre", null);
        if (disKapi) {
            return sifre == null ? new DisKapiKilidi(isim) : new DisKapiKilidi(isim, sifre);
        }
        return sifre == null ? new OdaKilidi(isim) : new OdaKilidi(isim, sifre);
    }

    private static void durumuUygula(AkilliCihaz cihaz, Map<String, Object> ozellikler) throws GecersizDeger {
        int katNo = tamSayiDeger(ozellikler, "katNo", Byte.toUnsignedInt(cihaz.getKatNo()));
        int cihazNo = tamSayiDeger(ozellikler, "cihazNo", Short.toUnsignedInt(cihaz.getCihazNo()));
        double nominalVoltaj = ondalikSayiDeger(ozellikler, "nominalVoltaj", cihaz.getNominalVoltaj());
        if (katNo < 1 || katNo > 100) {
            throw new GecersizDeger("Kayıtlı kat numarası geçersiz: " + katNo);
        }
        if (cihazNo < 1 || cihazNo > 9999) {
            throw new GecersizDeger("Kayıtlı cihaz numarası geçersiz: " + cihazNo);
        }
        if (Double.isNaN(nominalVoltaj) || Double.isInfinite(nominalVoltaj) || nominalVoltaj < 100.0
                || nominalVoltaj > 240.0) {
            throw new GecersizDeger("Kayıtlı nominal voltaj geçersiz: " + nominalVoltaj);
        }
        cihaz.durumYukle((byte) katNo, (short) cihazNo, (float) nominalVoltaj);

        if (cihaz instanceof Kilit kilit) {
            if (kilit instanceof DisKapiKilidi disKapi) {
                disKapi.otomatikKilitAyarla(booleanDeger(ozellikler, "otomatikKilit", true));
            } else if (kilit instanceof OdaKilidi oda) {
                oda.doluAyarla(booleanDeger(ozellikler, "dolu", false));
            }
            kilit.durumYukle(booleanDeger(ozellikler, "kilitli", true));
        } else if (cihaz instanceof Televizyon televizyon) {
            boolean sessizde = booleanDeger(ozellikler, "sessizde", false);
            int sonSes = tamSayiDeger(ozellikler, "sonSes", SesAyarlanabilir.VARSAYILAN_SES);
            int ses = tamSayiDeger(ozellikler, "ses", sessizde ? SesAyarlanabilir.MIN_SES : sonSes);
            televizyon.durumYukle(booleanDeger(ozellikler, "acik", false),
                    tamSayiDeger(ozellikler, "sonParlaklik", ParlaklikAyarlanabilir.VARSAYILAN_PARLAKLIK),
                    booleanDeger(ozellikler, "bagli", true), ses, sonSes, sessizde,
                    tamSayiDeger(ozellikler, "kanal", 1));
        } else if (cihaz instanceof Ekran ekran) {
            ekran.durumYukle(booleanDeger(ozellikler, "acik", false),
                    tamSayiDeger(ozellikler, "sonParlaklik", ParlaklikAyarlanabilir.VARSAYILAN_PARLAKLIK),
                    booleanDeger(ozellikler, "bagli", true));
        } else if (cihaz instanceof AydinlatmaCihazi aydinlatma) {
            int sonParlaklik = tamSayiDeger(ozellikler, "sonParlaklik", ParlaklikAyarlanabilir.VARSAYILAN_PARLAKLIK);
            aydinlatma.durumYukle(booleanDeger(ozellikler, "acik", false), sonParlaklik);
        } else if (cihaz instanceof SesSistemi sesSistemi) {
            int sonSes = tamSayiDeger(ozellikler, "sonSes", SesAyarlanabilir.VARSAYILAN_SES);
            sesSistemi.durumYukle(booleanDeger(ozellikler, "acik", false), sonSes,
                    booleanDeger(ozellikler, "sessizde", false));
            if (sesSistemi instanceof Hoparlor hoparlor) {
                hoparlor.durumYukle(metinDeger(ozellikler, "calanIcerik", null));
            }
        } else if (cihaz instanceof EvAleti evAleti) {
            evAleti.durumYukle(booleanDeger(ozellikler, "acik", false), booleanDeger(ozellikler, "bagli", true));
        } else if (cihaz instanceof Iklimlendirme iklimlendirme) {
            iklimlendirme.durumYukle(booleanDeger(ozellikler, "acik", false), booleanDeger(ozellikler, "bagli", true));
        }

        if (cihaz instanceof Buzdolabi buzdolabi) {
            buzdolabi.durumYukle(ondalikSayiDeger(ozellikler, "sicaklik", 4.0));
        } else if (cihaz instanceof Firin firin) {
            firin.durumYukle(ondalikSayiDeger(ozellikler, "sicaklik", 180.0));
        } else if (cihaz instanceof Klima klima) {
            klima.durumYukle(ondalikSayiDeger(ozellikler, "sicaklik", 22.0));
        } else if (cihaz instanceof Kombi kombi) {
            kombi.durumYukle(ondalikSayiDeger(ozellikler, "sicaklik", 50.0));
        }

        if (cihaz instanceof MikrodalgaFirini mikrodalga) {
            mikrodalga.durumYukle(tamSayiDeger(ozellikler, "guc", 5));
        }

        if (cihaz instanceof Mikser mikser) {
            mikser.durumYukle(tamSayiDeger(ozellikler, "hiz", Mikser.MIN_HIZ));
        } else if (cihaz instanceof Vantilator vantilator) {
            vantilator.durumYukle(tamSayiDeger(ozellikler, "hiz", Vantilator.MIN_HIZ));
        }

        if (cihaz instanceof RobotSupurge robot) {
            robot.durumYukle(tamSayiDeger(ozellikler, "sarj", RobotSupurge.MAX_SARJ),
                    booleanDeger(ozellikler, "temizlikYapiyor", false));
        }

        if (cihaz instanceof KahveMakinesi kahve) {
            kahve.durumYukle(metinDeger(ozellikler, "kahveTuru", "Türk Kahvesi"));
        }

        if (cihaz instanceof Sensor sensor) {
            sensor.aktiflikYukle(booleanDeger(ozellikler, "aktif", true));
            if (sensor instanceof AciklikSensoru aciklik) {
                aciklik.durumYukle(booleanDeger(ozellikler, "acik", false), zamanDeger(ozellikler, "sonDegisimZamani"));
            } else if (sensor instanceof DumanSensoru duman) {
                duman.durumYukle(booleanDeger(ozellikler, "dumanAlgilandi", false));
            } else if (sensor instanceof HareketSensoru hareket) {
                hareket.durumYukle(booleanDeger(ozellikler, "hareketVar", false),
                        zamanDeger(ozellikler, "sonHareketZamani"));
            } else if (sensor instanceof SuBaskiniSensoru su) {
                su.durumYukle(booleanDeger(ozellikler, "suAlgilandi", false));
            }
            Object kayitlarDegeri = ozellikler.get("kayitlar");
            if (kayitlarDegeri != null) {
                if (!(kayitlarDegeri instanceof List<?> kayitListesi)) {
                    throw new GecersizDeger("Sensör kayıtları liste olmalıdır: " + sensor.getIsim());
                }
                for (Object oge : kayitListesi) {
                    Map<String, Object> kayitMap = metinAnahtarliHarita(oge, "Sensör kaydı");
                    String aciklama = zorunluMetin(kayitMap, "aciklama");
                    boolean tetiklendi = booleanDeger(kayitMap, "tetiklendi", false);
                    LocalDateTime zaman = zamanDeger(kayitMap, "zaman");
                    int siddet = tamSayiDeger(kayitMap, "siddet", 50);
                    if (siddet < 0 || siddet > 100) {
                        throw new GecersizDeger("Geçersiz sensör şiddeti: " + siddet);
                    }
                    try {
                        sensor.kayitEkle(new SensorVerisi(aciklama, tetiklendi, zaman, (byte) siddet));
                    } catch (IllegalArgumentException e) {
                        throw new GecersizDeger("Geçersiz sensör kaydı: " + e.getMessage(), e);
                    }
                }
            }
        }

        if (cihaz instanceof Programlanabilir programlanabilir) {
            programlariYukle(programlanabilir, ozellikler);
        }
    }

    private static List<Map<String, Object>> programlariKaydet(List<Program> programlar) {
        List<Map<String, Object>> liste = new ArrayList<>();
        for (Program program : programlar) {
            Map<String, Object> kayit = new LinkedHashMap<>();
            kayit.put("id", program.getID());
            kayit.put("ad", program.getAd());
            kayit.put("zamanlama", program.getZamanlama());
            kayit.put("eylem", program.getEylem());
            kayit.put("aktif", program.isAktif());
            liste.add(kayit);
        }
        return liste;
    }

    private static void programlariYukle(Programlanabilir programlanabilir, Map<String, Object> ozellikler)
            throws GecersizDeger {
        Object deger = ozellikler.get("programlar");
        if (deger == null) {
            return;
        }
        if (!(deger instanceof List<?> liste)) {
            throw new GecersizDeger("Programlar alanı liste olmalıdır.");
        }
        for (Object oge : liste) {
            Map<String, Object> programMap = metinAnahtarliHarita(oge, "Program kaydı");
            String id = zorunluMetin(programMap, "id");
            String ad = metinDeger(programMap, "ad", "");
            String zamanlama = zorunluMetin(programMap, "zamanlama");
            String eylem = zorunluMetin(programMap, "eylem");
            boolean aktif = booleanDeger(programMap, "aktif", true);
            try {
                programlanabilir.programEkle(new Program(id, ad, zamanlama, eylem, aktif));
            } catch (IllegalArgumentException e) {
                throw new GecersizDeger("Geçersiz program kaydı: " + e.getMessage(), e);
            } catch (BaglantiHatasi | CihazTakilmasi e) {
                throw new GecersizDeger("Program yüklenemedi: " + e.getMessage(), e);
            }
        }
    }

    private static Map<String, Object> metinAnahtarliHarita(Object nesne, String baglam) throws GecersizDeger {
        if (!(nesne instanceof Map<?, ?> hamHarita)) {
            throw new GecersizDeger(baglam + " nesne olmalıdır.");
        }
        Map<String, Object> sonuc = new LinkedHashMap<>();
        for (Map.Entry<?, ?> giris : hamHarita.entrySet()) {
            if (!(giris.getKey() instanceof String anahtar)) {
                throw new GecersizDeger(baglam + " anahtarları metin olmalıdır.");
            }
            sonuc.put(anahtar, giris.getValue());
        }
        return sonuc;
    }

    private static boolean booleanDeger(Map<String, Object> ozellikler, String anahtar, boolean varsayilan)
            throws GecersizDeger {
        Object deger = ozellikler.get(anahtar);
        if (deger == null) {
            return varsayilan;
        }
        if (deger instanceof Boolean sonuc) {
            return sonuc;
        }
        if (deger instanceof String metin) {
            if (metin.equalsIgnoreCase("true")) {
                return true;
            }
            if (metin.equalsIgnoreCase("false")) {
                return false;
            }
        }
        throw new GecersizDeger("Geçersiz boolean değer (" + anahtar + "): " + deger);
    }

    private static int tamSayiDeger(Map<String, Object> ozellikler, String anahtar, int varsayilan)
            throws GecersizDeger {
        Object deger = ozellikler.get(anahtar);
        if (deger == null) {
            return varsayilan;
        }
        if (deger instanceof Number sayi) {
            double sayiDegeri = sayi.doubleValue();
            if (Double.isNaN(sayiDegeri) || Double.isInfinite(sayiDegeri) || sayiDegeri != Math.rint(sayiDegeri)
                    || sayiDegeri < Integer.MIN_VALUE || sayiDegeri > Integer.MAX_VALUE) {
                throw new GecersizDeger("Geçersiz tam sayı değer (" + anahtar + "): " + deger);
            }
            return (int) sayiDegeri;
        }
        if (deger instanceof String metin) {
            try {
                return Integer.parseInt(metin.trim());
            } catch (NumberFormatException e) {
                throw new GecersizDeger("Geçersiz tam sayı değer (" + anahtar + "): " + metin, e);
            }
        }
        throw new GecersizDeger("Geçersiz tam sayı değer (" + anahtar + "): " + deger);
    }

    private static double ondalikSayiDeger(Map<String, Object> ozellikler, String anahtar, double varsayilan)
            throws GecersizDeger {
        Object deger = ozellikler.get(anahtar);
        if (deger == null) {
            return varsayilan;
        }
        if (deger instanceof Number sayi) {
            double sayiDegeri = sayi.doubleValue();
            if (Double.isNaN(sayiDegeri) || Double.isInfinite(sayiDegeri)) {
                throw new GecersizDeger("Geçersiz ondalık sayı değer (" + anahtar + "): " + deger);
            }
            return sayiDegeri;
        }
        if (deger instanceof String metin) {
            try {
                return Double.parseDouble(metin.replace(',', '.').trim());
            } catch (NumberFormatException e) {
                throw new GecersizDeger("Geçersiz ondalık sayı değer (" + anahtar + "): " + metin, e);
            }
        }
        throw new GecersizDeger("Geçersiz ondalık sayı değer (" + anahtar + "): " + deger);
    }

    private static String metinDeger(Map<String, Object> ozellikler, String anahtar, String varsayilan) {
        Object deger = ozellikler.get(anahtar);
        if (deger == null) {
            return varsayilan;
        }
        if (deger instanceof String metin) {
            return metin;
        }
        return String.valueOf(deger);
    }

    private static String zorunluMetin(Map<String, Object> ozellikler, String anahtar) throws GecersizDeger {
        String deger = metinDeger(ozellikler, anahtar, null);
        if (deger == null || deger.isBlank()) {
            throw new GecersizDeger("Zorunlu alan boş olamaz: " + anahtar);
        }
        return deger;
    }

    private static LocalDateTime zamanDeger(Map<String, Object> ozellikler, String anahtar) throws GecersizDeger {
        Object deger = ozellikler.get(anahtar);
        if (deger == null) {
            return null;
        }
        if (!(deger instanceof String metin)) {
            throw new GecersizDeger("Geçersiz tarih-saat değeri (" + anahtar + "): " + deger);
        }
        if (metin.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(metin);
        } catch (DateTimeParseException e) {
            throw new GecersizDeger("Geçersiz tarih-saat değeri (" + anahtar + "): " + metin, e);
        }
    }
}
