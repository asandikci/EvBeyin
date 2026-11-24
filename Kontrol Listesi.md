# BMT-209 OOP Projesi - Kontrol Listesi

> Bu liste, **BMT-209 Nesne Yönelimli Programlama Dersi Projesi Minimum Gereksinimler, Puanlama ve Raporlama Kuralları (2026-2027 Güz)** belgesindeki zorunlu gereksinimlere göre hazırlanmıştır. Her maddeyi, kodda veya teslim dosyalarında gerçekten doğruladıktan sonra işaretleyin.
>
> **Proje:** ______________________________  
> **Grup üyeleri:** ______________________________  
> **Son kontrol tarihi:** ____ / ____ / ______

## 1. Sınıf organizasyonu, paketler ve kod standartları

### Sınıflar ve türleri
- [ ] Projede en az **12 farklı Java sınıfı / interface'i** bulunuyor.
- [ ] `main` metodunu içeren ve projeyi başlatan bir ana sınıf var.
- [ ] En az 2 abstract sınıf var.
- [ ] En az 4 alt sınıf var.
- [ ] Alt sınıflar en az 2 farklı kalıtım hiyerarşisine dağıtılmış.
- [ ] Kalıtım hiyerarşilerinden en az biri 3 seviyeli.
- [ ] En az 2 interface var.
- [ ] En az 2 yardımcı / utility sınıfı var.
- [ ] En az 2 özel (custom) Exception sınıfı var.
- [ ] En az 1 generic sınıf var.
- [ ] En az 1 Singleton sınıf var.
- [ ] Sınıfların birden fazla gereksinimi karşılayabildiği dikkate alınarak sınıf türleri ve sayıları kontrol edildi.

### Paket yapısı ve erişim düzenleyiciler
- [ ] Sınıflar anlamlı biçimde en az 4 pakete ayrılmış (ör. `model`, `service`, `util`, `exception`, `app`).
- [ ] Ana sınıf kendi paketinde bulunuyor (ör. `app`).
- [ ] Başka paketteki sınıflar gerektiğinde `import` ile kullanılıyor.
- [ ] `private` erişim düzeyi alanlarda kullanılıyor.
- [ ] `public` erişim düzeyi dışarıya açılan sınıf, yapıcı ve metotlarda kullanılıyor.
- [ ] `protected` erişim düzeyi, üst sınıftan alt sınıflara açılan en az bir metotta anlamlı biçimde kullanılıyor.
- [ ] Paket içi (default) erişim, yalnızca aynı paketten erişilmesi gereken en az bir sınıf veya metotta anlamlı biçimde kullanılıyor.
- [ ] Raporda `protected` seçiminin gerekçesi açıklanıyor.
- [ ] Raporda paket içi erişimin gerekçesi açıklanıyor.

### Kod düzeni
- [ ] Her sınıf (iç sınıflar hariç) ayrı bir `.java` dosyasında tanımlanmış.
- [ ] Sınıf adları PascalCase biçiminde.
- [ ] Değişken ve metot adları camelCase biçiminde.
- [ ] Sabitler BÜYÜK_HARF biçiminde adlandırılmış.
- [ ] Tüm sınıf ve metotlarda açıklayıcı yorum satırları bulunuyor.
- [ ] Proje hatasız derleniyor.
- [ ] Proje çalıştırıldığında beklenen şekilde açılıyor.
- [ ] `README.txt` içinde programın nasıl çalıştırılacağı açıklanıyor.

## 2. Değişken tipleri, operatörler, String ve klavye girdisi

### Veri tipleri
- [ ] `byte` kullanılmış.
- [ ] `short` kullanılmış.
- [ ] `int` kullanılmış.
- [ ] `long` kullanılmış.
- [ ] `float` kullanılmış.
- [ ] `double` kullanılmış.
- [ ] `char` kullanılmış.
- [ ] `boolean` kullanılmış.
- [ ] En az 3 farklı wrapper sınıfı kullanılmış (`Integer`, `Double`, `Long`, `Float`, `Boolean`, `Character`, `Short`, `Byte`).

### Operatörler ve String
- [ ] `+` operatörü anlamlı şekilde kullanılmış.
- [ ] `-` operatörü anlamlı şekilde kullanılmış.
- [ ] `*` operatörü anlamlı şekilde kullanılmış.
- [ ] `/` operatörü anlamlı şekilde kullanılmış.
- [ ] `%` operatörü anlamlı şekilde kullanılmış.
- [ ] Mantıksal / karşılaştırma operatörlerinden en az 4 farklı tür kullanılmış (`&&`, `||`, `!`, `<`, `>`, `<=`, `>=`, `==`, `!=`).
- [ ] En az 7 farklı `String` metodu anlamlı şekilde kullanılmış.
- [ ] String karşılaştırmalarında `==` yerine `equals()` veya `equalsIgnoreCase()` kullanılmış.
- [ ] En az bir implicit (örtük) tip dönüşümü yapılmış.
- [ ] En az bir explicit (açık) tip dönüşümü yapılmış.

### Klavye girdisi
- [ ] Kullanıcı girdileri `Scanner` ile okunuyor.
- [ ] Sayı beklenen yerde harf girilmesi gibi hatalı girişler programı sonlandırmıyor.
- [ ] Hatalı girişte kullanıcı uyarılıyor ve yeniden giriş isteniyor.

## 3. Metotlar, kontrol ifadeleri, döngüler ve diziler

- [ ] Program parametre alan ve değer döndüren metotlara bölünmüş.
- [ ] Tekrarlanan kod blokları uygun metotlara ayrılmış.
- [ ] `for` döngüsü kullanılmış.
- [ ] `while` döngüsü kullanılmış.
- [ ] `do-while` döngüsü kullanılmış.
- [ ] `for-each` döngüsü kullanılmış.
- [ ] `break` anlamlı şekilde kullanılmış.
- [ ] `continue` anlamlı şekilde kullanılmış.
- [ ] `if-else` zinciri kullanılmış.
- [ ] En az 4 `case` içeren `switch-case` kullanılmış.
- [ ] Koşullu işleç (`?:`) kullanılmış.
- [ ] En az bir tek boyutlu dizi tanımlanmış ve döngüyle dolaşılmış.
- [ ] En az bir çok boyutlu dizi tanımlanmış ve döngüyle dolaşılmış.

## 4. Sınıflar, nesneler, kapsülleme ve yapıcılar

- [ ] `static final` sabitler hariç tüm sınıf alanları `private`.
- [ ] Her model (varlık) sınıfında en az 4 alan bulunuyor.
- [ ] Her alan için getter metodu tanımlanmış.
- [ ] Her alan için setter metodu tanımlanmış.
- [ ] Setter bulunmayan `final` alan veya benzeri gerekçeli istisnalar raporda açıklanmış.
- [ ] En az 2 farklı sınıfta constructor overloading yapılmış.
- [ ] Constructor overloading örneklerinde farklı parametre kombinasyonları kullanılmış.
- [ ] Bu sınıflardan en az birinde yapıcılar birbirini `this(...)` ile çağırıyor.
- [ ] En az 5 farklı setter içinde null kontrolü, aralık kontrolü ve kurala aykırı durumda custom Exception fırlatma gereksinimleri karşılanmış.
- [ ] Tüm model sınıflarında `toString()` override edilmiş.
- [ ] En az bir sınıfta `equals()` ve `hashCode()` birlikte override edilmiş.
- [ ] `equals()` / `hashCode()` override edilen sınıfın nesneleri bir `HashSet` içinde veya `HashMap` anahtarı olarak kullanılmış.

## 5. static, final, Singleton ve kapsam

- [ ] En az 2 sınıfta `static` alan bulunuyor.
- [ ] En az 2 `static` metot bulunuyor.
- [ ] En az bir `static` blok kullanılmış.
- [ ] En az 2 `final` alan tanımlanmış.
- [ ] En az 2 `static final` sabit tanımlanmış.
- [ ] En az bir `final` metot veya `final` sınıf kullanılmış.
- [ ] Neden `final` seçildiği raporda açıklanmış.
- [ ] En az bir Singleton sınıf var.
- [ ] Singleton sınıfın yapıcısı `private`.
- [ ] Singleton sınıfın `static getInstance()` metodu var.
- [ ] Yerel değişken ile alan aynı adı taşıdığında alana `this` ile erişilmiş.

## 6. Kalıtım, soyutlama, interface ve çok biçimlilik

### Kalıtım hiyerarşileri
- [ ] En az 2 farklı kalıtım zinciri tanımlanmış.
- [ ] Zincirlerden en az biri 3 seviyeli.
- [ ] Alt sınıf yapıcılarında üst sınıf yapıcısı `super(...)` ile çağrılıyor.
- [ ] Override edilen en az bir metot, üst sınıf davranışını `super.metotAdi()` ile çağırıp genişletiyor.

### Abstract sınıflar
- [ ] En az 2 abstract sınıf tanımlanmış.
- [ ] Her abstract sınıfta en az 2 abstract metot bulunuyor.
- [ ] Her abstract sınıfta en az 2 somut (concrete) metot bulunuyor.

### Interface kullanımı
- [ ] En az 2 interface tanımlanmış.
- [ ] Her interface'te en az 3 metot tanımlanmış.
- [ ] En az bir sınıf hem bir sınıftan kalıtım alıyor hem de en az bir interface'i implemente ediyor.
- [ ] En az bir sınıf birden fazla interface'i implemente ediyor.
- [ ] Interface türünden referanslar kullanılmış (ör. `Odenebilir o = new KrediKarti();`).

### Çok biçimlilik ve iç sınıflar
- [ ] En az 5 farklı metot override edilmiş.
- [ ] Override edilen metotlarda `@Override` kullanılmış.
- [ ] En az 3 farklı metot overload edilmiş.
- [ ] Üst sınıf referansı ile alt sınıf nesnesi oluşturularak dinamik bağlama gösterilmiş.
- [ ] Farklı alt sınıfların nesneleri tek bir üst sınıf veya interface türündeki koleksiyonda tutuluyor.
- [ ] Aynı metot çağrısının farklı nesnelerde farklı davranması gösterilmiş.
- [ ] En az bir yerde `instanceof` ile tür denetimi yapılmış.
- [ ] `instanceof` sonrasında güvenli downcasting uygulanmış.
- [ ] En az bir inner class, local class veya anonymous class kullanılmış.

## 7. Collections Framework

- [ ] Aşağıdaki türlerden en az 3 tanesi kullanılmış: `ArrayList`, `LinkedList`, `HashMap`, `TreeMap`, `HashSet`, `TreeSet`.
- [ ] `List`, `Map` veya `Set` arayüzlerinden en az biri referans tipi olarak kullanılmış.
- [ ] Koleksiyonda ekleme işlemi (`add` / `put`) örneği var.
- [ ] Koleksiyonda silme işlemi (`remove`) örneği var.
- [ ] Koleksiyonda güncelleme işlemi (`set` / `replace`) örneği var.
- [ ] Koleksiyonda arama işlemi (`contains`, `get`, `indexOf` vb.) örneği var.
- [ ] Koleksiyonda sıralama işlemi (`Collections.sort`, `sort`) örneği var.
- [ ] En az bir iç içe koleksiyon kullanılmış (ör. `Map<String, List<Siparis>>`).
- [ ] Bir `Map`, `keySet()`, `values()` veya `entrySet()` ile dolaşılmış.

## 8. Generics, Comparable ve Comparator

### Generics
- [ ] En az bir generic sınıf tanımlanmış.
- [ ] En az bir generic tanımda sınırlı tür parametresi kullanılmış (ör. `<T extends Arac>`).
- [ ] En az 2 generic metot yazılmış.
- [ ] Wildcard kullanımlarından en az biri uygulanmış: `List<?>`, `List<? extends Number>` veya `List<? super Integer>`.

### Comparable ve Comparator
- [ ] En az bir model sınıfı `Comparable<T>` arayüzünü implemente ediyor.
- [ ] Bu sınıfta doğal sıralama `compareTo()` ile tanımlanmış.
- [ ] Doğal sıralama `Collections.sort`, `TreeSet` veya `TreeMap` ile kullanılmış.
- [ ] Farklı sıralama ölçütleri için en az 2 `Comparator<T>` yazılmış.
- [ ] Kullanıcı sıralama ölçütünü menüden seçebiliyor.

## 9. Exception yönetimi

- [ ] Projede en az 5 `try-catch` bloğu bulunuyor.
- [ ] En az 3 farklı exception türü yakalanıyor.
- [ ] En az 2 custom Exception sınıfı tanımlanmış.
- [ ] Custom Exception sınıflarından en az biri `Exception` sınıfından türeyen checked exception.
- [ ] Custom Exception sınıflarından en az biri `RuntimeException` sınıfından türeyen unchecked exception.
- [ ] Custom Exception sınıfları anlamlı yerlerde fırlatılıyor.
- [ ] En az bir metot `throws` ile exception'ı çağıran tarafa iletiyor.
- [ ] En az bir yerde `finally` bloğu kullanılmış.
- [ ] Dosya işlemlerinde en az bir yerde try-with-resources kullanılmış.
- [ ] En az 2 yerde çoklu `catch` yapısı kullanılmış.
- [ ] Çoklu `catch` yapılarında özel exception önce, genel exception sonra yakalanıyor.

## 10. Thread'ler (eş zamanlı çalışma)

- [ ] Ana akıştan ayrı bir thread'de çalışan en az bir iş var.
- [ ] `Thread` sınıfı kalıtılarak en az bir thread oluşturulmuş.
- [ ] `Runnable` arayüzü implemente edilerek en az bir thread oluşturulmuş.
- [ ] Birden fazla thread'in aynı veriye eriştiği senaryo bulunuyor.
- [ ] Ortak veriye erişimde veri tutarlılığı `synchronized` ile sağlanmış.
- [ ] Raporda `synchronized` kullanılmasaydı oluşabilecek race condition açıklanmış.
- [ ] Thread'lerin bitmesi `join()` ile bekleniyor.
- [ ] `sleep()` kullanılan yerlerde `InterruptedException` yönetiliyor.

## 11. Tarih / saat ve dosya işlemleri

### Tarih / saat
- [ ] Aşağıdaki sınıflardan en az 2 tanesi kullanılmış: `Date`, `SimpleDateFormat`, `Calendar`, `LocalDate`, `LocalDateTime`, `DateTimeFormatter`.
- [ ] Tarih biçimlendirme (formatlama) işlemi yapılmış.
- [ ] Tarih karşılaştırma işlemi yapılmış (`isBefore`, `isAfter`, `compareTo` vb.).
- [ ] Tarih üzerinde gün ekleme veya çıkarma işlemi yapılmış.

### Dosya işlemleri
- [ ] Aşağıdaki yapılardan en az 2 tanesi anlamlı senaryoda kullanılmış: `Scanner(File)`, `BufferedReader` + `FileReader`, `FileWriter` + `BufferedWriter`.
- [ ] Program açılırken kayıtlar dosyadan okunuyor.
- [ ] Yapılan değişiklikler dosyaya yazılıyor.
- [ ] Dosya okuma döngülerinde `hasNext`, `hasNextLine`, `hasNextInt`, `hasNextDouble` gibi kontrollerle `NoSuchElementException` önleniyor.
- [ ] Dosya yolları göreli (relative) tanımlanmış.
- [ ] Platform bağımsız yol oluşturmak için `File.separator` veya `System.getProperty("file.separator")` kullanılmış.

## 12. Konsol menülü arayüz

- [ ] En az 8 maddeli bir ana menü var.
- [ ] Menü seçimleri bir döngü içinde alınıyor.
- [ ] Her menü seçimi ilgili bir metodu veya sınıf işlevini tetikliyor.
- [ ] Hatalı menü girişlerinde kullanıcı uyarılıyor.
- [ ] Çıkış seçeneği döngüyü sonlandırıyor.

## 13. İsteğe bağlı bonus teknolojiler

> Bu bölüm zorunlu değildir. Yönergeye göre bonuslar, minimum gereksinimler yeterli düzeyde karşılandıktan sonra değerlendirilir; minimum gereksinimlerin yerine geçmez.

- [ ] Basit Swing arayüzü kullanılmış.
- [ ] JavaFX ile basit GUI geliştirilmiş.
- [ ] JSON veya XML okuma-yazma kullanılmış.
- [ ] Basit socket programlama (istemci / sunucu) kullanılmış.
- [ ] Anlamlı bir yerde `enum` kullanılmış.
- [ ] Lambda ifadeleri kullanılmış.
- [ ] Stream API kullanılmış.
- [ ] `ExecutorService` ile thread havuzu kullanılmış.
- [ ] JUnit ile birim testleri yazılmış.
- [ ] Git / GitHub ile sürüm kontrolü yapılmış ve düzenli commit geçmişi tutulmuş.
- [ ] Renkli konsol çıktıları eklenmiş.
- [ ] JDBC ile veritabanı kullanılmış.

## 14. Grup çalışması ve görev dağılımı

- [ ] Grup 2 kişiden oluşuyor.
- [ ] İki grup üyesi aynı şubede.
- [ ] Proje bilgi formu / grup bildirimi yönergedeki usule uygun yapılmış.
- [ ] Her öğrencinin sorumlu olduğu sınıflar ve/veya paketler belirlenmiş.
- [ ] Her öğrencinin gerçekleştireceği işlevler belirlenmiş.
- [ ] Her öğrencinin üstlendiği alt bileşenler belirlenmiş.
- [ ] İş yükü iki öğrenci arasında olabildiğince dengeli dağıtılmış.
- [ ] Rapora açık ve net bir Görev Dağılımı Tablosu eklenmiş.
- [ ] Görev dağılımı "her şeyi birlikte yaptık" gibi belirsiz ifadeler içermiyor.
- [ ] Her iki öğrenci de projedeki kodu açıklayabilecek durumda.
- [ ] Her iki öğrenci de kendi sorumluluk alanını sunabilecek durumda.

## 15. Proje raporu

### Teslim biçimi
- [ ] Rapor PDF formatında.
- [ ] Dosya adı `BMT209_Proje_Raporu_<OgrenciNo1>_<OgrenciNo2>.pdf` biçiminde.
- [ ] Yazı tipi Times New Roman veya Calibri.
- [ ] Yazı boyutu 11 veya 12 punto.
- [ ] Sayfa numaraları sayfanın alt kısmında.

### Rapor bölümleri
- [ ] Kapak sayfasında üniversite logosu, fakülte ve bölüm adı bulunuyor.
- [ ] Kapak sayfasında ders adı ve proje adı bulunuyor.
- [ ] Kapak sayfasında öğrencilerin ad-soyadları, numaraları ve şubeleri bulunuyor.
- [ ] Kapak sayfasında dönem, yıl ve tarih bulunuyor.
- [ ] İçindekiler ve sayfa numaraları eklenmiş.
- [ ] Giriş bölümünde problem tanımı var.
- [ ] Giriş bölümünde projenin amacı var.
- [ ] Giriş bölümünde kapsam ve kısıtlar açıklanmış.
- [ ] Giriş bölümünde hedef kullanıcı veya senaryo kısaca açıklanmış.
- [ ] Sistem analizi ve tasarımı bölümünde genel sistem açıklaması var.
- [ ] Kullanım senaryoları kısa metinlerle açıklanmış.
- [ ] UML sınıf diyagramı eklenmiş; kalıtım, interface ve paket ilişkileri gösterilmiş.
- [ ] Paket yapısı açıklanmış.
- [ ] Kullanılan teknolojiler belirtilmiş (Java sürümü, IDE, ek kütüphaneler).
- [ ] Paket ve sınıf yapısı metinle açıklanmış.
- [ ] Her ana modülün amacı açıklanmış.
- [ ] Her ana modülün temel metotları kısaca açıklanmış.
- [ ] Önemli kod parçaları eklenmiş ve açıklanmış.
- [ ] Thread kullanılan senaryo açıklanmış.
- [ ] `synchronized` kullanımının gerekçesi açıklanmış.
- [ ] Menü, konsol ve varsa GUI ekran görüntüleri eklenmiş.
- [ ] Gereksinim Karşılama Tablosu eklenmiş.
- [ ] Gereksinim tablosunda her bölüm için gereksinim ve bunu karşılayan sınıf/metot belirtilmiş.
- [ ] Görev Dağılımı Tablosu eklenmiş.
- [ ] Test senaryoları, girdiler ve beklenen çıktılar belirtilmiş.
- [ ] Hata durumlarında sistemin davranışı açıklanmış.
- [ ] Test ekran görüntüleri eklenmiş.
- [ ] Karşılaşılan sorunlar ve çözümleri açıklanmış.
- [ ] Sonuç bölümünde projenin genel değerlendirmesi yapılmış.
- [ ] Hedeflere ulaşılıp ulaşılmadığı belirtilmiş.
- [ ] Gelecekte geliştirilebilecek noktalar belirtilmiş.
- [ ] Kullanılan kitaplar, web kaynakları ve dokümantasyonlar kaynakçada verilmiş.
- [ ] Kaynakçada tutarlı bir kaynak gösterim biçimi kullanılmış (önerilen: IEEE).
- [ ] Varsa UML diyagramlarının tam hâlleri ve uzun kod blokları eklerde verilmiş.
- [ ] Rapor yalnızca ekran görüntülerinden oluşmuyor; açıklayıcı metin içeriyor.
- [ ] Kod bloklarında sabit genişlikli font kullanılmış (ör. Consolas veya Courier New).

## 16. Sunum

- [ ] Sunum PDF veya PPTX formatında hazırlanmış.
- [ ] Slaytlarda proje adı ve grup üyeleri bulunuyor.
- [ ] Projenin amacı ve kapsamı anlatılıyor.
- [ ] Sınıf diyagramı ve paket yapısı gösteriliyor.
- [ ] Gereksinimlerin karşılandığı önemli kod parçaları gösteriliyor.
- [ ] Program canlı olarak çalıştırılıyor.
- [ ] Görev dağılımı açıklanıyor.
- [ ] Karşılaşılan zorluklar, sonuç ve öneriler anlatılıyor.
- [ ] Her iki grup üyesi de sunumda bulunuyor.
- [ ] Her iki grup üyesi kendi sorumluluk alanını sunuyor.
- [ ] Her iki grup üyesi kendi bölümüyle ilgili soruları yanıtlayabiliyor.

## 17. Son teslim paketi

- [ ] Proje tek bir `.zip` dosyası hâline getirilmiş.
- [ ] ZIP dosya adı `BMT209_Proje_<OgrenciNo1>_<OgrenciNo2>.zip` biçiminde.
- [ ] Arşivde kaynak kodları (`src` klasörü) bulunuyor.
- [ ] Arşivde derlenmiş `.class` dosyaları bulunmuyor.
- [ ] Programın çalışması için gereken veri dosyaları arşivde bulunuyor.
- [ ] `README.txt` arşivde bulunuyor.
- [ ] README içinde derleme ve çalıştırma adımları açıklanmış.
- [ ] README içinde kullanılan Java sürümü belirtilmiş.
- [ ] Proje raporu PDF olarak arşivde bulunuyor.
- [ ] Sunum PDF veya PPTX olarak arşivde bulunuyor.
- [ ] Menüden başlayarak programın çalıştırıldığını gösteren tanıtım videosu arşivde bulunuyor.
- [ ] Tanıtım videosu en fazla 5 dakika.
- [ ] ZIP dosyası açılarak içeriği ve dosyaların çalışırlığı kontrol edilmiş.
- [ ] Google Classroom teslimi için gruptan yalnızca bir öğrenci yükleme yapacak.
- [ ] Teslim tarihi ve saati Google Classroom duyurusundan kontrol edilmiş.

## 18. Son doğrulama

- [ ] Proje temiz bir ortamda yeniden derlendi.
- [ ] Program baştan sona çalıştırıldı.
- [ ] Ana menüdeki bütün seçenekler denendi.
- [ ] Hatalı kullanıcı girdileri denendi.
- [ ] Dosyadan kayıt okuma ve dosyaya kayıt yazma denendi.
- [ ] Koleksiyon ekleme, silme, güncelleme, arama ve sıralama işlemleri denendi.
- [ ] Comparable ve iki Comparator üzerinden sıralama denendi.
- [ ] Custom checked ve unchecked Exception senaryoları denendi.
- [ ] Thread'lerin doğru başlayıp sonlandığı ve ortak verinin tutarlı kaldığı kontrol edildi.
- [ ] Uygulama kapatılıp yeniden açılarak kalıcı veriler doğrulandı.
- [ ] Rapordaki Gereksinim Karşılama Tablosu gerçek kodla karşılaştırıldı.
- [ ] Her gereksinimin sunumda gösterilebileceği sınıf/metot veya test örneği hazırlandı.

---

## Puan dağılımı - hızlı takip

| Bölüm | Puan | Kontrol |
|---|---:|:---:|
| 1. Sınıf organizasyonu, paketler, erişim ve kod düzeni | 8 | [ ] |
| 2. Değişken tipleri, operatörler, String ve klavye girdisi | 5 | [ ] |
| 3. Metotlar, kontrol ifadeleri, döngüler ve diziler | 6 | [ ] |
| 4. Sınıflar, kapsülleme, yapıcılar, `toString` / `equals` / `hashCode` | 10 | [ ] |
| 5. `static`, `final`, Singleton | 6 | [ ] |
| 6. Kalıtım, soyut sınıflar, interface, çok biçimlilik ve iç sınıflar | 20 | [ ] |
| 7. Collections Framework | 10 | [ ] |
| 8. Generics, Comparable ve Comparator | 10 | [ ] |
| 9. Exception yönetimi | 8 | [ ] |
| 10. Thread'ler | 7 | [ ] |
| 11. Tarih / saat ve dosya işlemleri | 6 | [ ] |
| 12. Konsol menülü arayüz | 4 | [ ] |
| **Toplam** | **100** | [ ] |

> **Hatırlatma:** Bonus teknolojiler için en fazla +20 puan verilebilir; ancak bunlar zorunlu gereksinimlerin yerine geçmez.
