# EvBeyin - Akıllı Ev Yönetim Sistemi

## YouTube & GitHub
- https://youtu.be/PZ3_Q2cAJ88
- https://github.com/asandikci/EvBeyin

## Geliştirme

### Komutlar

Çalıştırmak için

```maven
mvn compile exec:java -Dexec.mainClass="com.evbeyin.uygulama.Main"
```

Argüman ile çalıştırma

```maven
mvn compile exec:java -Dexec.mainClass="com.evbeyin.uygulama.Main" -Dexec.args="--yardim"
```

Kod formatını kontrol et

```maven
mvn spotless:check
```

Kodu formatla

```maven
mvn spotless:apply
```

### Veritabanı

Cihaz verileri `--config` ile belirtilen `.json` veya `.xml` dosyasında saklanır. Varsayılan dosya `veritabani/veritabani.json` yoludur. Kullanıcı kayıtları `veritabani/kullanicilar.json` dosyasında tutulur. Kayıtlar açılışta yüklenir, ekleme/silme/kontrol/sıfırlama sonrası otomatik kaydedilir.

Uygulama açılışta 13 maddelik numaralı ana menüyü gösterir; menü numarası veya komut adı yazılabilir.

Konsol komutları: `yardim`, `durum`, `config`, `cihazekle`, `cihazsil`, `cihazkontrol`, `cihazsifirla`, `enerji`, `rapor`, `sirala`, `kategoriler`, `loglar`, `cikis`.

Örnek veri dosyaları `ornek-veriler/` klasöründedir; `veritabani/` klasörü `.gitignore` kapsamındadır.

### Yazım Biçimi

- Yorumlar JavaDoc formatına göre yazılacaktır.
- Kodlar Eclipse'in Java formatına göre yazılacaktır.
