package com.evbeyin.cihaz.iklimlendirme.kombi;

import java.util.ArrayList;
import java.util.List;

import com.evbeyin.arayuz.Programlanabilir;
import com.evbeyin.arayuz.SicaklikAyarlanabilir;
import com.evbeyin.arayuz.model.Program;
import com.evbeyin.cihaz.iklimlendirme.Iklimlendirme;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Sıcaklık ayarı ve program desteği olan kombi.
 */
public class Kombi extends Iklimlendirme implements SicaklikAyarlanabilir, Programlanabilir {

    public static final double MIN_SICAKLIK = 30.0;
    public static final double MAX_SICAKLIK = 80.0;

    private double sicaklik;
    private final List<Program> programlar = new ArrayList<>();

    /**
     * Yeni bir kombi oluşturur.
     *
     * @param isim
     *            kombi ismi
     */
    public Kombi(String isim) {
        super(isim);
        this.sicaklik = 50.0;
    }

    @Override
    public void sicaklikAyarla(double derece) throws GecersizDeger, BaglantiHatasi {
        sicaklikDogrula(derece);
        this.sicaklik = derece;
        System.out.println(getIsim() + " sıcaklığı " + sicaklik + " °C olarak ayarlandı.");
    }

    /**
     * Kayıtlı sıcaklık değerini sessizce yükler.
     *
     * @param derece
     *            sıcaklık değeri
     * @throws GecersizDeger
     *             sıcaklık aralık dışındaysa
     */
    public void durumYukle(double derece) throws GecersizDeger {
        sicaklikDogrula(derece);
        this.sicaklik = derece;
    }

    private void sicaklikDogrula(double derece) throws GecersizDeger {
        if (Double.isNaN(derece) || derece < MIN_SICAKLIK || derece > MAX_SICAKLIK) {
            throw new GecersizDeger(
                    "Sıcaklık " + MIN_SICAKLIK + " ile " + MAX_SICAKLIK + " arasında olmalıdır. Girilen: " + derece);
        }
    }

    @Override
    public double sicaklikGetir() {
        return sicaklik;
    }

    @Override
    public void programEkle(Program program) throws GecersizDeger, BaglantiHatasi, CihazTakilmasi {
        if (program == null) {
            throw new GecersizDeger("Program boş olamaz.");
        }
        if (programlar.contains(program)) {
            throw new GecersizDeger("Program zaten kayıtlı: " + program.getID());
        }
        programlar.add(program);
    }

    @Override
    public List<Program> programlariAl() {
        return List.copyOf(programlar);
    }

    @Override
    public boolean programSil(String id) throws GecersizDeger, BaglantiHatasi, CihazTakilmasi {
        if (id == null || id.isBlank()) {
            throw new GecersizDeger("Program ID boş olamaz.");
        }
        return programlar.removeIf(program -> program.getID().equals(id));
    }

    @Override
    public void tumProgramlariTemizle() throws BaglantiHatasi, CihazTakilmasi {
        programlar.clear();
    }

    @Override
    protected void ozelKomutGonder(String komut) throws GecersizDeger, BaglantiHatasi {
        if (komut.startsWith("sicaklik ")) {
            try {
                sicaklikAyarla(Double.parseDouble(komut.substring("sicaklik ".length()).replace(',', '.').trim()));
            } catch (NumberFormatException e) {
                throw new GecersizDeger("Sıcaklık değeri sayı olmalıdır.", e);
            }
        } else {
            super.ozelKomutGonder(komut);
        }
    }

    @Override
    public String durumBildir() throws BaglantiHatasi, CihazTakilmasi {
        return super.durumBildir() + ", sıcaklık: " + sicaklik + " °C";
    }
}
