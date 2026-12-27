package com.evbeyin.veritabani;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Scanner;

/**
 * Veritabanı dosyalarının güvenli okunması ve atomik yazılması için yardımcı
 * metotlar.
 */
public final class VeritabaniDosya {

    private VeritabaniDosya() {
    }

    /**
     * Dosyayı UTF-8 olarak okur ve varsa BOM karakterini temizler.
     *
     * @param dosya
     *            okunacak dosya
     * @return dosya içeriği
     * @throws IOException
     *             dosya okunamazsa
     */
    public static String oku(Path dosya) throws IOException {
        StringBuilder icerik = new StringBuilder();
        try (Scanner tarayici = new Scanner(dosya.toFile(), StandardCharsets.UTF_8)) {
            tarayici.useDelimiter("\\A");
            while (tarayici.hasNext()) {
                icerik.append(tarayici.next());
            }
        }
        String metin = icerik.toString();
        if (!metin.isEmpty() && metin.charAt(0) == '\uFEFF') {
            return metin.substring(1);
        }
        return metin;
    }

    /**
     * İçeriği geçici dosyaya yazıp hedef dosyaya atomik olarak taşır.
     *
     * @param dosya
     *            hedef dosya
     * @param icerik
     *            yazılacak içerik
     * @throws IOException
     *             yazma veya taşıma başarısızsa
     */
    public static void atomikYaz(Path dosya, String icerik) throws IOException {
        Path hedef = dosya.toAbsolutePath();
        Path ustDizin = hedef.getParent();
        if (ustDizin != null) {
            Files.createDirectories(ustDizin);
        }
        Path gecici = Files.createTempFile(ustDizin, dosya.getFileName().toString() + ".", ".tmp");
        try {
            Files.writeString(gecici, icerik, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
            try {
                Files.move(gecici, hedef, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(gecici, hedef, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            Files.deleteIfExists(gecici);
            throw e;
        }
    }
}
