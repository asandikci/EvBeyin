package com.evbeyin;

import com.evbeyin.uygulama.Application;

public class Main {
    public static void main(String[] args) {
        for (String arg : args) {
            switch (arg) {
                case "--help", "-h" -> {
                    printHelp();
                    return;
                }
                default -> System.out.println("Uyarı: Bilinmeyen argüman yoksayıldı -> " + arg);//rastgele bir argüman girilmesine karşın
            }
        }

        Application app = new Application();
        app.run();
    }

    private static void printHelp() {
        System.out.println("""
                Kullanım: ev-beyin [SEÇENEKLER]
                
                Seçenekler:
                  --help, -h     Bu yardım mesajını gösterir ve çıkar
                """);//buraya yeni argüman girildikçe ekleme olacak
    }
}