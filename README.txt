EvBeyin - Akıllı Ev Yönetim Sistemi
===================================

Kullanılan Java sürümü: Java 21 (Maven: maven.compiler.release=21)

Derleme ve Çalıştırma
---------------------
Maven ile:
    mvn compile exec:java -Dexec.mainClass="com.evbeyin.uygulama.Main"

Argüman ile:
    mvn compile exec:java -Dexec.mainClass="com.evbeyin.uygulama.Main" -Dexec.args="--yardim"
    mvn compile exec:java -Dexec.mainClass="com.evbeyin.uygulama.Main" -Dexec.args="--config veritabani/veritabani.json"

Maven olmadan:
    find src/main/java -name "*.java" | xargs javac --release 21 -d out
    java -cp out com.evbeyin.uygulama.Main

Veri Dosyaları
--------------
Varsayılan veritabanı dosyası : veritabani/veritabani.json
Varsayılan kullanıcı dosyası  : veritabani/kullanicilar.json
XML config örneği             : --config veritabani/veritabani.xml
Çalışma çıktıları             : logs/, raporlar/
Örnek veriler                 : ornek-veriler/ klasöründedir; veritabani/
                                klasörüne kopyalanarak kullanılabilir.

Menü / Komutlar
---------------
 1) yardim         2) durum          3) config        4) cihazekle
 5) cihazsil       6) cihazkontrol   7) cihazsifirla  8) enerji
 9) rapor         10) sirala        11) kategoriler  12) loglar
13) cikis

Menü numarası veya komut adı yazılabilir.

Bonuslar
--------
Git/GitHub, Enum (KullaniciRol) ve JSON/XML veri saklama kullanılmıştır.

YouTube & GitHub
----------------------------------
https://youtu.be/PZ3_Q2cAJ88
https://github.com/asandikci/EvBeyin
