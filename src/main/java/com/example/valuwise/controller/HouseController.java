package com.example.valuwise.controller;

import com.example.valuwise.model.House;
import com.example.valuwise.util.SehirVerileri;
import com.example.valuwise.service.pricing.HousePricingEngine;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import javafx.stage.FileChooser;
import java.io.File;

public class HouseController {
    @FXML private ComboBox<String> searchHistoryComboBox;
    private java.util.List<SearchRecord> historyList = new java.util.ArrayList<>();
    private java.util.List<String> pdfEvKayitlariListesi = new java.util.ArrayList<>();
    private int hesaplananEvSayaci = 0;
    @FXML private TextField houseAreaField, houseFloorField;
    @FXML private ComboBox<String> houseBathroomsComboBox;
    @FXML private ComboBox<String> houseAgeComboBox;
    @FXML private ComboBox<String> houseRoomsComboBox;
    @FXML private ComboBox<String> konutTipiComboBox;
    @FXML private CheckBox checkEsyali, checkDenizManzarasi, checkOtopark, checkAsansor, checkDeprem;
    @FXML private RadioButton radioKrediVar, radioKrediYok, radioBalkonVar, radioBalkonYok;
    @FXML private Label houseResultLabel;
    @FXML private Label errorLabel;

    @FXML private ComboBox<String> cityComboBox;
    @FXML private ComboBox<String> districtComboBox;
    @FXML private ComboBox<String> houseHeatingComboBox;

    @FXML
    public void initialize() {
        konutTipiComboBox.getItems().addAll("Seçiniz", "Daire", "Rezidans", "Müstakil Ev", "Villa", "Köy Evi", "Yazlık", "Yalı / Yalı Dairesi", "Prefabrik Ev", "Gecekondu");
        konutTipiComboBox.getSelectionModel().select(0);
        konutTipiComboBox.setOnAction(event -> {
            String secilenTip = konutTipiComboBox.getValue();

            // kat kavrami olmayan ev tipleri
            boolean katKilitlensinMi = secilenTip != null && (
                    secilenTip.equals("Müstakil Ev") ||
                            secilenTip.equals("Villa") ||
                            secilenTip.equals("Köy Evi") ||
                            secilenTip.equals("Yazlık") ||
                            secilenTip.equals("Prefabrik Ev") ||
                            secilenTip.equals("Gecekondu") ||
                            secilenTip.equals("Yalı / Yalı Dairesi")
            );

            if (katKilitlensinMi) {
                houseFloorField.setText("0"); // villa vb ise kat 0 olsun
                houseFloorField.setDisable(true); // kutuyu kilitle
                houseFloorField.setStyle("-fx-opacity: 0.6; -fx-background-color: #e0e0e0;");
            } else {
                houseFloorField.setDisable(false); // daire ise ac
                houseFloorField.setStyle(""); // once bir temizle
                if (houseFloorField.getText().equals("0")) {
                    houseFloorField.clear(); // eger icinde 0 kaldiysa temizle
                }

                // kutu bossa, bu kutuyu da otomatik olarak sari yap
                if (houseResultLabel.getStyle().contains("#d9a400") && houseFloorField.getText().trim().isEmpty()) {
                    houseFloorField.setStyle("-fx-border-color: #d9a400; -fx-border-width: 2px; -fx-border-radius: 3px;");
                }
            }
        });
        // ---------------------------------------------------------

        // banyo secenekleri
        houseBathroomsComboBox.getItems().addAll("Seçiniz", "Yok", "1", "2", "3", "4", "5", "6", "6 Üzeri");
        houseBathroomsComboBox.getSelectionModel().select(0);

        // bina yasi secenekleri
        houseAgeComboBox.getItems().addAll("Seçiniz", "0 (Oturuma Hazır)", "0 (Yapım Aşamasında)", "1-5 arası", "6-10 arası", "11-20 arası", "21-30 arası", "31-50 arası", "51 ve üzeri");
        houseAgeComboBox.getSelectionModel().select(0);

        houseRoomsComboBox.getItems().addAll("Seçiniz", "1+0", "1+1", "2+0", "2+1", "3+1", "3+2", "4+1", "4+2", "5+1", "5+2", "6+1", "6+2");
        houseRoomsComboBox.getSelectionModel().select(0);

        houseHeatingComboBox.getItems().addAll("Seçiniz", "Yok", "Kombi (Doğalgaz)", "Merkezi", "Soba", "Klima", "Elektrikli Isıtıcı");
        houseHeatingComboBox.getSelectionModel().select(0);

        // sehir hanesi
        cityComboBox.getItems().clear();
        cityComboBox.getItems().add("İl Seçiniz");
        cityComboBox.getItems().addAll(SehirVerileri.getIller());
        cityComboBox.getSelectionModel().select(0); // ilk acilista il seciniz secili gelsin

        // ilce hanesi
        districtComboBox.getItems().clear();
        districtComboBox.getItems().add("İlçe Seçiniz");
        districtComboBox.getSelectionModel().select(0);
        districtComboBox.setDisable(true);

        // sehir secildiginde
        cityComboBox.setOnAction(event -> {
            String secilenSehir = cityComboBox.getValue();
            // eger il seciniz disinda gercek bir sehir secildiyse
            if (secilenSehir != null && !secilenSehir.equals("İl Seçiniz")) {
                districtComboBox.getItems().clear();

                // ilce yazisini tekrar ekle
                districtComboBox.getItems().add("İlçe Seçiniz");

                // yeni ile gore ilceleri yukle
                districtComboBox.getItems().addAll(SehirVerileri.getIlceler(secilenSehir));

                // yazinin varsayilan olarak secili gelmesini sagla
                districtComboBox.getSelectionModel().select(0);

                districtComboBox.setDisable(false);
            } else {
                // eger tekrar il secinize donulurse ilceyi kilitle
                districtComboBox.getItems().clear();
                districtComboBox.getItems().add("İlçe Seçiniz");
                districtComboBox.getSelectionModel().select(0);
                districtComboBox.setDisable(true);
            }
        });

        // gecmis kutusundan secim yapilinca
        searchHistoryComboBox.setOnAction(event -> {
            String secilenYazi = searchHistoryComboBox.getValue();

            // eger bos uyari yazisina tiklanirsa veya secim temizlenirse hicbir sey yapma
            if (secilenYazi == null || secilenYazi.equals("Henüz arama yapılmadı")) {
                return;
            }

            int secilenIndex = searchHistoryComboBox.getSelectionModel().getSelectedIndex();
            // secilen index gecerliyse ekrana yukle
            if (secilenIndex >= 0 && secilenIndex < historyList.size()) {
                gecmisiEkranaYukle(historyList.get(secilenIndex));
            }
        });

        // ilk acilista bos satir yerine gosterilecek yazi
        searchHistoryComboBox.getItems().add("Henüz arama yapılmadı");

        // henuz arama yapilmadi secenegini tiklanamaz yapiyoruz
        searchHistoryComboBox.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setDisable(false);
                } else {
                    setText(item);
                    if (item.equals("Henüz arama yapılmadı")) {
                        setDisable(true);
                        setStyle("-fx-text-fill: #8c98a5; -fx-font-style: italic;");
                    } else {
                        setDisable(false);
                        setStyle("");
                    }
                }
            }
        });

        // ust metin secilen elemani gosterir bos ise varsayilan yazi kalir
        searchHistoryComboBox.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Arama Geçmişi");
                } else {
                    setText(item); // secilen eleman ne ise o dondurulur
                }
            }
        });
    }

    @FXML
    protected void onCalculateButtonClick() {
        errorLabel.setVisible(false); // her hesaplama basinda kirmizi hatayi gizle
        houseResultLabel.setStyle(""); // hesaplama basladiginda rengi maviye dondurur

        houseAreaField.setStyle(""); // onceki kirmizi cizgileri temizle
        if (!houseFloorField.isDisable()) { // eger kat kutusu kilitli degilse
            houseFloorField.setStyle(""); // onun da kirmizi cizgisini temizle
        }
        // kutulari varsayilan rengine dondurur
        konutTipiComboBox.setStyle("");
        cityComboBox.setStyle("");
        districtComboBox.setStyle("");
        houseHeatingComboBox.setStyle("");
        houseRoomsComboBox.setStyle("");
        houseBathroomsComboBox.setStyle("");
        houseAgeComboBox.setStyle("");
        radioKrediVar.setStyle("");
        radioKrediYok.setStyle("");
        radioBalkonVar.setStyle("");
        radioBalkonYok.setStyle("");

        try {
            // eksik veri girilen kutu varsa gosterir
            boolean bosKutuVar = false; // eksik kutulari tespit etmek icin degisken

            if (konutTipiComboBox.getValue() == null || konutTipiComboBox.getValue().equals("Seçiniz")) {
                konutTipiComboBox.setStyle("-fx-border-color: #d9a400; -fx-border-width: 2px; -fx-border-radius: 3px;");
                bosKutuVar = true;
            }
            if (cityComboBox.getValue() == null || cityComboBox.getValue().equals("İl Seçiniz")) {
                cityComboBox.setStyle("-fx-border-color: #d9a400; -fx-border-width: 2px; -fx-border-radius: 3px;");
                bosKutuVar = true;
            }
            if (districtComboBox.getValue() == null || districtComboBox.getValue().equals("İlçe Seçiniz")) {
                districtComboBox.setStyle("-fx-border-color: #d9a400; -fx-border-width: 2px; -fx-border-radius: 3px;");
                bosKutuVar = true;
            }
            if (houseHeatingComboBox.getValue() == null || houseHeatingComboBox.getValue().equals("Seçiniz")) {
                houseHeatingComboBox.setStyle("-fx-border-color: #d9a400; -fx-border-width: 2px; -fx-border-radius: 3px;");
                bosKutuVar = true;
            }
            if (houseRoomsComboBox.getValue() == null || houseRoomsComboBox.getValue().equals("Seçiniz")) {
                houseRoomsComboBox.setStyle("-fx-border-color: #d9a400; -fx-border-width: 2px; -fx-border-radius: 3px;");
                bosKutuVar = true;
            }
            if (houseBathroomsComboBox.getValue() == null || houseBathroomsComboBox.getValue().equals("Seçiniz")) {
                houseBathroomsComboBox.setStyle("-fx-border-color: #d9a400; -fx-border-width: 2px; -fx-border-radius: 3px;");
                bosKutuVar = true;
            }
            if (houseAgeComboBox.getValue() == null || houseAgeComboBox.getValue().equals("Seçiniz")) {
                houseAgeComboBox.setStyle("-fx-border-color: #d9a400; -fx-border-width: 2px; -fx-border-radius: 3px;");
                bosKutuVar = true;
            }
            if (houseAreaField.getText().trim().isEmpty()) {
                houseAreaField.setStyle("-fx-border-color: #d9a400; -fx-border-width: 2px; -fx-border-radius: 3px;");
                bosKutuVar = true;
            }
            if (!houseFloorField.isDisable() && houseFloorField.getText().trim().isEmpty()) {
                houseFloorField.setStyle("-fx-border-color: #d9a400; -fx-border-width: 2px; -fx-border-radius: 3px;");
                bosKutuVar = true;
            }
            if (!radioKrediVar.isSelected() && !radioKrediYok.isSelected()) {
                radioKrediVar.setStyle("-fx-outer-border: #d9a400; -fx-inner-border: #d9a400;");
                radioKrediYok.setStyle("-fx-outer-border: #d9a400; -fx-inner-border: #d9a400;");
                bosKutuVar = true;
            }
            if (!radioBalkonVar.isSelected() && !radioBalkonYok.isSelected()) {
                radioBalkonVar.setStyle("-fx-outer-border: #d9a400; -fx-inner-border: #d9a400;");
                radioBalkonYok.setStyle("-fx-outer-border: #d9a400; -fx-inner-border: #d9a400;");
                bosKutuVar = true;
            }

            if (bosKutuVar) {
                throw new IllegalArgumentException("Eksik veri girişi yapıldı!");
            }

            boolean harfHatasiVar = false;

            try {
                Double.parseDouble(houseAreaField.getText().trim());
            } catch (NumberFormatException ex) {
                houseAreaField.setStyle("-fx-border-color: red; -fx-border-width: 2px; -fx-border-radius: 3px;");
                harfHatasiVar = true;
            }

            if (!houseFloorField.isDisable()) {
                try {
                    Integer.parseInt(houseFloorField.getText().trim());
                } catch (NumberFormatException ex) {
                    houseFloorField.setStyle("-fx-border-color: red; -fx-border-width: 2px; -fx-border-radius: 3px;");
                    harfHatasiVar = true;
                }
            }

            if (harfHatasiVar) {
                throw new NumberFormatException();
            }

            // oda sayisi cevirici
            String odaSecimi = houseRoomsComboBox.getValue();
            int hesaplananOdaSayisi = 0;
            if (odaSecimi != null && !odaSecimi.equals("Seçiniz")) {
                String[] parcalar = odaSecimi.split("\\+");
                hesaplananOdaSayisi = Integer.parseInt(parcalar[0]) + Integer.parseInt(parcalar[1]);
            }

            // banyo sayisi cevirici
            String banyoSecimi = houseBathroomsComboBox.getValue();
            int hesaplananBanyo = 0;
            if (banyoSecimi.equals("Yok")) hesaplananBanyo = 0;
            else if (banyoSecimi.equals("6 Üzeri")) hesaplananBanyo = 7;
            else hesaplananBanyo = Integer.parseInt(banyoSecimi);

            // bina yasi cevirici (starts with '0' bug fixi de dahil)
            String yasSecimi = houseAgeComboBox.getValue();
            int hesaplananYas = 0;
            if (yasSecimi.equals("0 (Yapım Aşamasında)")) hesaplananYas = -1; // projeden eve ozel kod
            else if (yasSecimi.equals("0 (Oturuma Hazır)")) hesaplananYas = 0;
            else if (yasSecimi.equals("1-5 arası")) hesaplananYas = 3;
            else if (yasSecimi.equals("6-10 arası")) hesaplananYas = 8;
            else if (yasSecimi.equals("11-20 arası")) hesaplananYas = 15;
            else if (yasSecimi.equals("21-30 arası")) hesaplananYas = 25;
            else if (yasSecimi.equals("31-50 arası")) hesaplananYas = 41;
            else if (yasSecimi.equals("51 ve üzeri")) hesaplananYas = 55;

            House yeniEv = new House(
                    "ID-" + System.currentTimeMillis(),
                    konutTipiComboBox.getValue(),
                    cityComboBox.getValue(),
                    districtComboBox.getValue(),
                    Double.parseDouble(houseAreaField.getText().trim()),
                    hesaplananOdaSayisi,
                    hesaplananBanyo,
                    hesaplananYas,
                    Integer.parseInt(houseFloorField.getText().trim()),
                    checkEsyali.isSelected(),
                    checkAsansor.isSelected(),
                    checkOtopark.isSelected(),
                    checkDenizManzarasi.isSelected(),
                    checkDeprem.isSelected(),
                    radioBalkonVar.isSelected(),
                    radioKrediVar.isSelected(),
                    houseHeatingComboBox.getValue()
            );

            double sonuc = new HousePricingEngine().tahminiDegerHesapla(yeniEv);
            houseResultLabel.setText(String.format("Tahmini Değer: %,.2f ₺", sonuc));

            // gecmise guvenli kaydetme ve mukerrer kontrolu

            // basliga oda sayisini da ekliyoruz ki kullanici farki net gorsun
            String anaBaslik = cityComboBox.getValue() + " / " + districtComboBox.getValue() + " - " + houseRoomsComboBox.getValue() + " (" + houseAreaField.getText().trim() + "m²)";

            // eger ayni isimde baska bir kayit varsa (ornek: sadece isitma tipi degistiyse)
            // javafx ayni stringleri secememe hatasina dusmesin diye sonuna numara ekliyoruz
            String kayitBasligi = anaBaslik;
            int sayac = 2;
            while (searchHistoryComboBox.getItems().contains(kayitBasligi)) {
                kayitBasligi = anaBaslik + " (" + sayac + ")";
                sayac++;
            }

            SearchRecord yeniKayit = new SearchRecord(
                    konutTipiComboBox.getValue(), cityComboBox.getValue(), districtComboBox.getValue(), houseAreaField.getText().trim(),
                    houseRoomsComboBox.getValue(), houseBathroomsComboBox.getValue(), houseAgeComboBox.getValue(), houseFloorField.getText().trim(), houseHeatingComboBox.getValue(),
                    checkEsyali.isSelected(), checkDenizManzarasi.isSelected(), checkOtopark.isSelected(), checkAsansor.isSelected(), checkDeprem.isSelected(),
                    radioKrediVar.isSelected(), radioKrediYok.isSelected(), radioBalkonVar.isSelected(), radioBalkonYok.isSelected()
            );

            boolean mukerrerKayit = false;
            // listenin tamamini kontrol ederek mukerrer kayitlari engelliyoruz
            for (SearchRecord eskiKayit : historyList) {
                if (eskiKayit.konutTipi.equals(yeniKayit.konutTipi) &&
                        eskiKayit.sehir.equals(yeniKayit.sehir) &&
                        eskiKayit.ilce.equals(yeniKayit.ilce) &&
                        eskiKayit.alan.equals(yeniKayit.alan) &&
                        eskiKayit.oda.equals(yeniKayit.oda) &&
                        eskiKayit.banyo.equals(yeniKayit.banyo) &&
                        eskiKayit.yas.equals(yeniKayit.yas) &&
                        eskiKayit.kat.equals(yeniKayit.kat) &&
                        eskiKayit.isitma.equals(yeniKayit.isitma) &&
                        eskiKayit.esyali == yeniKayit.esyali &&
                        eskiKayit.deniz == yeniKayit.deniz &&
                        eskiKayit.otopark == yeniKayit.otopark &&
                        eskiKayit.asansor == yeniKayit.asansor &&
                        eskiKayit.deprem == yeniKayit.deprem &&
                        eskiKayit.krediVar == yeniKayit.krediVar &&
                        eskiKayit.balkonVar == yeniKayit.balkonVar) {

                    mukerrerKayit = true;
                    break;
                }
            }

            // eger pes pese ayni ev aranmadiysa gecmise ekle
            if (!mukerrerKayit) {
                // eger ilk gercek arama yapiliyorsa varsayilan yaziyi sil
                if (searchHistoryComboBox.getItems().contains("Henüz arama yapılmadı")) {
                    searchHistoryComboBox.getItems().clear();
                }
                historyList.add(yeniKayit);
                searchHistoryComboBox.getItems().add(kayitBasligi);
                searchHistoryComboBox.getSelectionModel().clearSelection();

                // arama gecmisine girme sartini saglayan evi pdf sepetine de ekliyoruz
                mevcutEviPdfSepetineEkle();
            }
            // -----------------------------------------------------

        } catch (NumberFormatException e) {
            houseResultLabel.setText("Tahmini Değer: -- ₺");
            errorLabel.setText("Sayısal alanlara sadece sayı giriniz!");
            errorLabel.setVisible(true);
        } catch (Exception e) {
            houseResultLabel.setText("Hata: Verileri eksiksiz girin!");
            houseResultLabel.setStyle("-fx-text-fill: #d9a400;");
            errorLabel.setVisible(false);
        }

    }

    //baska bir konut eklsersek onu da pdf e kaydeder
    private void mevcutEviPdfSepetineEkle() {
        hesaplananEvSayaci++;
        StringBuilder evBloku = new StringBuilder();
        evBloku.append("KONUT #").append(hesaplananEvSayaci).append("\n");
        evBloku.append("--------------------------------------------------\n");
        evBloku.append("Konut Tipi: ").append(konutTipiComboBox.getValue()).append("\n");

        String sehir = cityComboBox.getValue() != null ? cityComboBox.getValue() : "-";
        String ilce = districtComboBox.getValue() != null ? districtComboBox.getValue() : "-";
        evBloku.append("Sehir / Ilce: ").append(sehir).append(" / ").append(ilce).append("\n");

        evBloku.append("Net Metrekare: ").append(houseAreaField.getText()).append(" m2\n");
        evBloku.append("Oda Sayisi: ").append(houseRoomsComboBox.getValue()).append("\n");
        evBloku.append("Banyo Sayisi: ").append(houseBathroomsComboBox.getValue()).append("\n");
        evBloku.append("Bina Yasi: ").append(houseAgeComboBox.getValue()).append("\n");
        evBloku.append("Bulundugu Kat: ").append(houseFloorField.getText()).append("\n");
        evBloku.append("Isitma Tipi: ").append(houseHeatingComboBox.getValue()).append("\n");

        String kredi = radioKrediVar.isSelected() ? "Uygun" : "Uygun Degil";
        evBloku.append("Krediye Uygunluk: ").append(kredi).append("\n");

        String balkon = radioBalkonVar.isSelected() ? "Var" : "Yok";
        evBloku.append("Balkon / Teras: ").append(balkon).append("\n\n");

        evBloku.append("Ekstra Ozellikler:\n");
        if (checkEsyali.isSelected()) evBloku.append("- Esyali\n");
        if (checkDenizManzarasi.isSelected()) evBloku.append("- Deniz Manzarasi\n");
        if (checkOtopark.isSelected()) evBloku.append("- Otopark\n");
        if (checkAsansor.isSelected()) evBloku.append("- Asansor\n");
        if (checkDeprem.isSelected()) evBloku.append("- Depreme Dayanikli\n");

        evBloku.append("--------------------------------------------------\n");
        String temizSonuc = houseResultLabel.getText().replace("₺", "TL");
        evBloku.append("HESAPLANAN DEGER: ").append(temizSonuc).append("\n");
        evBloku.append(" \n");
        evBloku.append(" \n");
        evBloku.append(" \n");
        evBloku.append(" \n");

        // metni temizleyip listeye ekliyoruz
        pdfEvKayitlariListesi.add(turkceTemizle(evBloku.toString()));
    }

    // turkce karakterleri pdf fontuna uygun hale getiren yardimci motor
    private String turkceTemizle(String text) {
        if (text == null) return "";
        return text.replace("ı", "i").replace("ğ", "g").replace("ü", "u").replace("ş", "s").replace("ö", "o").replace("ç", "c")
                .replace("İ", "I").replace("Ğ", "G").replace("Ü", "U").replace("Ş", "S").replace("Ö", "O").replace("Ç", "C");
    }

    // pdf kaydet butonu metodu (pdfbox kutuphanesi ile)
    @FXML
    protected void onPdfKaydetButtonClick() {
        if (pdfEvKayitlariListesi.isEmpty()) {
            errorLabel.setText("Hata: PDF olusturmak icin once en az 1 konut hesaplamalisiniz!");
            errorLabel.setStyle("-fx-text-fill: red;");
            errorLabel.setVisible(true);
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("PDF Olarak Kaydet");
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Dosyalari", "*.pdf"));

        String zamanDamgasi = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        fileChooser.setInitialFileName("Konut_Degerleme_Raporu_" + zamanDamgasi + ".pdf");

        File file = fileChooser.showSaveDialog(konutTipiComboBox.getScene().getWindow());

        if (file != null) {
            try (PDDocument document = new PDDocument()) {
                PDPage page = new PDPage();
                document.addPage(page);

                PDPageContentStream contentStream = new PDPageContentStream(document, page);

                // --- SAYFA KOORDINAT SISTEMI ---
                float margin = 50;       // soldan ve asagidan bosluk
                float yStart = 740;      // sayfanin en ustu
                float yPosition = yStart; // su anki yazim noktasi
                float leading = 18f;     // satir araligi

                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 14);
                contentStream.setLeading(leading);
                contentStream.newLineAtOffset(margin, yPosition);

                contentStream.showText(turkceTemizle("VALUWISE - TOPLU KONUT DEGERLEME RAPORU"));
                contentStream.newLine();
                yPosition -= leading;

                contentStream.setFont(PDType1Font.HELVETICA, 10);
                contentStream.showText("Rapor Tarihi: " + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")));
                contentStream.newLine();
                yPosition -= leading;

                contentStream.newLine();
                contentStream.newLine();
                yPosition -= (leading * 2);

                for (String evRaporu : pdfEvKayitlariListesi) {
                    String[] satirlar = evRaporu.split("\n");
                    for (String satir : satirlar) {

                        // YENI SAYFA MOTORU: Sayfa sonuna geldik mi? (Y koordinati 50'nin altina dustu mu?)
                        if (yPosition <= margin) {
                            // mevcut sayfayi kapat
                            contentStream.endText();
                            contentStream.close();

                            // yepyeni bir sayfa olustur
                            page = new PDPage();
                            document.addPage(page);

                            // kalemi yeni sayfaya tasi
                            contentStream = new PDPageContentStream(document, page);
                            contentStream.beginText();
                            contentStream.setFont(PDType1Font.HELVETICA, 10);
                            contentStream.setLeading(leading);

                            // koordinati tekrar sayfanin en ustune (740) resetle
                            yPosition = yStart;
                            contentStream.newLineAtOffset(margin, yPosition);
                        }

                        // GORSELLIK: Bazi kritik satirlari kalin (Bold) yaz
                        if (satir.startsWith("KONUT #") || satir.startsWith("HESAPLANAN") || satir.contains("==") || satir.contains("--")) {
                            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 10);
                        } else {
                            contentStream.setFont(PDType1Font.HELVETICA, 10);
                        }

                        contentStream.showText(satir);
                        contentStream.newLine();
                        // her yazilan satirda sanal cetveli asagi indiriyoruz
                        yPosition -= leading;
                    }
                }

                contentStream.endText();
                contentStream.close(); // en son bitiste stream'i kapatmak zorundayiz

                document.save(file);

                errorLabel.setText("Toplu PDF (" + pdfEvKayitlariListesi.size() + " Konut) basariyla kaydedildi!");
                errorLabel.setStyle("-fx-text-fill: green;");
                errorLabel.setVisible(true);

            } catch (Exception e) {
                errorLabel.setText("Hata: PDF olusturulamadi!");
                errorLabel.setStyle("-fx-text-fill: red;");
                errorLabel.setVisible(true);
                e.printStackTrace();
            }
        }
    }

    // form alanlarini temizle
    private void formuTemizle() {
        // tum metin kutularini temizliyoruz
        konutTipiComboBox.getSelectionModel().select(0);
        houseAreaField.clear();
        houseRoomsComboBox.getSelectionModel().select(0);
        houseFloorField.clear(); // kat alani

        houseBathroomsComboBox.getSelectionModel().select(0);
        houseAgeComboBox.getSelectionModel().select(0);

        // tum tikleri kaldiriyoruz
        checkDenizManzarasi.setSelected(false);
        checkOtopark.setSelected(false);
        checkAsansor.setSelected(false);
        checkDeprem.setSelected(false);
        checkEsyali.setSelected(false);

        // eklendi
        radioKrediVar.setSelected(false);
        radioKrediYok.setSelected(false);
        radioBalkonVar.setSelected(false);
        radioBalkonYok.setSelected(false); // balkon ve radyo butonlarini bosaltir

        // sehir ve ilce secimini sifirla
        cityComboBox.getSelectionModel().select(0);
        houseHeatingComboBox.getSelectionModel().select(0);

        districtComboBox.getItems().clear();
        districtComboBox.getItems().add("İlçe Seçiniz");
        districtComboBox.getSelectionModel().select(0);
        districtComboBox.setDisable(true);

        houseFloorField.setDisable(false); // kilidi ac
        houseFloorField.setStyle(""); // rengi duzelt

        // alttaki yaziyi eski haline getiriyoruz
        houseResultLabel.setText("Tahmini Değer: -- ₺");

        // formu sifirlayinca kirmizi hatayi da gizle
        errorLabel.setVisible(false);

        // kutulardaki sari hata cizgilerini temizle
        konutTipiComboBox.setStyle("");
        cityComboBox.setStyle("");
        districtComboBox.setStyle("");
        houseAreaField.setStyle("");
        houseHeatingComboBox.setStyle("");
        houseRoomsComboBox.setStyle("");
        houseBathroomsComboBox.setStyle("");
        houseAgeComboBox.setStyle("");
        radioKrediVar.setStyle("");
        radioKrediYok.setStyle("");
        radioBalkonVar.setStyle("");
        radioBalkonYok.setStyle("");
        houseResultLabel.setStyle("");
    }

    // formu sifirla butonu
    @FXML
    protected void onClearButtonClick() {
        formuTemizle();
        searchHistoryComboBox.getSelectionModel().clearSelection(); // gecmis kutusunu temizler ve basligi geri getirir
        // imleci en bastaki kutuya yonlendiriyoruz
        konutTipiComboBox.requestFocus();
    }

    // arama gecmisini gosterir ve haneleri doldurur
    private class SearchRecord {
        String konutTipi, sehir, ilce, alan, oda, banyo, yas, kat, isitma;
        boolean esyali, deniz, otopark, asansor, deprem, krediVar, krediYok, balkonVar, balkonYok;

        public SearchRecord(String konutTipi, String sehir, String ilce, String alan, String oda, String banyo, String yas, String kat, String isitma, boolean esyali, boolean deniz, boolean otopark, boolean asansor, boolean deprem, boolean krediVar, boolean krediYok, boolean balkonVar, boolean balkonYok) {
            this.konutTipi = konutTipi; this.sehir = sehir; this.ilce = ilce; this.alan = alan;
            this.oda = oda; this.banyo = banyo; this.yas = yas; this.kat = kat; this.isitma = isitma;
            this.esyali = esyali; this.deniz = deniz; this.otopark = otopark; this.asansor = asansor;
            this.deprem = deprem; this.krediVar = krediVar; this.krediYok = krediYok; this.balkonVar = balkonVar; this.balkonYok = balkonYok;
        }
    }

    private void gecmisiEkranaYukle(SearchRecord record) {
        // sadece form alanlarini temizle gecmis kutusuna dokunma
        formuTemizle();

        // combobox ve textleri doldur
        konutTipiComboBox.setValue(record.konutTipi);
        cityComboBox.setValue(record.sehir);

        if (record.sehir != null && !record.sehir.equals("İl Seçiniz")) {
            districtComboBox.getItems().clear();
            districtComboBox.getItems().add("İlçe Seçiniz");
            districtComboBox.getItems().addAll(SehirVerileri.getIlceler(record.sehir));
            districtComboBox.setDisable(false);
        }
        districtComboBox.setValue(record.ilce);

        houseAreaField.setText(record.alan);
        houseRoomsComboBox.setValue(record.oda);
        houseBathroomsComboBox.setValue(record.banyo);
        houseAgeComboBox.setValue(record.yas);
        houseFloorField.setText(record.kat);
        houseHeatingComboBox.setValue(record.isitma);

        // checkboxlari doldur
        checkEsyali.setSelected(record.esyali);
        checkDenizManzarasi.setSelected(record.deniz);
        checkOtopark.setSelected(record.otopark);
        checkAsansor.setSelected(record.asansor);
        checkDeprem.setSelected(record.deprem);

        // radiobuttonlari doldur
        radioKrediVar.setSelected(record.krediVar);
        radioKrediYok.setSelected(record.krediYok);
        radioBalkonVar.setSelected(record.balkonVar);
        radioBalkonYok.setSelected(record.balkonYok);
    }
}