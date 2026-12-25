package com.evbeyin.cihaz.ev_aleti;

import java.util.ArrayList;
import java.util.List;

import com.evbeyin.arayuz.Programlanabilir;
import com.evbeyin.arayuz.model.Program;
import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;

/**
 * Program desteği olan akıllı çamaşır makinesi.
 */
public class CamasirMakinesi extends EvAleti implements Programlanabilir {

    private final List<Program> programlar = new ArrayList<>();

    /**
     * Yeni bir çamaşır makinesi oluşturur.
     *
     * @param isim
     *            çamaşır makinesi ismi
     */
    public CamasirMakinesi(String isim) {
        super(isim);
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
}
