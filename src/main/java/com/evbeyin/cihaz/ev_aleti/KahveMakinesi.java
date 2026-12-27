package com.evbeyin.cihaz.ev_aleti;

import java.util.ArrayList;
import java.util.List;

import com.evbeyin.arayuz.Programlanabilir;
import com.evbeyin.arayuz.model.Program;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Program desteği olan akıllı kahve makinesi.
 */
public class KahveMakinesi extends EvAleti implements Programlanabilir {

    private final List<Program> programlar = new ArrayList<>();
    private String kahveTuru;

    /**
     * Yeni bir kahve makinesi oluşturur.
     *
     * @param isim
     *            kahve makinesi ismi
     */
    public KahveMakinesi(String isim) {
        super(isim);
        this.kahveTuru = "Türk Kahvesi";
    }

    /**
     * Seçilen türde kahve hazırlar.
     *
     * @param tur
     *            kahve türü
     * @throws GecersizDeger
     *             tür boşsa
     */
    public void kahveYap(String tur) throws GecersizDeger {
        if (tur == null || tur.isBlank()) {
            throw new GecersizDeger("Kahve türü boş olamaz.");
        }
        this.kahveTuru = tur;
        System.out.println(getIsim() + " " + kahveTuru + " hazırlıyor.");
    }

    /** Son hazırlanan kahve türünü döndürür. */
    public String kahveTuruGetir() {
        return kahveTuru;
    }

    /**
     * Kayıtlı kahve türünü sessizce yükler.
     *
     * @param kahveTuru
     *            kahve türü
     * @throws GecersizDeger
     *             tür boşsa
     */
    public void durumYukle(String kahveTuru) throws GecersizDeger {
        if (kahveTuru == null || kahveTuru.isBlank()) {
            throw new GecersizDeger("Kayıtlı kahve türü boş olamaz.");
        }
        this.kahveTuru = kahveTuru;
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
        if (komut.startsWith("kahve ")) {
            kahveYap(komut.substring("kahve ".length()).trim());
        } else {
            super.ozelKomutGonder(komut);
        }
    }

    @Override
    public String durumBildir() throws BaglantiHatasi, CihazTakilmasi {
        return super.durumBildir() + ", kahve türü: " + kahveTuru;
    }
}
