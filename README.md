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

### Yazım Biçimi
- Yorumlar JavaDoc formatına göre yazılacaktır.
- Kodlar Eclipse'in Java formatına göre yazılacaktır.
