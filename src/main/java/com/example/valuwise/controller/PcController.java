package com.example.valuwise.controller;

import com.example.valuwise.model.Pc;
import com.example.valuwise.util.PcVerileri;
import com.example.valuwise.service.pricing.PcPricingEngine;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.ArrayList;
import java.util.List;

public class PcController {

    @FXML private ComboBox<String> searchHistoryComboBox;
    private List<SearchRecord> historyList = new ArrayList<>();

    @FXML private ComboBox<String> pcCihazTipiCombo, pcMarkaCombo, pcModelAilesiCombo;
    @FXML private ComboBox<String> pcIslemciMarkasiCombo, pcIslemciAilesiCombo, pcIslemciNesliCombo;
    @FXML private ComboBox<String> pcRamKapasitesiCombo, pcRamTipiCombo, pcDepolamaKapasitesiCombo, pcDepolamaTipiCombo;
    @FXML private ComboBox<String> pcEkranKartiCombo, pcEkranBoyutuCombo, pcCihazYasiCombo;
    @FXML private Slider pcBataryaSagligiSlider;
    @FXML private Label pcBataryaSagligiLabel, pcResultLabel, errorLabel;
    @FXML private CheckBox pcKozmetikHasarCheck, pcGarantiCheck;

    @FXML
    public void initialize() {
        // Temel Kategoriler
        pcCihazTipiCombo.getItems().addAll("Seçiniz", "Masaüstü", "Dizüstü");
        pcCihazTipiCombo.getSelectionModel().select(0);

        // Veri Sınıfından Yüklemeler
        pcMarkaCombo.getItems().add("Marka Seçiniz");
        pcMarkaCombo.getItems().addAll(PcVerileri.getMarkalar());
        pcMarkaCombo.getSelectionModel().select(0);

        pcIslemciMarkasiCombo.getItems().add("Üretici Seçiniz");
        pcIslemciMarkasiCombo.getItems().addAll(PcVerileri.getCpuMarkalar());
        pcIslemciMarkasiCombo.getSelectionModel().select(0);

        pcEkranKartiCombo.getItems().addAll(PcVerileri.getEkranKartlari());

        setupConstantCombos();

        // --- Dinamik Dinleyiciler ---
        pcMarkaCombo.setOnAction(e -> {
            String marka = pcMarkaCombo.getValue();
            pcModelAilesiCombo.getItems().clear();
            pcModelAilesiCombo.getItems().add("Model Seçiniz");
            if (marka != null && !marka.equals("Marka Seçiniz")) {
                pcModelAilesiCombo.getItems().addAll(PcVerileri.getModeller(marka));
                pcModelAilesiCombo.setDisable(false);
            } else {
                pcModelAilesiCombo.setDisable(true);
            }
            pcModelAilesiCombo.getSelectionModel().select(0);
        });

        pcIslemciMarkasiCombo.setOnAction(e -> {
            String cpuMarka = pcIslemciMarkasiCombo.getValue();
            pcIslemciAilesiCombo.getItems().clear();
            pcIslemciAilesiCombo.getItems().add("Aile Seçiniz");
            pcIslemciNesliCombo.getItems().clear();
            pcIslemciNesliCombo.getItems().add("Nesil/Seri Seçiniz");

            if (cpuMarka != null && !cpuMarka.equals("Üretici Seçiniz")) {
                pcIslemciAilesiCombo.getItems().addAll(PcVerileri.getCpuAileleri(cpuMarka));
                pcIslemciAilesiCombo.setDisable(false);

                pcIslemciNesliCombo.getItems().addAll(PcVerileri.getCpuNesilleri(cpuMarka));
                pcIslemciNesliCombo.setDisable(false);

                if (cpuMarka.equals("Apple")) {
                    pcIslemciNesliCombo.getSelectionModel().select(1);
                    pcIslemciNesliCombo.setDisable(true);
                }
            } else {
                pcIslemciAilesiCombo.setDisable(true);
                pcIslemciNesliCombo.setDisable(true);
            }
            pcIslemciAilesiCombo.getSelectionModel().select(0);
            pcIslemciNesliCombo.getSelectionModel().select(0);
        });

        pcCihazTipiCombo.setOnAction(e -> {
            boolean isDesktop = "Masaüstü".equals(pcCihazTipiCombo.getValue());
            pcBataryaSagligiSlider.setDisable(isDesktop);
            pcEkranBoyutuCombo.setDisable(isDesktop);
            if (isDesktop) {
                pcBataryaSagligiSlider.setValue(100);
                pcEkranBoyutuCombo.getSelectionModel().select("Yok (Kasa)");
            } else {
                if (pcEkranBoyutuCombo.getValue() != null && pcEkranBoyutuCombo.getValue().equals("Yok (Kasa)")) {
                    pcEkranBoyutuCombo.getSelectionModel().select(0);
                }
            }
        });

        pcBataryaSagligiSlider.valueProperty().addListener((obs, old, newVal) ->
                pcBataryaSagligiLabel.setText(newVal.intValue() + "%"));

        // --- GEÇMİŞ KUTUSU AYARLARI ---
        searchHistoryComboBox.getItems().add("Henüz arama yapılmadı");

        searchHistoryComboBox.setOnAction(event -> {
            String secilenYazi = searchHistoryComboBox.getValue();
            if (secilenYazi == null || secilenYazi.equals("Henüz arama yapılmadı")) {
                return;
            }
            int secilenIndex = searchHistoryComboBox.getSelectionModel().getSelectedIndex();
            if (secilenIndex >= 0 && secilenIndex < historyList.size()) {
                gecmisiEkranaYukle(historyList.get(secilenIndex));
            }
        });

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

        searchHistoryComboBox.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Arama Geçmişi");
                } else {
                    setText(item);
                }
            }
        });
    }

    private void setupConstantCombos() {
        pcRamKapasitesiCombo.getItems().addAll("Seçiniz", "4", "8", "12", "16", "24", "32", "48", "64", "96", "128", "192", "256");
        pcRamTipiCombo.getItems().addAll("Seçiniz", "DDR3", "DDR4", "DDR5", "LPDDR5 (Lehimli)");
        pcDepolamaKapasitesiCombo.getItems().addAll("Seçiniz", "128", "256", "512", "1024 (1TB)", "2048 (2TB)", "4096 (4TB)", "8192 (8TB+)");
        pcDepolamaTipiCombo.getItems().addAll("Seçiniz", "Gen4/Gen5 NVMe SSD", "Standart NVMe SSD", "SATA SSD", "HDD (Mekanik)");
        pcEkranBoyutuCombo.getItems().addAll("Seçiniz", "Yok (Kasa)", "13.3", "14.0", "15.6", "16.0 / 16.1", "17.3", "18.0");
        pcCihazYasiCombo.getItems().addAll("Seçiniz", "0", "1", "2", "3", "4", "5+");

    }

    @FXML
    protected void onCalculateButtonClick() {
        errorLabel.setVisible(false);
        pcResultLabel.setStyle("-fx-text-fill: #8e44ad;");

        ComboBox[] tumCombolar = {
                pcCihazTipiCombo, pcMarkaCombo, pcModelAilesiCombo, pcIslemciMarkasiCombo,
                pcIslemciAilesiCombo, pcIslemciNesliCombo, pcRamKapasitesiCombo, pcRamTipiCombo,
                pcDepolamaKapasitesiCombo, pcDepolamaTipiCombo, pcEkranKartiCombo, pcEkranBoyutuCombo, pcCihazYasiCombo
        };
        for (ComboBox c : tumCombolar) c.setStyle("");

        try {
            boolean bosKutuVar = false;
            for (ComboBox c : tumCombolar) {
                if (isInvalid(c)) {
                    c.setStyle("-fx-border-color: #d9a400; -fx-border-width: 2px; -fx-border-radius: 3px;");
                    bosKutuVar = true;
                }
            }

            if (bosKutuVar) {
                throw new IllegalArgumentException("Eksik veri girişi yapıldı!");
            }

            int ramKapasite = Integer.parseInt(pcRamKapasitesiCombo.getValue());
            int depolamaKapasite = Integer.parseInt(pcDepolamaKapasitesiCombo.getValue().split(" ")[0]);
            int cihazYasi = Integer.parseInt(pcCihazYasiCombo.getValue().replace("+", ""));

            int nesil = 0;
            String nesilStr = pcIslemciNesliCombo.getValue();
            if (nesilStr != null && nesilStr.matches(".*\\d.*")) {
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\d+").matcher(nesilStr);
                if (m.find()) {
                    nesil = Integer.parseInt(m.group());
                }
            }

            double ekranBoyutu = 0.0;
            if (!pcEkranBoyutuCombo.isDisable() && !pcEkranBoyutuCombo.getValue().equals("Yok (Kasa)")) {
                ekranBoyutu = Double.parseDouble(pcEkranBoyutuCombo.getValue().split(" ")[0]);
            }

            Pc yeniPc = new Pc(
                    "PC-" + System.currentTimeMillis(),
                    pcCihazTipiCombo.getValue(), pcMarkaCombo.getValue(), pcModelAilesiCombo.getValue(),
                    pcIslemciMarkasiCombo.getValue(), pcIslemciAilesiCombo.getValue(), nesil,
                    ramKapasite, pcRamTipiCombo.getValue(), pcEkranKartiCombo.getValue(),
                    pcDepolamaTipiCombo.getValue(), depolamaKapasite, ekranBoyutu, cihazYasi,
                    (int) pcBataryaSagligiSlider.getValue(), pcKozmetikHasarCheck.isSelected(), pcGarantiCheck.isSelected()
            );

            double sonuc = new PcPricingEngine().tahminiDegerHesapla(yeniPc);
            pcResultLabel.setText(String.format("Tahmini Değer: %,.2f ₺", sonuc));

            // --- GEÇMİŞE KAYDETME İŞLEMİ ---
            String anaBaslik = pcMarkaCombo.getValue() + " " + pcModelAilesiCombo.getValue() + " (" + pcRamKapasitesiCombo.getValue() + "GB RAM)";

            String kayitBasligi = anaBaslik;
            int sayac = 2;
            while (searchHistoryComboBox.getItems().contains(kayitBasligi)) {
                kayitBasligi = anaBaslik + " (" + sayac + ")";
                sayac++;
            }

            SearchRecord yeniKayit = new SearchRecord(
                    pcCihazTipiCombo.getValue(), pcMarkaCombo.getValue(), pcModelAilesiCombo.getValue(),
                    pcIslemciMarkasiCombo.getValue(), pcIslemciAilesiCombo.getValue(), pcIslemciNesliCombo.getValue(),
                    pcEkranKartiCombo.getValue(), pcRamKapasitesiCombo.getValue(), pcRamTipiCombo.getValue(),
                    pcDepolamaKapasitesiCombo.getValue(), pcDepolamaTipiCombo.getValue(), pcEkranBoyutuCombo.getValue(),
                    pcCihazYasiCombo.getValue(), pcKozmetikHasarCheck.isSelected(), pcGarantiCheck.isSelected(),
                    pcBataryaSagligiSlider.getValue()
            );

            boolean mukerrerKayit = false;
            for (SearchRecord eskiKayit : historyList) {
                if (eskiKayit.cihazTipi.equals(yeniKayit.cihazTipi) && eskiKayit.marka.equals(yeniKayit.marka) &&
                        eskiKayit.model.equals(yeniKayit.model) && eskiKayit.cpuMarka.equals(yeniKayit.cpuMarka) &&
                        eskiKayit.cpuAile.equals(yeniKayit.cpuAile) && eskiKayit.cpuNesil.equals(yeniKayit.cpuNesil) &&
                        eskiKayit.gpu.equals(yeniKayit.gpu) && eskiKayit.ramKap.equals(yeniKayit.ramKap) &&
                        eskiKayit.ramTipi.equals(yeniKayit.ramTipi) && eskiKayit.depKap.equals(yeniKayit.depKap) &&
                        eskiKayit.depTipi.equals(yeniKayit.depTipi) && eskiKayit.ekran.equals(yeniKayit.ekran) &&
                        eskiKayit.yas.equals(yeniKayit.yas) && eskiKayit.kozmetik == yeniKayit.kozmetik &&
                        eskiKayit.garanti == yeniKayit.garanti && eskiKayit.batarya == yeniKayit.batarya) {
                    mukerrerKayit = true;
                    break;
                }
            }

            if (!mukerrerKayit) {
                if (searchHistoryComboBox.getItems().contains("Henüz arama yapılmadı")) {
                    searchHistoryComboBox.getItems().clear();
                }
                historyList.add(yeniKayit);
                searchHistoryComboBox.getItems().add(kayitBasligi);
                searchHistoryComboBox.getSelectionModel().clearSelection();
            }

        } catch (IllegalArgumentException e) {
            pcResultLabel.setText("Hata: Verileri eksiksiz girin!");
            pcResultLabel.setStyle("-fx-text-fill: #d9a400;");
        } catch (Exception e) {
            pcResultLabel.setText("Hesaplama Hatası!");
            pcResultLabel.setStyle("-fx-text-fill: red;");
            errorLabel.setVisible(true);
        }
    }

    private void formuTemizle() {
        ComboBox[] tumCombolar = {
                pcCihazTipiCombo, pcMarkaCombo, pcIslemciMarkasiCombo, pcEkranKartiCombo, pcRamKapasitesiCombo,
                pcRamTipiCombo, pcDepolamaKapasitesiCombo, pcDepolamaTipiCombo, pcEkranBoyutuCombo, pcCihazYasiCombo
        };

        for (ComboBox c : tumCombolar) {
            c.getSelectionModel().select(0);
            c.setStyle("");
        }

        pcModelAilesiCombo.getItems().clear();
        pcModelAilesiCombo.getItems().add("Model Seçiniz");
        pcModelAilesiCombo.getSelectionModel().select(0);
        pcModelAilesiCombo.setDisable(true);
        pcModelAilesiCombo.setStyle("");

        pcIslemciAilesiCombo.getItems().clear();
        pcIslemciAilesiCombo.getItems().add("Aile Seçiniz");
        pcIslemciAilesiCombo.getSelectionModel().select(0);
        pcIslemciAilesiCombo.setDisable(true);
        pcIslemciAilesiCombo.setStyle("");

        pcIslemciNesliCombo.getItems().clear();
        pcIslemciNesliCombo.getItems().add("Nesil/Seri Seçiniz");
        pcIslemciNesliCombo.getSelectionModel().select(0);
        pcIslemciNesliCombo.setDisable(true);
        pcIslemciNesliCombo.setStyle("");

        pcKozmetikHasarCheck.setSelected(false);
        pcGarantiCheck.setSelected(false);

        pcBataryaSagligiSlider.setValue(100);
        pcBataryaSagligiSlider.setDisable(false);
        pcEkranBoyutuCombo.setDisable(false);
        pcBataryaSagligiLabel.setText("100%");

        pcResultLabel.setText("Tahmini Değer: -- ₺");
        pcResultLabel.setStyle("-fx-text-fill: #8e44ad;");
        errorLabel.setVisible(false);
    }

    @FXML
    protected void onClearButtonClick() {
        formuTemizle();
        searchHistoryComboBox.getSelectionModel().clearSelection();
        pcCihazTipiCombo.requestFocus();
    }

    private boolean isInvalid(ComboBox<String> combo) {
        if (combo.isDisable()) return false;
        String v = combo.getValue();
        return v == null || v.contains("Seçiniz") || v.contains("Üretici");
    }

    // --- ARAMA GEÇMİŞİ VERİ SINIFI VE YÜKLEME METODU ---
    private class SearchRecord {
        String cihazTipi, marka, model, cpuMarka, cpuAile, cpuNesil, gpu, ramKap, ramTipi, depKap, depTipi, ekran, yas;
        boolean kozmetik, garanti;
        double batarya;

        public SearchRecord(String cihazTipi, String marka, String model, String cpuMarka, String cpuAile, String cpuNesil, String gpu, String ramKap, String ramTipi, String depKap, String depTipi, String ekran, String yas, boolean kozmetik, boolean garanti, double batarya) {
            this.cihazTipi = cihazTipi; this.marka = marka; this.model = model; this.cpuMarka = cpuMarka;
            this.cpuAile = cpuAile; this.cpuNesil = cpuNesil; this.gpu = gpu; this.ramKap = ramKap;
            this.ramTipi = ramTipi; this.depKap = depKap; this.depTipi = depTipi; this.ekran = ekran;
            this.yas = yas; this.kozmetik = kozmetik; this.garanti = garanti; this.batarya = batarya;
        }
    }

    private void gecmisiEkranaYukle(SearchRecord record) {
        formuTemizle();

        pcCihazTipiCombo.setValue(record.cihazTipi);

        // Marka ve Model Bağımlılıklarını Manuel Tetikleme
        pcMarkaCombo.setValue(record.marka);
        if (record.marka != null && !record.marka.equals("Marka Seçiniz")) {
            pcModelAilesiCombo.getItems().clear();
            pcModelAilesiCombo.getItems().add("Model Seçiniz");
            pcModelAilesiCombo.getItems().addAll(PcVerileri.getModeller(record.marka));
            pcModelAilesiCombo.setDisable(false);
        }
        pcModelAilesiCombo.setValue(record.model);

        // İşlemci Bağımlılıklarını Manuel Tetikleme
        pcIslemciMarkasiCombo.setValue(record.cpuMarka);
        if (record.cpuMarka != null && !record.cpuMarka.equals("Üretici Seçiniz")) {
            pcIslemciAilesiCombo.getItems().clear();
            pcIslemciAilesiCombo.getItems().add("Aile Seçiniz");
            pcIslemciAilesiCombo.getItems().addAll(PcVerileri.getCpuAileleri(record.cpuMarka));
            pcIslemciAilesiCombo.setDisable(false);

            pcIslemciNesliCombo.getItems().clear();
            pcIslemciNesliCombo.getItems().add("Nesil/Seri Seçiniz");
            pcIslemciNesliCombo.getItems().addAll(PcVerileri.getCpuNesilleri(record.cpuMarka));
            pcIslemciNesliCombo.setDisable(record.cpuMarka.equals("Apple"));
        }
        pcIslemciAilesiCombo.setValue(record.cpuAile);
        pcIslemciNesliCombo.setValue(record.cpuNesil);

        pcEkranKartiCombo.setValue(record.gpu);
        pcRamKapasitesiCombo.setValue(record.ramKap);
        pcRamTipiCombo.setValue(record.ramTipi);
        pcDepolamaKapasitesiCombo.setValue(record.depKap);
        pcDepolamaTipiCombo.setValue(record.depTipi);
        pcCihazYasiCombo.setValue(record.yas);

        // Masaüstü kilidi kontrolü
        if ("Masaüstü".equals(record.cihazTipi)) {
            pcBataryaSagligiSlider.setDisable(true);
            pcEkranBoyutuCombo.setDisable(true);
        } else {
            pcBataryaSagligiSlider.setDisable(false);
            pcEkranBoyutuCombo.setDisable(false);
        }

        pcEkranBoyutuCombo.setValue(record.ekran);
        pcBataryaSagligiSlider.setValue(record.batarya);
        pcKozmetikHasarCheck.setSelected(record.kozmetik);
        pcGarantiCheck.setSelected(record.garanti);
    }
}