# EvBeyin - Akıllı Ev Yönetim Sistemi

## Geliştirme

### Komutlar

Çalıştırmak için

```maven
mvn compile exec:java -Dexec.mainClass="com.evbeyin.Main"
```

Argüman ile çalıştırma

```maven
mvn compile exec:java -Dexec.mainClass="com.evbeyin.Main" -Dexec.args="--yardim"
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

Konsol komutları: `yardim`, `durum`, `config`, `cihazekle`, `cihazsil`, `cihazkontrol`, `cihazsifirla`, `enerji`, `loglar`, `cikis`.

### Yazım Biçimi

- Yorumlar JavaDoc formatına göre yazılacaktır.
- Kodlar Eclipse'in Java formatına göre yazılacaktır.
