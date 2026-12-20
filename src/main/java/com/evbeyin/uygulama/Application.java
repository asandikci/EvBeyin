package com.evbeyin.uygulama;

import com.evbeyin.istisna.BaglantiHatasi;
import com.evbeyin.istisna.CihazBulunamadi;
import com.evbeyin.istisna.CihazTakilmasi;
import com.evbeyin.istisna.GecersizDeger;
import java.util.Locale;
import java.util.Scanner;

public class Application {

    private final String configYolu;
    private boolean calisiyor;

    public Application(String configYolu) {
        this.configYolu = configYolu;
    }

    public void run() {
        System.out.println(
            "Ev Beyin Akıllı Ev Yönetim Sistemi başlatılıyor..."
        );
        System.out.println("Kullanılan yapılandırma dosyası: " + configYolu);
        System.out.println(
            "Sistem hazır. Komutları görmek için 'yardim', çıkmak için 'cikis' yazın.\n"
        );

        // İşimiz bittiğinde (cikis komutu girildiğinde) scannerın kapatılması sağlanır
        try (Scanner scanner = new Scanner(System.in)) {
            this.calisiyor = true; // Çalışma durumunu belirtiyoruz

            while (calisiyor) {
                System.out.print("ev-beyin-> ");

                if (!scanner.hasNextLine()) {
                    System.out.println(
                        "Girdi akışı sonlandı, sistem kapatılıyor"
                    );
                    break;
                    /* Bu kısımda kullanıcı cikis komutu girmediği zaman
                     * örneğin linux/macos terminalinde ctrl+D veya windows terminalinde ctrl+Z+Enter girilseydi veya intelijdeki durdurma butonuna basılması
                     * gibi durumlarda (kısaca cikis girilmesi hariç tüm kapatma girişimleri) uygulamanın çökmemesi için eklendi. Eğer cikis komutu girilmeden kapanma gerçekleşirse durum scannera bildirilip kapatılıyor
                     * eğer bunu yazmasaydık scanner.nextLine() okuyacak bir satır bulamaz ve NoSuchElementException hatasını fırlatıp uygulamayı patlatırdı
                     */
                }

                String girdi = scanner.nextLine().trim();
                if (girdi.isEmpty()) {
                    continue; // Girdi boşsa While'ın başına dönülür
                }

                try {
                    komutuCalistir(girdi); // Girdi girildikten sonra doğruluğunu kontrol etmek için try-catch içine alıyoruz
                } catch (
                    CihazBulunamadi
                    | BaglantiHatasi
                    | CihazTakilmasi
                    | GecersizDeger e
                ) {
                    System.err.println("Sistem Uyarısı " + e.getMessage()); // Özel oluşturduğumuz hatalardan biriyle karşılaşırsak buraya
                } catch (Exception e) {
                    System.err.println(
                        "Beklenmeyen Hata İşlem tamamlanamadı: " +
                            e.getMessage()
                    );
                    // TODO Başka bir hata durumunda buraya eklenecek
                }
            }
        }
    }

    private void komutuCalistir(String girdi)
        throws CihazBulunamadi, BaglantiHatasi, CihazTakilmasi, GecersizDeger
    {
        String komut = girdi.toLowerCase(Locale.ROOT); // Caps Lock açık olması durumuna karşı komutun tüm harflerini küçültüyoruz

        switch (komut) {
            // Bu kısımda switch-case ile komutun ne yapacağına karar veriyoruz
            case "yardim", "help" -> komutlariYazdir();
            case "durum", "status" -> durumGoster();
            case "config" -> System.out.println(
                "Aktif yapılandırma dosyası: " + configYolu
            );
            case "cikis", "exit", "quit" -> {
                System.out.println("Sistem güvenli şekilde kapatılıyor");
                this.calisiyor = false; // cikis komutundan sonra calisiyor durumunu false yapıp kapatıyoruz
            }
            default -> throw new GecersizDeger(
                "Tanımsız komut: '" +
                    girdi +
                    "'. Kullanılabilir komutlar için 'yardim' yazın."
            );
        }
    }

    private void komutlariYazdir() {
        System.out.println(
            """
            Kullanılabilir Komutlar:
              durum     Sistemin genel çalışma durumunu gösterir
              config    Yüklü yapılandırma dosyasının yolunu gösterir
              yardim    Bu komut listesini ekrana yazdırır
              cikis     Uygulamayı sonlandırır
            """
        );
        /*
         * Uygulama içi etkileşimli konsol komutlarını listeler.
         * Main.printHelp() metodundan farklı olarak yalnızca uygulama çalışırken
         * kullanılabilecek komutları kapsar.
         * İleride eklenecek komutlar: fatura durumu, eşya yaşları, en çok enerji tüketen cihazlar...
         */
    }

    private void durumGoster() {
        System.out.println(
            """
                Sistem Durumu
            Durum        : Çevrimiçi (Aktif)
            Yapılandırma : %s
            Bağlı Cihaz  : 0 (Henüz cihaz eklenmedi)
            """.formatted(configYolu)
        );
    }
}
