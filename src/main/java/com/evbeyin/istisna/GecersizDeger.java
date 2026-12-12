package com.evbeyin.istisna;
//hatalı argümanlar geçersiz dosya yolu(.txt .pdf vb) ve hatalı değerler gibi (yanlış yıl negatif değer vb) şeyler için
public class GecersizDeger extends Exception{
    public GecersizDeger(String mesaj){
        super(mesaj);// java açısından bir problem oluşturmayan ama uygulamanın mantığına aykırı şeyler buraya gelir
        //mesela bir cihazın yaşının -5 olması kod için problem değilken bir cihazın yaşının -5 olması mümkün değildir.
        //veya config uzantısının .txt olması kodun çalışmasına engel değildir ama biz.json olmasını istiyoruz gibi gibi
    }
    public GecersizDeger(String mesaj,Throwable sebep){
        super(mesaj,sebep);//sebep nesnesi bize hatanın neden kaynaklandığını verir.
        //javanın standart hata mesajları geldiğinde (mesela NumberFormatException) buraya gelir
    }

}