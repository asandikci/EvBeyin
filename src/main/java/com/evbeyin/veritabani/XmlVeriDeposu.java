package com.evbeyin.veritabani;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import com.evbeyin.istisna.GecersizDeger;

/**
 * Cihaz kayıtlarını XML dosyasında saklayan depo.
 */
public class XmlVeriDeposu implements VeriDeposu {

    @Override
    public List<CihazKaydi> oku(Path dosya) throws GecersizDeger {
        if (!Files.exists(dosya)) {
            return List.of();
        }
        String icerik;
        try {
            icerik = VeritabaniDosya.oku(dosya);
        } catch (IOException e) {
            throw new GecersizDeger("XML veritabanı okunamadı: " + e.getMessage(), e);
        }
        if (icerik.isBlank()) {
            return List.of();
        }

        try {
            Document belge = guvenliBelgeOlusturucu().parse(new InputSource(new StringReader(icerik)));
            Element kok = belge.getDocumentElement();
            if (kok == null || !"veritabani".equals(kok.getTagName())) {
                throw new GecersizDeger("XML kök elemanı 'veritabani' olmalıdır.");
            }
            String surum = kok.getAttribute("surum");
            if (!surum.isBlank() && !"1".equals(surum)) {
                throw new GecersizDeger("Desteklenmeyen XML veritabanı sürümü: " + surum);
            }
            List<CihazKaydi> kayitlar = new ArrayList<>();
            for (Element cihazElemani : cocukElemanlar(kok, "cihaz")) {
                String tur = cihazElemani.getAttribute("tur");
                String isim = cihazElemani.getAttribute("isim");
                if (tur.isBlank()) {
                    throw new GecersizDeger("XML cihaz kaydında 'tur' özelliği eksik.");
                }
                if (isim.isBlank()) {
                    throw new GecersizDeger("XML cihaz kaydında 'isim' özelliği eksik.");
                }
                Map<String, Object> ozellikler = new LinkedHashMap<>();
                for (Element cocuk : cocukElemanlar(cihazElemani, null)) {
                    if ("ozellik".equals(cocuk.getTagName())) {
                        String ad = cocuk.getAttribute("ad");
                        if (ad.isBlank()) {
                            throw new GecersizDeger("XML özelliğinde 'ad' eksik: " + isim);
                        }
                        ozellikler.put(ad, xmlDegerOku(cocuk.getAttribute("tur"), cocuk.getTextContent()));
                    } else if ("programlar".equals(cocuk.getTagName())) {
                        List<Object> programlar = new ArrayList<>();
                        for (Element programElemani : cocukElemanlar(cocuk, "program")) {
                            Map<String, Object> program = new LinkedHashMap<>();
                            program.put("id", programElemani.getAttribute("id"));
                            program.put("ad", programElemani.getAttribute("ad"));
                            program.put("zamanlama", programElemani.getAttribute("zamanlama"));
                            program.put("eylem", programElemani.getAttribute("eylem"));
                            program.put("aktif", Boolean.parseBoolean(programElemani.getAttribute("aktif")));
                            programlar.add(program);
                        }
                        ozellikler.put("programlar", programlar);
                    } else if ("kayitlar".equals(cocuk.getTagName())) {
                        List<Object> sensorKayitlari = new ArrayList<>();
                        for (Element kayitElemani : cocukElemanlar(cocuk, "kayit")) {
                            Map<String, Object> kayit = new LinkedHashMap<>();
                            kayit.put("aciklama", kayitElemani.getAttribute("aciklama"));
                            kayit.put("tetiklendi", Boolean.parseBoolean(kayitElemani.getAttribute("tetiklendi")));
                            kayit.put("zaman", kayitElemani.getAttribute("zaman"));
                            String siddetMetni = kayitElemani.getAttribute("siddet");
                            if (!siddetMetni.isBlank()) {
                                try {
                                    kayit.put("siddet", Long.parseLong(siddetMetni));
                                } catch (NumberFormatException e) {
                                    throw new GecersizDeger("Geçersiz XML şiddet değeri: " + siddetMetni, e);
                                }
                            }
                            sensorKayitlari.add(kayit);
                        }
                        ozellikler.put("kayitlar", sensorKayitlari);
                    } else {
                        throw new GecersizDeger("Bilinmeyen XML etiketi: " + cocuk.getTagName());
                    }
                }
                kayitlar.add(new CihazKaydi(tur, isim, ozellikler));
            }
            return kayitlar;
        } catch (ParserConfigurationException | SAXException | IOException e) {
            throw new GecersizDeger("XML veritabanı okunamadı: " + e.getMessage(), e);
        }
    }

    @Override
    public void yaz(Path dosya, List<CihazKaydi> kayitlar) throws GecersizDeger {
        try {
            Document belge = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            Element kok = belge.createElement("veritabani");
            kok.setAttribute("surum", "1");
            belge.appendChild(kok);

            for (CihazKaydi kayit : kayitlar) {
                Element cihaz = belge.createElement("cihaz");
                cihaz.setAttribute("tur", kayit.getTur());
                cihaz.setAttribute("isim", kayit.getIsim());
                for (Map.Entry<String, Object> giris : kayit.getOzellikler().entrySet()) {
                    if ("programlar".equals(giris.getKey())) {
                        cihaz.appendChild(programlarElemaniOlustur(belge, giris.getValue()));
                    } else if ("kayitlar".equals(giris.getKey())) {
                        cihaz.appendChild(kayitlarElemaniOlustur(belge, giris.getValue()));
                    } else {
                        cihaz.appendChild(ozellikElemaniOlustur(belge, giris.getKey(), giris.getValue()));
                    }
                }
                kok.appendChild(cihaz);
            }

            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
            StringWriter yazici = new StringWriter();
            transformer.transform(new DOMSource(belge), new StreamResult(yazici));

            VeritabaniDosya.atomikYaz(dosya, yazici.toString());
        } catch (ParserConfigurationException | TransformerException | IOException e) {
            throw new GecersizDeger("XML veritabanı yazılamadı: " + e.getMessage(), e);
        }
    }

    private DocumentBuilder guvenliBelgeOlusturucu() throws ParserConfigurationException {
        DocumentBuilderFactory fabrika = DocumentBuilderFactory.newInstance();
        fabrika.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        fabrika.setFeature("http://xml.org/sax/features/external-general-entities", false);
        fabrika.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        fabrika.setXIncludeAware(false);
        fabrika.setExpandEntityReferences(false);
        return fabrika.newDocumentBuilder();
    }

    private List<Element> cocukElemanlar(Element ebeveyn, String etiketAdi) {
        List<Element> elemanlar = new ArrayList<>();
        NodeList dugumler = ebeveyn.getChildNodes();
        for (int i = 0; i < dugumler.getLength(); i++) {
            Node dugum = dugumler.item(i);
            if (dugum.getNodeType() == Node.ELEMENT_NODE && dugum instanceof Element eleman
                    && (etiketAdi == null || etiketAdi.equals(eleman.getTagName()))) {
                elemanlar.add(eleman);
            }
        }
        return elemanlar;
    }

    private Object xmlDegerOku(String tip, String deger) throws GecersizDeger {
        switch (tip) {
            case "boolean" -> {
                if (!"true".equalsIgnoreCase(deger) && !"false".equalsIgnoreCase(deger)) {
                    throw new GecersizDeger("Geçersiz XML boolean değeri: " + deger);
                }
                return Boolean.parseBoolean(deger);
            }
            case "sayi" -> {
                try {
                    if (deger.contains(".") || deger.contains("e") || deger.contains("E")) {
                        return Double.parseDouble(deger);
                    }
                    return Long.parseLong(deger);
                } catch (NumberFormatException e) {
                    throw new GecersizDeger("Geçersiz XML sayı değeri: " + deger, e);
                }
            }
            case "metin" -> {
                return deger;
            }
            default -> throw new GecersizDeger("Bilinmeyen XML özellik türü: " + tip);
        }
    }

    private Element ozellikElemaniOlustur(Document belge, String ad, Object deger) throws GecersizDeger {
        Element eleman = belge.createElement("ozellik");
        eleman.setAttribute("ad", ad);
        if (deger == null) {
            eleman.setAttribute("tur", "metin");
            eleman.setTextContent("");
        } else if (deger instanceof Boolean) {
            eleman.setAttribute("tur", "boolean");
            eleman.setTextContent(deger.toString());
        } else if (deger instanceof Number) {
            eleman.setAttribute("tur", "sayi");
            eleman.setTextContent(deger.toString());
        } else if (deger instanceof String metin) {
            eleman.setAttribute("tur", "metin");
            eleman.setTextContent(metin);
        } else {
            throw new GecersizDeger("XML'de desteklenmeyen özellik türü: " + deger.getClass().getSimpleName());
        }
        return eleman;
    }

    private Element programlarElemaniOlustur(Document belge, Object deger) throws GecersizDeger {
        Element eleman = belge.createElement("programlar");
        if (deger == null) {
            return eleman;
        }
        if (!(deger instanceof List<?> liste)) {
            throw new GecersizDeger("Programlar alanı liste olmalıdır.");
        }
        for (Object oge : liste) {
            if (!(oge instanceof Map<?, ?> program)) {
                throw new GecersizDeger("Program kaydı nesne olmalıdır.");
            }
            Element programElemani = belge.createElement("program");
            programElemani.setAttribute("id", metinAl(program, "id"));
            programElemani.setAttribute("ad", metinAl(program, "ad"));
            programElemani.setAttribute("zamanlama", metinAl(program, "zamanlama"));
            programElemani.setAttribute("eylem", metinAl(program, "eylem"));
            programElemani.setAttribute("aktif", String.valueOf(booleanAl(program, "aktif", true)));
            eleman.appendChild(programElemani);
        }
        return eleman;
    }

    private Element kayitlarElemaniOlustur(Document belge, Object deger) throws GecersizDeger {
        Element eleman = belge.createElement("kayitlar");
        if (deger == null) {
            return eleman;
        }
        if (!(deger instanceof List<?> liste)) {
            throw new GecersizDeger("Sensör kayıtları alanı liste olmalıdır.");
        }
        for (Object oge : liste) {
            if (!(oge instanceof Map<?, ?> kayit)) {
                throw new GecersizDeger("Sensör kaydı nesne olmalıdır.");
            }
            Element kayitElemani = belge.createElement("kayit");
            kayitElemani.setAttribute("aciklama", metinAl(kayit, "aciklama"));
            kayitElemani.setAttribute("tetiklendi", String.valueOf(booleanAl(kayit, "tetiklendi", false)));
            kayitElemani.setAttribute("zaman", metinAl(kayit, "zaman"));
            kayitElemani.setAttribute("siddet", metinAl(kayit, "siddet"));
            eleman.appendChild(kayitElemani);
        }
        return eleman;
    }

    private String metinAl(Map<?, ?> harita, String anahtar) {
        Object deger = harita.get(anahtar);
        return deger == null ? "" : String.valueOf(deger);
    }

    private boolean booleanAl(Map<?, ?> harita, String anahtar, boolean varsayilan) {
        Object deger = harita.get(anahtar);
        if (deger instanceof Boolean sonuc) {
            return sonuc;
        }
        if (deger instanceof String metin) {
            return Boolean.parseBoolean(metin);
        }
        return varsayilan;
    }
}
