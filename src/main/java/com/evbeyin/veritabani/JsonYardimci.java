package com.evbeyin.veritabani;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.evbeyin.istisna.GecersizDeger;

/**
 * Bağımlılık olmadan küçük JSON yazma ve okuma işlemlerini yürütür.
 */
public final class JsonYardimci {

    public JsonYardimci() {
    }

    /**
     * Nesneyi okunaklı JSON metnine çevirir.
     *
     * @param deger
     *            JSON değeri
     * @return JSON metni
     * @throws GecersizDeger
     *             desteklenmeyen değer türü varsa
     */
    public static String yaz(Object deger) throws GecersizDeger {
        StringBuilder yazici = new StringBuilder();
        yaz(deger, yazici, 0);
        yazici.append('\n');
        return yazici.toString();
    }

    private static void yaz(Object deger, StringBuilder yazici, int girinti) throws GecersizDeger {
        if (deger == null) {
            yazici.append("null");
            return;
        }
        if (deger instanceof String metin) {
            yazMetin(metin, yazici);
            return;
        }
        if (deger instanceof Boolean || deger instanceof Integer || deger instanceof Long || deger instanceof Short
                || deger instanceof Byte) {
            yazici.append(deger);
            return;
        }
        if (deger instanceof Number sayi) {
            double sayiDegeri = sayi.doubleValue();
            if (Double.isNaN(sayiDegeri) || Double.isInfinite(sayiDegeri)) {
                throw new GecersizDeger("JSON'da sonsuz veya NaN sayı saklanamaz.");
            }
            yazici.append(sayi);
            return;
        }
        if (deger instanceof Map<?, ?> harita) {
            yazHarita(harita, yazici, girinti);
            return;
        }
        if (deger instanceof List<?> liste) {
            yazListe(liste, yazici, girinti);
            return;
        }
        throw new GecersizDeger("JSON ile yazılamayan değer türü: " + deger.getClass().getSimpleName());
    }

    private static void yazHarita(Map<?, ?> harita, StringBuilder yazici, int girinti) throws GecersizDeger {
        if (harita.isEmpty()) {
            yazici.append("{}");
            return;
        }
        yazici.append("{\n");
        int sira = 0;
        for (Map.Entry<?, ?> giris : harita.entrySet()) {
            bosluk(yazici, girinti + 1);
            yazMetin(String.valueOf(giris.getKey()), yazici);
            yazici.append(": ");
            yaz(giris.getValue(), yazici, girinti + 1);
            if (++sira < harita.size()) {
                yazici.append(',');
            }
            yazici.append('\n');
        }
        bosluk(yazici, girinti);
        yazici.append('}');
    }

    private static void yazListe(List<?> liste, StringBuilder yazici, int girinti) throws GecersizDeger {
        if (liste.isEmpty()) {
            yazici.append("[]");
            return;
        }
        yazici.append("[\n");
        for (int i = 0; i < liste.size(); i++) {
            bosluk(yazici, girinti + 1);
            yaz(liste.get(i), yazici, girinti + 1);
            if (i + 1 < liste.size()) {
                yazici.append(',');
            }
            yazici.append('\n');
        }
        bosluk(yazici, girinti);
        yazici.append(']');
    }

    private static void yazMetin(String metin, StringBuilder yazici) {
        yazici.append('"');
        for (int i = 0; i < metin.length(); i++) {
            char karakter = metin.charAt(i);
            switch (karakter) {
                case '"' -> yazici.append("\\\"");
                case '\\' -> yazici.append("\\\\");
                case '\b' -> yazici.append("\\b");
                case '\f' -> yazici.append("\\f");
                case '\n' -> yazici.append("\\n");
                case '\r' -> yazici.append("\\r");
                case '\t' -> yazici.append("\\t");
                default -> {
                    if (karakter < 0x20) {
                        yazici.append(String.format("\\u%04x", (int) karakter));
                    } else {
                        yazici.append(karakter);
                    }
                }
            }
        }
        yazici.append('"');
    }

    private static void bosluk(StringBuilder yazici, int girinti) {
        yazici.append("  ".repeat(girinti));
    }

    /**
     * JSON metnini harita, liste, metin, sayı, boolean ve null değerlerine çevirir.
     *
     * @param icerik
     *            JSON metni
     * @return ayrıştırılmış değer
     * @throws GecersizDeger
     *             JSON geçersizse
     */
    public static Object oku(String icerik) throws GecersizDeger {
        Okuyucu okuyucu = new Okuyucu(icerik);
        okuyucu.boslukAtla();
        Object deger = okuyucu.degerOku();
        okuyucu.boslukAtla();
        if (!okuyucu.sondaMi()) {
            throw okuyucu.hata("Değer sonrasında beklenmeyen içerik");
        }
        return deger;
    }

    private static final class Okuyucu {

        private final String metin;
        private int konum;

        private Okuyucu(String metin) {
            this.metin = metin;
        }

        private Object degerOku() throws GecersizDeger {
            if (sondaMi()) {
                throw hata("Beklenmeyen dosya sonu");
            }
            char karakter = bak();
            if (karakter == '{') {
                return haritaOku();
            }
            if (karakter == '[') {
                return listeOku();
            }
            if (karakter == '"') {
                return metinOku();
            }
            if (karakter == 't') {
                kelimeBekle("true");
                return Boolean.TRUE;
            }
            if (karakter == 'f') {
                kelimeBekle("false");
                return Boolean.FALSE;
            }
            if (karakter == 'n') {
                kelimeBekle("null");
                return null;
            }
            if (karakter == '-' || (karakter >= '0' && karakter <= '9')) {
                return sayiOku();
            }
            throw hata("Geçersiz değer başlangıcı: '" + karakter + "'");
        }

        private Map<String, Object> haritaOku() throws GecersizDeger {
            Map<String, Object> harita = new LinkedHashMap<>();
            al();
            boslukAtla();
            if (bak() == '}') {
                al();
                return harita;
            }
            while (true) {
                boslukAtla();
                if (bak() != '"') {
                    throw hata("Nesne anahtarı metin olmalıdır");
                }
                String anahtar = metinOku();
                boslukAtla();
                karakterBekle(':');
                boslukAtla();
                harita.put(anahtar, degerOku());
                boslukAtla();
                if (bak() == ',') {
                    al();
                    continue;
                }
                if (bak() == '}') {
                    al();
                    return harita;
                }
                throw hata("Nesne içinde ',' veya '}' bekleniyordu");
            }
        }

        private List<Object> listeOku() throws GecersizDeger {
            List<Object> liste = new ArrayList<>();
            al();
            boslukAtla();
            if (bak() == ']') {
                al();
                return liste;
            }
            while (true) {
                boslukAtla();
                liste.add(degerOku());
                boslukAtla();
                if (bak() == ',') {
                    al();
                    continue;
                }
                if (bak() == ']') {
                    al();
                    return liste;
                }
                throw hata("Liste içinde ',' veya ']' bekleniyordu");
            }
        }

        private String metinOku() throws GecersizDeger {
            al();
            StringBuilder sonuc = new StringBuilder();
            while (!sondaMi()) {
                char karakter = al();
                if (karakter == '"') {
                    return sonuc.toString();
                }
                if (karakter == '\\') {
                    if (sondaMi()) {
                        throw hata("Kaçış dizisi tamamlanmadı");
                    }
                    char kacis = al();
                    switch (kacis) {
                        case '"' -> sonuc.append('"');
                        case '\\' -> sonuc.append('\\');
                        case '/' -> sonuc.append('/');
                        case 'b' -> sonuc.append('\b');
                        case 'f' -> sonuc.append('\f');
                        case 'n' -> sonuc.append('\n');
                        case 'r' -> sonuc.append('\r');
                        case 't' -> sonuc.append('\t');
                        case 'u' -> sonuc.append(unicodeOku());
                        default -> throw hata("Geçersiz kaçış dizisi: \\" + kacis);
                    }
                } else {
                    if (karakter < 0x20) {
                        throw hata("Metin içinde kontrol karakteri olamaz");
                    }
                    sonuc.append(karakter);
                }
            }
            throw hata("Metin kapanmadan dosya bitti");
        }

        private char unicodeOku() throws GecersizDeger {
            if (konum + 4 > metin.length()) {
                throw hata("Eksik unicode kaçışı");
            }
            String parca = metin.substring(konum, konum + 4);
            konum += 4;
            try {
                return (char) Integer.parseInt(parca, 16);
            } catch (NumberFormatException e) {
                throw hata("Geçersiz unicode kaçışı: " + parca);
            }
        }

        private Number sayiOku() throws GecersizDeger {
            int baslangic = konum;
            if (bak() == '-') {
                al();
            }
            if (sondaMi() || !rakamMi(bak())) {
                throw hata("Sayı bekleniyordu");
            }
            if (bak() == '0') {
                al();
            } else {
                while (!sondaMi() && rakamMi(bak())) {
                    al();
                }
            }
            boolean ondalik = false;
            if (!sondaMi() && bak() == '.') {
                ondalik = true;
                al();
                if (sondaMi() || !rakamMi(bak())) {
                    throw hata("Ondalık kısmı eksik");
                }
                while (!sondaMi() && rakamMi(bak())) {
                    al();
                }
            }
            if (!sondaMi() && (bak() == 'e' || bak() == 'E')) {
                ondalik = true;
                al();
                if (!sondaMi() && (bak() == '+' || bak() == '-')) {
                    al();
                }
                if (sondaMi() || !rakamMi(bak())) {
                    throw hata("Üs kısmı eksik");
                }
                while (!sondaMi() && rakamMi(bak())) {
                    al();
                }
            }
            String sayiMetni = metin.substring(baslangic, konum);
            try {
                return ondalik ? Double.parseDouble(sayiMetni) : Long.parseLong(sayiMetni);
            } catch (NumberFormatException e) {
                throw hata("Geçersiz sayı: " + sayiMetni);
            }
        }

        private void kelimeBekle(String kelime) throws GecersizDeger {
            if (!metin.startsWith(kelime, konum)) {
                throw hata("Geçersiz değer: " + kelime + " bekleniyordu");
            }
            konum += kelime.length();
        }

        private void karakterBekle(char beklenen) throws GecersizDeger {
            if (al() != beklenen) {
                throw hata("'" + beklenen + "' bekleniyordu");
            }
        }

        private void boslukAtla() {
            while (!sondaMi() && Character.isWhitespace(metin.charAt(konum))) {
                konum++;
            }
        }

        private char bak() throws GecersizDeger {
            if (sondaMi()) {
                throw hata("Beklenmeyen dosya sonu");
            }
            return metin.charAt(konum);
        }

        private char al() throws GecersizDeger {
            if (sondaMi()) {
                throw hata("Beklenmeyen dosya sonu");
            }
            return metin.charAt(konum++);
        }

        private boolean sondaMi() {
            return konum >= metin.length();
        }

        private boolean rakamMi(char karakter) {
            return karakter >= '0' && karakter <= '9';
        }

        private GecersizDeger hata(String mesaj) {
            return new GecersizDeger("JSON ayrıştırma hatası (konum " + konum + "): " + mesaj);
        }
    }
}
