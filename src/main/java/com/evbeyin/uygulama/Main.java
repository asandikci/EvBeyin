package com.evbeyin.uygulama;

import java.io.File;
import java.util.Locale;

import com.evbeyin.istisna.GecersizDeger;

public class Main {

    /** Sürüm bilgisi dışarıdan değiştirilemesin diye sabit tutulur. */
    private static final String VERSION = "1.0.0-SNAPSHOT";

    public static void main(String[] args) {
        try {
            String configYolu = argumanlariIsle(args);
            if (configYolu == null) {
                return;
            }

            Application app = new Application(configYolu);
            app.run();
        } catch (GecersizDeger e) {
            System.err.println("Başlatma Hatası " + e.getMessage());
            System.err.println("Geçerli parametreleri görmek için '--yardim' kullanın.");
        }
    }

    private static String argumanlariIsle(String[] args) throws GecersizDeger {
        String configYolu = "veritabani" + File.separator + "veritabani.json";

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];

            if (arg.startsWith("--config=")) {
                String deger = arg.substring("--config=".length()).trim();
                configYolunuDogrula(deger);
                configYolu = deger;
                continue;
            }

            switch (arg) {
                case "--yardim", "-y" -> {
                    printHelp();
                    return null;
                }
                case "--version", "-v" -> {
                    System.out.println("Ev Beyin Sürüm: " + VERSION);
                    return null;
                }
                case "--cikis", "--exit", "-q" -> {
                    System.out.println("Çıkış argümanı algılandı, uygulama başlatılmadan sonlandırılıyor.");
                    return null;
                }
                case "--config", "-c" -> {
                    if (i + 1 >= args.length || args[i + 1].startsWith("-")) {
                        throw new GecersizDeger(
                                "--config parametresinden sonra geçerli bir dosya yolu belirtilmelidir.");
                    }
                    String deger = args[++i].trim();
                    configYolunuDogrula(deger);
                    configYolu = deger;
                }
                default -> throw new GecersizDeger("Bilinmeyen argüman: " + arg);
            }
        }
        return configYolu;
    }

    private static void configYolunuDogrula(String yol) throws GecersizDeger {
        if (yol.isEmpty()) {
            throw new GecersizDeger("Veritabanı dosya yolu boş olamaz.");
        }

        String kucukYol = yol.toLowerCase(Locale.ROOT);
        if (!kucukYol.endsWith(".json") && !kucukYol.endsWith(".xml")) {
            throw new GecersizDeger("Desteklenmeyen dosya uzantısı ('" + yol + "'). Sadece .json veya .xml kullanın.");
        }
    }

    /** Komut satırı yardım metnini yazdırır. */
    private static void printHelp() {
        System.out.println("""
                Kullanım: ev-beyin [SEÇENEKLER]

                Seçenekler:
                  --yardim, -y               Bu yardım mesajını gösterir ve çıkar
                  --version, -v            Uygulama sürüm bilgisini gösterir ve çıkar
                  --config, -c <yol>       Veritabanı dosyasının yolunu belirler (.json veya .xml)
                  --cikis, --exit, -q      Uygulamayı başlatmadan güvenli çıkış yapar
                """);
    }
}
