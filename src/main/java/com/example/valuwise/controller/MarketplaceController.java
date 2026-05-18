package com.example.valuwise.controller;

import com.example.valuwise.model.*;
import com.example.valuwise.service.ListingService;
import com.example.valuwise.service.pricing.*;
import com.example.valuwise.util.CarVerileri;
import com.example.valuwise.util.PcVerileri;
import com.example.valuwise.util.SehirVerileri;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import org.controlsfx.control.CheckComboBox;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MarketplaceController {

    // --- Sekme referansı ---
    @FXML private TabPane marketplaceTabPane;

    // --- Genel form alanları ---
    @FXML private TextField titleField;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private TextField priceField;
    @FXML private TextField contactField;
    @FXML private TextArea descriptionArea;
    @FXML private TextField estimatedValueField;
    @FXML private HBox photoPreviewBox;
    @FXML private Label photoCountLabel;
    @FXML private Label ilanFormErrorLabel;
    @FXML private VBox ilanlarVBox;
    @FXML private Label ilanSayisiLabel;
    @FXML private ComboBox<String> filterComboBox;
    @FXML private VBox valuationPanelContainer;

    // --- İlan detay görünümü ---
    @FXML private VBox ilanListesiView;
    @FXML private VBox detayView;
    @FXML private Label detayBaslikLabel;
    @FXML private VBox detayIcerik;

    private final List<String> seciliFotograflar = new ArrayList<>();

    // --- Araba alanları ---
    private ComboBox<String> carBrandCombo, carModelCombo, carYearCombo, carKasaCombo;
    private TextField        carKmField;
    private ComboBox<String> carYakitCombo, carVitesCombo, carMotorCombo;
    private ComboBox<String> carCekisCombo, carTramerCombo, carHasarCombo;

    // --- Konut alanları ---
    private ComboBox<String> houseTypeCombo, houseCityCombo, houseDistrictCombo;
    private ComboBox<String> houseRoomsCombo, houseBathroomsCombo, houseAgeCombo, houseHeatingCombo;
    private TextField houseAreaField, houseFloorField;
    private CheckBox houseEsyaliCheck, houseAsansorCheck, houseOtoparkCheck,
                     houseDenizCheck, houseDepremCheck, houseBalkonCheck, houseKrediCheck;

    // --- Bilgisayar alanları ---
    private ComboBox<String> pcTypeCombo, pcBrandCombo, pcModelCombo;
    private ComboBox<String> pcCpuBrandCombo, pcCpuFamilyCombo, pcCpuGenCombo;
    private ComboBox<String> pcRamCombo, pcRamTypeCombo, pcStorageCombo, pcStorageTypeCombo;
    private ComboBox<String> pcGpuCombo, pcScreenCombo, pcAgeCombo;
    private Slider pcBatterySlider;
    private Label pcBatteryLabel;
    private CheckBox pcKozmetikCheck, pcGarantiCheck;

    // --- Telefon alanları ---
    private ComboBox<String> phoneMarkaCombo, phoneModelCombo, phoneGarantiAyCombo;
    private ComboBox<Integer> phoneStorageCombo;
    private Slider phonePilSlider;
    private Label phonePilLabel;
    private TextField phoneYasField;
    private CheckBox phoneGarantiCheck, phoneKutuCheck, phoneImeiCheck,
                     phone5gCheck, phoneHizliSarjCheck;
    private CheckComboBox<String> phoneHasarComboBox;
    private Label phoneArkaKameraLabel, phoneOnKameraLabel, phoneEkranLabel;

    // -------------------------------------------------------------------------

    @FXML
    public void initialize() {
        categoryComboBox.getItems().addAll("Araba", "Konut", "Bilgisayar", "Telefon");
        categoryComboBox.getSelectionModel().select("Telefon");
        categoryComboBox.setOnAction(e -> onKategoriDegisti());

        filterComboBox.getItems().addAll("Tümü", "Araba", "Konut", "Bilgisayar", "Telefon");
        filterComboBox.getSelectionModel().select(0);
        filterComboBox.setOnAction(e -> refreshIlanlar(filterComboBox.getValue()));

        onKategoriDegisti();
        refreshIlanlar("Tümü");
    }

    // Kategori değişince ilgili panel oluşturulur
    private void onKategoriDegisti() {
        valuationPanelContainer.getChildren().clear();
        String kat = categoryComboBox.getValue();
        if (kat == null) return;
        try {
            Node panel = switch (kat) {
                case "Araba"      -> buildArabaPanel();
                case "Konut"      -> buildKonutPanel();
                case "Bilgisayar" -> buildBilgisayarPanel();
                case "Telefon"    -> buildTelefonPanel();
                default           -> null;
            };
            if (panel != null) valuationPanelContainer.getChildren().add(panel);
        } catch (Exception ex) {
            Label errLabel = new Label("Panel yüklenemedi: " + ex.getMessage());
            errLabel.setStyle("-fx-text-fill: red;");
            valuationPanelContainer.getChildren().add(errLabel);
            ex.printStackTrace();
        }
    }

    // -------------------------------------------------------------------------
    // PANEL OLUŞTURUCULAR
    // -------------------------------------------------------------------------

    private Node buildArabaPanel() {
        carBrandCombo = new ComboBox<>(); carBrandCombo.setMaxWidth(Double.MAX_VALUE);
        carBrandCombo.getItems().add("Marka Seçiniz");
        carBrandCombo.getItems().addAll(CarVerileri.getMarkalar());
        carBrandCombo.getSelectionModel().select(0);

        carModelCombo = new ComboBox<>(); carModelCombo.setMaxWidth(Double.MAX_VALUE);
        carModelCombo.getItems().add("Model Seçiniz");
        carModelCombo.getSelectionModel().select(0);
        carModelCombo.setDisable(true);

        carBrandCombo.setOnAction(e -> {
            String m = carBrandCombo.getValue();
            carModelCombo.getItems().clear();
            carModelCombo.getItems().add("Model Seçiniz");
            if (m != null && !m.equals("Marka Seçiniz")) {
                carModelCombo.getItems().addAll(CarVerileri.getModeller(m));
                carModelCombo.setDisable(false);
            } else { carModelCombo.setDisable(true); }
            carModelCombo.getSelectionModel().select(0);
        });

        carYearCombo  = comboWithPrompt("Yıl Seçiniz",          CarVerileri.getYillar());
        carKasaCombo  = comboWithPrompt("Kasa Tipi Seçiniz",    CarVerileri.getKasaTipleri());
        carKmField    = new TextField(); carKmField.setMaxWidth(Double.MAX_VALUE);
        carKmField.setPromptText("Örn: 85000");
        carKmField.textProperty().addListener((obs, ov, nv) -> {
            if (!nv.matches("\\d*")) carKmField.setText(nv.replaceAll("[^\\d]", ""));
            otomatikHesaplaAraba();
        });
        carYakitCombo = combo("Benzin", "Dizel", "LPG", "Hibrit", "Elektrik");
        carVitesCombo = combo("Manuel", "Otomatik", "Yarı Otomatik");
        carMotorCombo = comboWithPrompt("Motor Hacmi Seçiniz",   CarVerileri.getMotorHacmi());
        carCekisCombo = comboWithPrompt("Çekiş Seçiniz",         CarVerileri.getCekisSecenekleri());
        carTramerCombo= comboWithPrompt("Tramer Seçiniz",         CarVerileri.getTramerAraliklari());
        carHasarCombo = comboWithPrompt("Değişen Seçiniz",        CarVerileri.getDegisenParca());

        GridPane g = panel4ColGrid();
        int r = 0;
        addRow(g, r++, "Marka:",          carBrandCombo, "Model:",           carModelCombo);
        addRow(g, r++, "Model Yılı:",     carYearCombo,  "Kasa Tipi:",       carKasaCombo);
        addRow(g, r++, "Kilometre:",      carKmField,    "Yakıt Tipi:",      carYakitCombo);
        addRow(g, r++, "Vites Tipi:",     carVitesCombo, "Motor Hacmi (L):", carMotorCombo);
        addRow(g, r++, "Çekiş:",          carCekisCombo, "Tramer Kaydı:",    carTramerCombo);
        addRow(g, r,   "Boyalı / Değişen:", carHasarCombo, "", new javafx.scene.layout.Region());

        // Otomatik hesaplama — tüm alanlar oluşturulduktan sonra
        carModelCombo.setOnAction(e -> otomatikHesaplaAraba());
        carYearCombo.setOnAction(e -> otomatikHesaplaAraba());
        carKasaCombo.setOnAction(e -> otomatikHesaplaAraba());
        carYakitCombo.setOnAction(e -> otomatikHesaplaAraba());
        carVitesCombo.setOnAction(e -> otomatikHesaplaAraba());
        carMotorCombo.setOnAction(e -> otomatikHesaplaAraba());
        carCekisCombo.setOnAction(e -> otomatikHesaplaAraba());
        carTramerCombo.setOnAction(e -> otomatikHesaplaAraba());
        carHasarCombo.setOnAction(e -> otomatikHesaplaAraba());

        return panelBox("Araç Bilgileri", g);
    }

    private void otomatikHesaplaAraba() {
        if (!"Araba".equals(categoryComboBox.getValue())) return;
        try {
            if (carBrandCombo.getValue() == null || carBrandCombo.getValue().equals("Marka Seçiniz")) return;
            if (carModelCombo.getValue() == null || carModelCombo.getValue().equals("Model Seçiniz")) return;
            if (carYearCombo.getValue() == null || carYearCombo.getValue().equals("Yıl Seçiniz")) return;
            if (carKmField.getText().trim().isEmpty()) return;
            if (carYakitCombo.getValue() == null) return;
            if (carVitesCombo.getValue() == null) return;
            double sonuc = hesaplaAraba();
            if (sonuc > 0) {
                estimatedValueField.setText(String.format("%.0f", sonuc));
                estimatedValueField.setStyle("-fx-border-color: #27ae60; -fx-border-width: 2px;");
            }
        } catch (Exception ignored) {}
    }

    private Node buildKonutPanel() {
        houseTypeCombo     = combo("Daire", "Rezidans", "Müstakil Ev", "Villa",
                                   "Köy Evi", "Yazlık", "Yalı / Yalı Dairesi", "Prefabrik Ev", "Gecekondu");
        houseCityCombo     = new ComboBox<>();
        houseCityCombo.setMaxWidth(Double.MAX_VALUE);
        houseCityCombo.getItems().add("İl Seçiniz");
        houseCityCombo.getItems().addAll(SehirVerileri.getIller());
        houseCityCombo.getSelectionModel().select(0);

        houseDistrictCombo = new ComboBox<>();
        houseDistrictCombo.setMaxWidth(Double.MAX_VALUE);
        houseDistrictCombo.getItems().add("İlçe Seçiniz");
        houseDistrictCombo.getSelectionModel().select(0);
        houseDistrictCombo.setDisable(true);

        houseCityCombo.setOnAction(e -> {
            String sehir = houseCityCombo.getValue();
            houseDistrictCombo.getItems().clear();
            houseDistrictCombo.getItems().add("İlçe Seçiniz");
            if (sehir != null && !sehir.equals("İl Seçiniz")) {
                houseDistrictCombo.getItems().addAll(SehirVerileri.getIlceler(sehir));
                houseDistrictCombo.setDisable(false);
            } else {
                houseDistrictCombo.setDisable(true);
            }
            houseDistrictCombo.getSelectionModel().select(0);
        });

        houseRoomsCombo    = combo("1+0","1+1","2+0","2+1","3+1","3+2","4+1","4+2","5+1","5+2");
        houseBathroomsCombo= combo("Yok","1","2","3","4","5","6","6 Üzeri");
        houseAgeCombo      = combo("0 (Oturuma Hazır)","0 (Yapım Aşamasında)","1-5 arası","6-10 arası",
                                   "11-20 arası","21-30 arası","31-50 arası","51 ve üzeri");
        houseHeatingCombo  = combo("Yok","Kombi (Doğalgaz)","Merkezi","Soba","Klima","Elektrikli Isıtıcı");
        houseAreaField  = tf("Örn: 90");
        houseFloorField = tf("Örn: 3");

        houseEsyaliCheck  = cb("Eşyalı");
        houseAsansorCheck = cb("Asansör");
        houseOtoparkCheck = cb("Otopark");
        houseDenizCheck   = cb("Deniz Manzarası");
        houseDepremCheck  = cb("Deprem Sigortası");
        houseBalkonCheck  = cb("Balkon");
        houseKrediCheck   = cb("Krediye Uygun");

        GridPane g = panel4ColGrid();
        int r = 0;
        addRow(g, r++, "Konut Tipi:",  houseTypeCombo,     "Alan (m²):",  houseAreaField);
        addRow(g, r++, "İl:",          houseCityCombo,     "İlçe:",       houseDistrictCombo);
        addRow(g, r++, "Oda Sayısı:",  houseRoomsCombo,    "Banyo:",      houseBathroomsCombo);
        addRow(g, r++, "Bina Yaşı:",   houseAgeCombo,      "Kat:",        houseFloorField);
        addRow(g, r,   "Isıtma:",      houseHeatingCombo,  "",            new Label(""));

        HBox checkRow = new HBox(14, houseEsyaliCheck, houseAsansorCheck, houseOtoparkCheck,
                                     houseDenizCheck, houseDepremCheck, houseBalkonCheck, houseKrediCheck);
        checkRow.setAlignment(Pos.CENTER_LEFT);

        VBox box = panelBoxVBox("Konut Bilgileri");
        box.getChildren().addAll(g, checkRow);
        return box;
    }

    private Node buildBilgisayarPanel() {
        pcTypeCombo     = combo("Dizüstü", "Masaüstü");
        pcBrandCombo    = new ComboBox<>();
        pcBrandCombo.setMaxWidth(Double.MAX_VALUE);
        pcBrandCombo.getItems().add("Marka Seçiniz");
        pcBrandCombo.getItems().addAll(PcVerileri.getMarkalar());
        pcBrandCombo.getSelectionModel().select(0);

        pcModelCombo = new ComboBox<>();
        pcModelCombo.setMaxWidth(Double.MAX_VALUE);
        pcModelCombo.getItems().add("Model Seçiniz");
        pcModelCombo.getSelectionModel().select(0);
        pcModelCombo.setDisable(true);

        pcBrandCombo.setOnAction(e -> {
            String m = pcBrandCombo.getValue();
            pcModelCombo.getItems().clear();
            pcModelCombo.getItems().add("Model Seçiniz");
            if (m != null && !m.equals("Marka Seçiniz")) {
                pcModelCombo.getItems().addAll(PcVerileri.getModeller(m));
                pcModelCombo.setDisable(false);
            } else {
                pcModelCombo.setDisable(true);
            }
            pcModelCombo.getSelectionModel().select(0);
        });

        pcCpuBrandCombo = new ComboBox<>();
        pcCpuBrandCombo.setMaxWidth(Double.MAX_VALUE);
        pcCpuBrandCombo.getItems().add("Üretici Seçiniz");
        pcCpuBrandCombo.getItems().addAll(PcVerileri.getCpuMarkalar());
        pcCpuBrandCombo.getSelectionModel().select(0);

        pcCpuFamilyCombo = new ComboBox<>();
        pcCpuFamilyCombo.setMaxWidth(Double.MAX_VALUE);
        pcCpuFamilyCombo.getItems().add("Aile Seçiniz");
        pcCpuFamilyCombo.getSelectionModel().select(0);
        pcCpuFamilyCombo.setDisable(true);

        pcCpuGenCombo = new ComboBox<>();
        pcCpuGenCombo.setMaxWidth(Double.MAX_VALUE);
        pcCpuGenCombo.getItems().add("Nesil/Seri Seçiniz");
        pcCpuGenCombo.getSelectionModel().select(0);
        pcCpuGenCombo.setDisable(true);

        pcCpuBrandCombo.setOnAction(e -> {
            String cpuM = pcCpuBrandCombo.getValue();
            pcCpuFamilyCombo.getItems().clear();
            pcCpuFamilyCombo.getItems().add("Aile Seçiniz");
            pcCpuGenCombo.getItems().clear();
            pcCpuGenCombo.getItems().add("Nesil/Seri Seçiniz");
            if (cpuM != null && !cpuM.equals("Üretici Seçiniz")) {
                pcCpuFamilyCombo.getItems().addAll(PcVerileri.getCpuAileleri(cpuM));
                pcCpuFamilyCombo.setDisable(false);
                pcCpuGenCombo.getItems().addAll(PcVerileri.getCpuNesilleri(cpuM));
                pcCpuGenCombo.setDisable(false);
                if (cpuM.equals("Apple")) { pcCpuGenCombo.getSelectionModel().select(1); pcCpuGenCombo.setDisable(true); }
            } else {
                pcCpuFamilyCombo.setDisable(true);
                pcCpuGenCombo.setDisable(true);
            }
            pcCpuFamilyCombo.getSelectionModel().select(0);
            pcCpuGenCombo.getSelectionModel().select(0);
        });

        pcRamCombo        = combo("4","8","12","16","24","32","48","64","128");
        pcRamTypeCombo    = combo("DDR4","DDR5","LPDDR5 (Lehimli)");
        pcStorageCombo    = combo("128","256","512","1024 (1TB)","2048 (2TB)","4096 (4TB)");
        pcStorageTypeCombo= combo("Gen4/Gen5 NVMe SSD","Standart NVMe SSD","SATA SSD","HDD (Mekanik)");
        pcGpuCombo        = new ComboBox<>();
        pcGpuCombo.setMaxWidth(Double.MAX_VALUE);
        pcGpuCombo.getItems().addAll(PcVerileri.getEkranKartlari());
        pcGpuCombo.getSelectionModel().select(0);
        pcScreenCombo     = combo("Yok (Kasa)","13.3","14.0","15.6","16.1","17.3","18.0");
        pcAgeCombo        = combo("0","1","2","3","4","5+");

        pcBatterySlider   = new Slider(50, 100, 90);
        pcBatterySlider.setMajorTickUnit(10);
        pcBatteryLabel    = new Label("90%");
        pcBatterySlider.valueProperty().addListener((o, oldV, newV) ->
            pcBatteryLabel.setText(newV.intValue() + "%"));

        pcTypeCombo.setOnAction(e -> {
            boolean isDesktop = "Masaüstü".equals(pcTypeCombo.getValue());
            pcBatterySlider.setDisable(isDesktop);
            pcScreenCombo.setDisable(isDesktop);
            if (isDesktop) { pcBatterySlider.setValue(100); pcScreenCombo.getSelectionModel().select("Yok (Kasa)"); }
        });

        pcKozmetikCheck = cb("Kozmetik Hasar");
        pcGarantiCheck  = cb("Garantili");

        GridPane g = panel4ColGrid();
        int r = 0;
        addRow(g, r++, "Cihaz Tipi:",    pcTypeCombo,      "Marka:",           pcBrandCombo);
        addRow(g, r++, "Model Ailesi:",  pcModelCombo,     "Cihaz Yaşı (yıl):",pcAgeCombo);
        addRow(g, r++, "CPU Üretici:",   pcCpuBrandCombo,  "CPU Ailesi:",       pcCpuFamilyCombo);
        addRow(g, r++, "CPU Nesli:",     pcCpuGenCombo,    "Ekran Kartı:",      pcGpuCombo);
        addRow(g, r++, "RAM (GB):",      pcRamCombo,       "RAM Tipi:",         pcRamTypeCombo);
        addRow(g, r++, "Depolama (GB):", pcStorageCombo,   "Depolama Tipi:",    pcStorageTypeCombo);
        addRow(g, r,   "Ekran Boyutu:", pcScreenCombo,    "",                  new Label(""));

        HBox batRow = new HBox(10, new Label("Batarya Sağlığı:"), pcBatterySlider, pcBatteryLabel);
        batRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(pcBatterySlider, Priority.ALWAYS);
        HBox checkRow = new HBox(14, pcKozmetikCheck, pcGarantiCheck);

        VBox box = panelBoxVBox("Bilgisayar Bilgileri");
        box.getChildren().addAll(g, batRow, checkRow);
        return box;
    }

    private Node buildTelefonPanel() {
        phoneMarkaCombo = new ComboBox<>();
        phoneMarkaCombo.setMaxWidth(Double.MAX_VALUE);
        phoneMarkaCombo.getItems().add("Marka Seçiniz");
        phoneMarkaCombo.getItems().addAll(PhoneController.TELEFON_DB.keySet());
        phoneMarkaCombo.getSelectionModel().select(0);

        phoneModelCombo = new ComboBox<>();
        phoneModelCombo.setMaxWidth(Double.MAX_VALUE);
        phoneModelCombo.getItems().add("Model Seçiniz");
        phoneModelCombo.getSelectionModel().select(0);
        phoneModelCombo.setDisable(true);

        phoneArkaKameraLabel = new Label("—");
        phoneArkaKameraLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #3b82f6;");
        phoneOnKameraLabel = new Label("—");
        phoneOnKameraLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #3b82f6;");
        phoneEkranLabel = new Label("—");
        phoneEkranLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #3b82f6;");

        phoneMarkaCombo.setOnAction(e -> {
            String marka = phoneMarkaCombo.getValue();
            phoneModelCombo.getItems().clear();
            phoneModelCombo.getItems().add("Model Seçiniz");
            if (marka != null && !marka.equals("Marka Seçiniz")) {
                phoneModelCombo.getItems().addAll(PhoneController.TELEFON_DB.get(marka).keySet());
                phoneModelCombo.setDisable(false);
            } else {
                phoneModelCombo.setDisable(true);
            }
            phoneModelCombo.getSelectionModel().select(0);
            phoneArkaKameraLabel.setText("—");
            phoneOnKameraLabel.setText("—");
            phoneEkranLabel.setText("—");
            estimatedValueField.clear();
        });

        phoneModelCombo.setOnAction(e -> {
            String model = phoneModelCombo.getValue();
            if (model != null && !model.equals("Model Seçiniz")) {
                if (PhoneController.KAMERA_DB.containsKey(model)) {
                    int[] k = PhoneController.KAMERA_DB.get(model);
                    phoneArkaKameraLabel.setText(k[0] + " MP");
                    phoneOnKameraLabel.setText(k[1] + " MP");
                }
                phoneEkranLabel.setText(PhoneController.EKRAN_DB.getOrDefault(model, 6.1) + " inç");
            } else {
                phoneArkaKameraLabel.setText("—");
                phoneOnKameraLabel.setText("—");
                phoneEkranLabel.setText("—");
            }
            otomatikHesapla();
        });

        // Otomatik hesaplama — herhangi bir alan değişince
        phoneStorageCombo = new ComboBox<>();
        phoneStorageCombo.setMaxWidth(Double.MAX_VALUE);
        phoneStorageCombo.getItems().addAll(64, 128, 256, 512, 1024);
        phoneStorageCombo.getSelectionModel().select(1);

        phonePilSlider = new Slider(50, 100, 90);
        phonePilSlider.setMajorTickUnit(10);
        phonePilLabel  = new Label("90%");
        phonePilSlider.valueProperty().addListener((o, ov, nv) -> phonePilLabel.setText(nv.intValue() + "%"));

        phoneYasField = tf("Cihaz yaşı (ay)");

        phoneGarantiCheck  = cb("Garantili");
        phoneGarantiAyCombo = combo("1-3 ay kaldı","4-6 ay kaldı","7-12 ay kaldı","13-18 ay kaldı","19-24 ay kaldı","24+ ay kaldı");
        phoneGarantiAyCombo.setDisable(true);
        phoneGarantiCheck.selectedProperty().addListener((o, ov, nv) -> {
            phoneGarantiAyCombo.setDisable(!nv);
            if (!nv) phoneGarantiAyCombo.getSelectionModel().clearSelection();
        });

        phoneKutuCheck     = cb("Kutu/Fatura");
        phoneImeiCheck     = cb("İMEİ Kayıtlı");
        phoneImeiCheck.setSelected(true);
        phone5gCheck       = cb("5G");
        phoneHizliSarjCheck= cb("Hızlı Şarj");
        phoneHasarComboBox = new CheckComboBox<>();
        phoneHasarComboBox.getItems().addAll(
            "Kozmetik Hasar (Çizik/Çatlak)", "Ön Cam Kırık", "Arka Cam Kırık",
            "Ekran Değişimi Gördü", "Batarya Değişimi Gördü", "Kamera Değişimi Gördü",
            "Anakart Tamiri Gördü", "Su Hasarı Var"
        );
        phoneHasarComboBox.setMaxWidth(Double.MAX_VALUE);

        GridPane g = panel4ColGrid();
        int r = 0;
        addRow(g, r++, "Marka:",           phoneMarkaCombo,     "Model:",           phoneModelCombo);
        addRow(g, r++, "Depolama (GB):",   phoneStorageCombo,   "Cihaz Yaşı (ay):", phoneYasField);
        addRow(g, r++, "Arka Kamera (MP):", phoneArkaKameraLabel,"Ön Kamera (MP):",  phoneOnKameraLabel);
        addRow(g, r++, "Ekran Boyutu:",    phoneEkranLabel,     "Garanti Kalan:",   phoneGarantiAyCombo);

        HBox pilRow = new HBox(10, new Label("Pil Sağlığı:"), phonePilSlider, phonePilLabel);
        pilRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(phonePilSlider, Priority.ALWAYS);

        HBox checkRow1 = new HBox(12, phoneGarantiCheck, phoneKutuCheck, phoneImeiCheck, phone5gCheck, phoneHizliSarjCheck);
        HBox hasarRow = new HBox(10, new Label("Hasar/Tamir:"), phoneHasarComboBox);
        hasarRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        javafx.scene.layout.HBox.setHgrow(phoneHasarComboBox, javafx.scene.layout.Priority.ALWAYS);

        VBox box = panelBoxVBox("Telefon Bilgileri");
        box.getChildren().addAll(g, pilRow, checkRow1, hasarRow);

        // Otomatik hesaplama listener'ları — tüm alanlar oluşturulduktan sonra
        phoneStorageCombo.setOnAction(e -> otomatikHesapla());
        phonePilSlider.valueProperty().addListener((o, ov, nv) -> otomatikHesapla());
        phoneGarantiCheck.selectedProperty().addListener((o, ov, nv) -> otomatikHesapla());
        phoneGarantiAyCombo.setOnAction(e -> otomatikHesapla());
        phoneKutuCheck.selectedProperty().addListener((o, ov, nv) -> otomatikHesapla());
        phoneImeiCheck.selectedProperty().addListener((o, ov, nv) -> otomatikHesapla());
        phone5gCheck.selectedProperty().addListener((o, ov, nv) -> otomatikHesapla());
        phoneHizliSarjCheck.selectedProperty().addListener((o, ov, nv) -> otomatikHesapla());
        phoneHasarComboBox.getCheckModel().getCheckedItems().addListener((javafx.collections.ListChangeListener<String>) c -> otomatikHesapla());
        phoneYasField.textProperty().addListener((o, ov, nv) -> otomatikHesapla());

        return box;
    }

    // -------------------------------------------------------------------------
    // TAHMİNİ DEĞER HESAPLAMA
    // -------------------------------------------------------------------------

    @FXML
    protected void onHesaplaClick() {
        try {
            double sonuc = switch (categoryComboBox.getValue()) {
                case "Araba"      -> hesaplaAraba();
                case "Konut"      -> hesaplaKonut();
                case "Bilgisayar" -> hesaplaBilgisayar();
                case "Telefon"    -> hesaplaTelefon();
                default -> 0;
            };
            if (sonuc > 0) {
                estimatedValueField.setText(String.format("%.0f", sonuc));
                estimatedValueField.setStyle("-fx-border-color: #27ae60; -fx-border-width: 2px;");
            }
        } catch (Exception e) {
            ilanFormErrorLabel.setText("Hesaplama için tüm zorunlu alanları doldurun.");
            ilanFormErrorLabel.setVisible(true);
        }
    }

    private void otomatikHesapla() {
        if (!"Telefon".equals(categoryComboBox.getValue())) return;
        try {
            if (phoneMarkaCombo.getValue() == null || phoneMarkaCombo.getValue().equals("Marka Seçiniz")) return;
            if (phoneModelCombo.getValue() == null || phoneModelCombo.getValue().equals("Model Seçiniz")) return;
            if (phoneYasField.getText() == null || phoneYasField.getText().trim().isEmpty()) return;
            Integer.parseInt(phoneYasField.getText().trim());
            double sonuc = hesaplaTelefon();
            if (sonuc > 0) {
                estimatedValueField.setText(String.format("%.0f", sonuc));
                estimatedValueField.setStyle("-fx-border-color: #27ae60; -fx-border-width: 2px;");
            }
        } catch (NumberFormatException ignored) {
        } catch (Exception ignored) {}
    }

    private double hesaplaAraba() {
        Car car = new Car(
            "ID-" + System.currentTimeMillis(),
            carBrandCombo.getValue(),
            carModelCombo.getValue(),
            Integer.parseInt(carYearCombo.getValue()),
            carYakitCombo.getValue(),
            Integer.parseInt(carKmField.getText().trim()),
            carVitesCombo.getValue(),
            CarVerileri.tramerDeger(carTramerCombo.getValue()),
            CarVerileri.parcaDeger(carHasarCombo.getValue()),
            carKasaCombo.getValue(),
            carMotorCombo.getValue(),
            carCekisCombo.getValue()
        );
        return new CarPricingEngine().tahminiDegerHesapla(car);
    }

    private double hesaplaKonut() {
        String odaSecimi = houseRoomsCombo.getValue();
        String[] p = odaSecimi.split("\\+");
        int odaSayisi = Integer.parseInt(p[0]) + Integer.parseInt(p[1]);

        String banyoStr = houseBathroomsCombo.getValue();
        int banyo = banyoStr.equals("Yok") ? 0 : banyoStr.equals("6 Üzeri") ? 7 : Integer.parseInt(banyoStr);

        String yasStr = houseAgeCombo.getValue();
        int yas = switch (yasStr) {
            case "0 (Yapım Aşamasında)" -> -1;
            case "0 (Oturuma Hazır)"    ->  0;
            case "1-5 arası"            ->  3;
            case "6-10 arası"           ->  8;
            case "11-20 arası"          -> 15;
            case "21-30 arası"          -> 25;
            case "31-50 arası"          -> 41;
            default                     -> 55;
        };

        House house = new House(
            "ID-" + System.currentTimeMillis(),
            houseTypeCombo.getValue(),
            houseCityCombo.getValue(),
            houseDistrictCombo.getValue(),
            Double.parseDouble(houseAreaField.getText().trim()),
            odaSayisi, banyo, yas,
            Integer.parseInt(houseFloorField.getText().trim()),
            houseEsyaliCheck.isSelected(),
            houseAsansorCheck.isSelected(),
            houseOtoparkCheck.isSelected(),
            houseDenizCheck.isSelected(),
            houseDepremCheck.isSelected(),
            houseBalkonCheck.isSelected(),
            houseKrediCheck.isSelected(),
            houseHeatingCombo.getValue()
        );
        return new HousePricingEngine().tahminiDegerHesapla(house);
    }

    private double hesaplaBilgisayar() {
        int nesil = 0;
        String nesilStr = pcCpuGenCombo.getValue();
        if (nesilStr != null && nesilStr.matches(".*\\d.*")) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\d+").matcher(nesilStr);
            if (m.find()) nesil = Integer.parseInt(m.group());
        }
        double ekran = 0.0;
        String ekranStr = pcScreenCombo.getValue();
        if (!pcScreenCombo.isDisable() && ekranStr != null && !ekranStr.equals("Yok (Kasa)")) {
            ekran = Double.parseDouble(ekranStr.split(" ")[0]);
        }
        int depolama = Integer.parseInt(pcStorageCombo.getValue().split(" ")[0]);
        int yas = Integer.parseInt(pcAgeCombo.getValue().replace("+", ""));

        Pc pc = new Pc(
            "PC-" + System.currentTimeMillis(),
            pcTypeCombo.getValue(),
            pcBrandCombo.getValue(),
            pcModelCombo.getValue(),
            pcCpuBrandCombo.getValue(),
            pcCpuFamilyCombo.getValue(),
            nesil,
            Integer.parseInt(pcRamCombo.getValue()),
            pcRamTypeCombo.getValue(),
            pcGpuCombo.getValue(),
            pcStorageTypeCombo.getValue(),
            depolama, ekran, yas,
            (int) pcBatterySlider.getValue(),
            pcKozmetikCheck.isSelected(),
            pcGarantiCheck.isSelected()
        );
        return new PcPricingEngine().tahminiDegerHesapla(pc);
    }

    private double hesaplaTelefon() {
        String marka = phoneMarkaCombo.getValue();
        String model = phoneModelCombo.getValue();
        if (marka == null || marka.equals("Marka Seçiniz") || model == null || model.equals("Model Seçiniz"))
            throw new IllegalArgumentException("Marka ve model seçiniz");

        int yasAy = Integer.parseInt(phoneYasField.getText().trim());

        int kalanGarantiAy = 0;
        if (phoneGarantiCheck.isSelected() && phoneGarantiAyCombo.getValue() != null) {
            String g = phoneGarantiAyCombo.getValue();
            if      (g.startsWith("1-3"))  kalanGarantiAy = 2;
            else if (g.startsWith("4-6"))  kalanGarantiAy = 5;
            else if (g.startsWith("7-12")) kalanGarantiAy = 10;
            else if (g.startsWith("13-18"))kalanGarantiAy = 15;
            else if (g.startsWith("19-24"))kalanGarantiAy = 21;
            else if (g.startsWith("24+"))  kalanGarantiAy = 27;
        }

        int arkaMP = PhoneController.KAMERA_DB.containsKey(model) ? PhoneController.KAMERA_DB.get(model)[0] : 50;
        int onMP   = PhoneController.KAMERA_DB.containsKey(model) ? PhoneController.KAMERA_DB.get(model)[1] : 12;
        double ekran = PhoneController.EKRAN_DB.getOrDefault(model, 6.1);
        double tabanFiyat = PhoneController.TELEFON_DB.get(marka).get(model);

        Phone telefon = new Phone(
            marka, model,
            phoneStorageCombo.getValue(),
            (int) phonePilSlider.getValue(),
            yasAy,
            phoneGarantiCheck.isSelected(),
            phoneKutuCheck.isSelected(),
            phoneHasarComboBox.getCheckModel().getCheckedItems().stream()
                    .anyMatch(s -> s.contains("Kozmetik") || s.contains("Cam") || s.contains("Ekran")),
            phoneHasarComboBox.getCheckModel().getCheckedItems().stream()
                    .anyMatch(s -> s.contains("Değişimi") || s.contains("Tamiri") || s.contains("Su")),
            phoneImeiCheck.isSelected(),
            ekran, arkaMP, onMP
        );
        return new PhonePricingEngine().tahminiDegerHesapla(telefon, tabanFiyat,
            0.0, phone5gCheck.isSelected(), phoneHizliSarjCheck.isSelected(),
            arkaMP, onMP, kalanGarantiAy);
    }

    // -------------------------------------------------------------------------
    // FOTOĞRAF
    // -------------------------------------------------------------------------

    @FXML
    protected void onFotoEkleClick() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Fotoğraf Seç");
        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Resim", "*.png","*.jpg","*.jpeg","*.gif","*.bmp"));
        Stage stage = (Stage) titleField.getScene().getWindow();
        List<File> secilen = chooser.showOpenMultipleDialog(stage);
        if (secilen == null) return;

        for (File f : secilen) {
            String savedPath = copyToAppDir(f);
            seciliFotograflar.add(savedPath);
            try {
                ImageView thumb = new ImageView(new Image(new File(savedPath).toURI().toString()));
                thumb.setFitWidth(80); thumb.setFitHeight(60); thumb.setPreserveRatio(true);
                photoPreviewBox.getChildren().add(thumb);
            } catch (Exception ignored) {}
        }
        photoCountLabel.setText(seciliFotograflar.size() + " fotoğraf seçildi");
    }

    // -------------------------------------------------------------------------
    // İLAN VER / TEMİZLE
    // -------------------------------------------------------------------------

    @FXML
    protected void onIlanVerClick() {
        ilanFormErrorLabel.setVisible(false);
        estimatedValueField.setStyle("");

        if (!com.example.valuwise.service.SessionManager.getInstance().isLoggedIn()) {
            ilanFormErrorLabel.setText("İlan vermek için önce giriş yapmanız gerekmektedir.");
            ilanFormErrorLabel.setVisible(true);
            return;
        }

        String baslik  = titleField.getText().trim();
        String iletisim= contactField.getText().trim();
        String fiyatStr= priceField.getText().trim().replaceAll("[^0-9.]", "");

        if (baslik.isEmpty() || iletisim.isEmpty() || fiyatStr.isEmpty()) {
            ilanFormErrorLabel.setText("Başlık, fiyat ve iletişim alanları zorunludur.");
            ilanFormErrorLabel.setVisible(true);
            return;
        }

        double fiyat;
        try { fiyat = Double.parseDouble(fiyatStr); }
        catch (NumberFormatException e) {
            ilanFormErrorLabel.setText("Geçerli bir fiyat giriniz.");
            ilanFormErrorLabel.setVisible(true);
            return;
        }

        double tahmin = 0;
        String tahminStr = estimatedValueField.getText().trim().replaceAll("[^0-9.]", "");
        if (!tahminStr.isEmpty()) {
            try { tahmin = Double.parseDouble(tahminStr); } catch (NumberFormatException ignored) {}
        }

        Listing ilan = new Listing("ILN-" + System.currentTimeMillis(),
            categoryComboBox.getValue(), baslik, descriptionArea.getText().trim(),
            fiyat, iletisim, tahmin);
        for (String yol : seciliFotograflar) ilan.fotografEkle(yol);
        collectDetaylar(ilan);

        ListingService.getInstance().ilanEkle(ilan);
        formTemizle();
        refreshIlanlar(filterComboBox.getValue());
        marketplaceTabPane.getSelectionModel().select(1);
    }

    @FXML
    protected void onFormTemizleClick() { formTemizle(); }

    private void formTemizle() {
        titleField.clear();
        categoryComboBox.getSelectionModel().select(0);
        priceField.clear();
        contactField.clear();
        descriptionArea.clear();
        estimatedValueField.clear();
        estimatedValueField.setStyle("");
        seciliFotograflar.clear();
        photoPreviewBox.getChildren().clear();
        photoCountLabel.setText("(Henüz fotoğraf eklenmedi)");
        ilanFormErrorLabel.setVisible(false);
        onKategoriDegisti();
    }

    // -------------------------------------------------------------------------
    // İLAN LİSTESİ
    // -------------------------------------------------------------------------

    private void refreshIlanlar(String filtre) {
        ilanlarVBox.getChildren().clear();
        List<Listing> liste = ListingService.getInstance().getIlanlarByKategori(filtre);
        ilanSayisiLabel.setText("(" + liste.size() + " ilan)");
        if (liste.isEmpty()) {
            Label bos = new Label("Henüz ilan yok. Yukarıdan ilk ilanınızı verin!");
            bos.setStyle("-fx-text-fill: #95a5a6; -fx-font-style: italic; -fx-padding: 20;");
            ilanlarVBox.getChildren().add(bos);
        } else {
            for (Listing ilan : liste) ilanlarVBox.getChildren().add(createIlanCard(ilan));
        }
    }

    private Node createIlanCard(Listing ilan) {
        HBox kart = new HBox(12);
        kart.setPadding(new Insets(12));
        kart.setMaxWidth(Double.MAX_VALUE);
        String normalStyle = "-fx-background-color: white; -fx-border-color: #dfe6e9; -fx-border-radius: 8; " +
                             "-fx-background-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 6, 0, 0, 2); -fx-cursor: hand;";
        String hoverStyle  = "-fx-background-color: #f0f7ff; -fx-border-color: #3498db; -fx-border-radius: 8; " +
                             "-fx-background-radius: 8; -fx-effect: dropshadow(gaussian, rgba(52,152,219,0.25), 8, 0, 0, 3); -fx-cursor: hand;";
        kart.setStyle(normalStyle);
        kart.setOnMouseEntered(e -> kart.setStyle(hoverStyle));
        kart.setOnMouseExited(e -> kart.setStyle(normalStyle));
        kart.setOnMouseClicked(e -> showIlanDetay(ilan));

        if (!ilan.getFotografYollari().isEmpty()) {
            try {
                File f = new File(ilan.getFotografYollari().get(0));
                if (f.exists()) {
                    ImageView iv = new ImageView(new Image(f.toURI().toString()));
                    iv.setFitWidth(130); iv.setFitHeight(95); iv.setPreserveRatio(true);
                    kart.getChildren().add(iv);
                } else { kart.getChildren().add(photoPlaceholder()); }
            } catch (Exception e) { kart.getChildren().add(photoPlaceholder()); }
        } else { kart.getChildren().add(photoPlaceholder()); }

        VBox detaylar = new VBox(5);
        HBox.setHgrow(detaylar, Priority.ALWAYS);

        HBox baslikRow = new HBox(8);
        baslikRow.setAlignment(Pos.CENTER_LEFT);
        Label baslikLbl = new Label(ilan.getBaslik());
        baslikLbl.setStyle("-fx-font-size: 15; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        Label katTag = new Label(ilan.getKategori());
        katTag.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 2 10; -fx-background-radius: 10; -fx-font-size: 11;");
        baslikRow.getChildren().addAll(baslikLbl, katTag);

        String ozet = ilan.getAciklama().isEmpty() ? "(Açıklama yok)"
                    : ilan.getAciklama().length() > 110 ? ilan.getAciklama().substring(0, 110) + "..."
                    : ilan.getAciklama();
        Label aciklama = new Label(ozet);
        aciklama.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12;");
        aciklama.setWrapText(true);

        HBox fiyatRow = new HBox(20);
        Label fiyatLbl = new Label(String.format("Satış: %,.0f ₺", ilan.getFiyat()));
        fiyatLbl.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold; -fx-font-size: 14;");
        Label tahminLbl = ilan.getTahminiDeger() > 0
            ? new Label(String.format("Tahmini: %,.0f ₺", ilan.getTahminiDeger()))
            : new Label("Tahmini değer girilmedi");
        tahminLbl.setStyle("-fx-text-fill: #e67e22; -fx-font-size: 12;");
        fiyatRow.getChildren().addAll(fiyatLbl, tahminLbl);

        Label iletisim = new Label("📞  " + ilan.getIletisim());
        iletisim.setStyle("-fx-text-fill: #555; -fx-font-size: 12;");
        Label tarih = new Label("🕐  " + ilan.getTarihStr());
        tarih.setStyle("-fx-text-fill: #aaa; -fx-font-size: 11;");

        detaylar.getChildren().addAll(baslikRow, aciklama, fiyatRow, iletisim, tarih);

        VBox sagPanel = new VBox(6);
        sagPanel.setAlignment(Pos.TOP_RIGHT);
        if (!ilan.getFotografYollari().isEmpty()) {
            Label fotoCnt = new Label("📷  " + ilan.getFotografYollari().size() + " fotoğraf");
            fotoCnt.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11;");
            sagPanel.getChildren().add(fotoCnt);
        }
        Button silBtn = new Button("✕  Sil");
        silBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-background-radius: 6; -fx-cursor: hand;");
        silBtn.setOnAction(e -> { ListingService.getInstance().ilanSil(ilan.getId()); refreshIlanlar(filterComboBox.getValue()); });
        silBtn.setOnMouseClicked(MouseEvent::consume);
        sagPanel.getChildren().add(silBtn);

        kart.getChildren().addAll(detaylar, sagPanel);
        return kart;
    }

    // -------------------------------------------------------------------------
    // DETAY TOPLAMA & GÖSTERME
    // -------------------------------------------------------------------------

    private void collectDetaylar(Listing ilan) {
        Map<String, String> d = new LinkedHashMap<>();
        switch (ilan.getKategori()) {
            case "Araba" -> {
                d.put("Marka",            carBrandCombo.getValue());
                d.put("Model",            carModelCombo.getValue());
                d.put("Model Yılı",       carYearCombo.getValue());
                d.put("Kasa Tipi",        carKasaCombo.getValue());
                d.put("Kilometre",        carKmField.getText().trim() + " km");
                d.put("Yakıt Tipi",       carYakitCombo.getValue());
                d.put("Vites Tipi",       carVitesCombo.getValue());
                d.put("Motor Hacmi",      carMotorCombo.getValue() + " L");
                d.put("Çekiş",            carCekisCombo.getValue());
                d.put("Tramer Kaydı",     carTramerCombo.getValue());
                d.put("Boyalı / Değişen", carHasarCombo.getValue());
            }
            case "Konut" -> {
                d.put("Konut Tipi",  houseTypeCombo.getValue());
                d.put("İl",          houseCityCombo.getValue());
                d.put("İlçe",        houseDistrictCombo.getValue());
                d.put("Alan",        houseAreaField.getText().trim() + " m²");
                d.put("Oda Sayısı",  houseRoomsCombo.getValue());
                d.put("Banyo",       houseBathroomsCombo.getValue());
                d.put("Bina Yaşı",   houseAgeCombo.getValue());
                d.put("Kat",         houseFloorField.getText().trim());
                d.put("Isıtma",      houseHeatingCombo.getValue());
                List<String> ozl = new ArrayList<>();
                if (houseEsyaliCheck.isSelected())  ozl.add("Eşyalı");
                if (houseAsansorCheck.isSelected())  ozl.add("Asansör");
                if (houseOtoparkCheck.isSelected())  ozl.add("Otopark");
                if (houseDenizCheck.isSelected())    ozl.add("Deniz Manzarası");
                if (houseDepremCheck.isSelected())   ozl.add("Deprem Sigortası");
                if (houseBalkonCheck.isSelected())   ozl.add("Balkon");
                if (houseKrediCheck.isSelected())    ozl.add("Krediye Uygun");
                if (!ozl.isEmpty()) d.put("Özellikler", String.join(", ", ozl));
            }
            case "Bilgisayar" -> {
                d.put("Cihaz Tipi",    pcTypeCombo.getValue());
                d.put("Marka",         pcBrandCombo.getValue());
                d.put("Model Ailesi",  pcModelCombo.getValue());
                d.put("CPU Üretici",   pcCpuBrandCombo.getValue());
                d.put("CPU Ailesi",    pcCpuFamilyCombo.getValue());
                d.put("CPU Nesli",     pcCpuGenCombo.getValue());
                d.put("RAM",           pcRamCombo.getValue() + " GB — " + pcRamTypeCombo.getValue());
                d.put("Depolama",      pcStorageCombo.getValue() + " — " + pcStorageTypeCombo.getValue());
                d.put("Ekran Kartı",   pcGpuCombo.getValue());
                d.put("Ekran Boyutu",  pcScreenCombo.getValue());
                d.put("Cihaz Yaşı",    pcAgeCombo.getValue() + " yıl");
                d.put("Batarya",       (int) pcBatterySlider.getValue() + "%");
                List<String> ozl = new ArrayList<>();
                if (pcKozmetikCheck.isSelected()) ozl.add("Kozmetik Hasar");
                if (pcGarantiCheck.isSelected())  ozl.add("Garantili");
                if (!ozl.isEmpty()) d.put("Diğer", String.join(", ", ozl));
            }
            case "Telefon" -> {
                d.put("Marka",       phoneMarkaCombo.getValue());
                d.put("Model",       phoneModelCombo.getValue());
                d.put("Depolama",    phoneStorageCombo.getValue() + " GB");
                d.put("Cihaz Yaşı", phoneYasField.getText().trim() + " ay");
                d.put("Pil Sağlığı", (int) phonePilSlider.getValue() + "%");
                List<String> ozl = new ArrayList<>();
                if (phoneGarantiCheck.isSelected()) {
                    String ay = phoneGarantiAyCombo.getValue() != null ? " (" + phoneGarantiAyCombo.getValue() + ")" : "";
                    ozl.add("Garantili" + ay);
                }
                if (phoneKutuCheck.isSelected())      ozl.add("Kutu/Fatura");
                if (phoneImeiCheck.isSelected())       ozl.add("İMEİ Kayıtlı");
                if (phone5gCheck.isSelected())         ozl.add("5G");
                if (phoneHizliSarjCheck.isSelected())  ozl.add("Hızlı Şarj");
                phoneHasarComboBox.getCheckModel().getCheckedItems().forEach(ozl::add);
                if (!ozl.isEmpty()) d.put("Özellikler", String.join(", ", ozl));
            }
        }
        d.forEach(ilan::detayEkle);
    }

    private void showIlanDetay(Listing ilan) {
        detayIcerik.getChildren().clear();
        detayBaslikLabel.setText(ilan.getBaslik());

        // — Başlık + kategori —
        HBox baslikRow = new HBox(10);
        baslikRow.setAlignment(Pos.CENTER_LEFT);
        Label baslikLbl = new Label(ilan.getBaslik());
        baslikLbl.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        baslikLbl.setWrapText(true);
        HBox.setHgrow(baslikLbl, Priority.ALWAYS);
        Label katTag = new Label(ilan.getKategori());
        katTag.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 4 14; -fx-background-radius: 12; -fx-font-size: 12;");
        baslikRow.getChildren().addAll(baslikLbl, katTag);

        // — Fiyat & tahmini değer —
        HBox fiyatRow = new HBox(24);
        fiyatRow.setAlignment(Pos.CENTER_LEFT);
        Label fiyatLbl = new Label(String.format("Satış Fiyatı: %,.0f ₺", ilan.getFiyat()));
        fiyatLbl.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #27ae60;");
        Label tahminLbl = ilan.getTahminiDeger() > 0
            ? new Label(String.format("Tahmini Değer: %,.0f ₺", ilan.getTahminiDeger()))
            : new Label("Tahmini değer girilmedi");
        tahminLbl.setStyle("-fx-font-size: 13; -fx-text-fill: #e67e22;");
        fiyatRow.getChildren().addAll(fiyatLbl, tahminLbl);

        // — Kategori detayları —
        GridPane detayGrid = new GridPane();
        detayGrid.setHgap(16);
        detayGrid.setVgap(8);
        detayGrid.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 8; -fx-padding: 14;");
        ColumnConstraints cc0 = new ColumnConstraints(); cc0.setPrefWidth(160); cc0.setMinWidth(120);
        ColumnConstraints cc1 = new ColumnConstraints(); cc1.setHgrow(Priority.ALWAYS);
        detayGrid.getColumnConstraints().addAll(cc0, cc1);
        int r = 0;
        for (Map.Entry<String, String> entry : ilan.getDetaylar().entrySet()) {
            Label key = new Label(entry.getKey() + ":");
            key.setStyle("-fx-text-fill: #7f8c8d; -fx-font-weight: bold;");
            Label val = new Label(entry.getValue());
            val.setStyle("-fx-text-fill: #2c3e50;");
            val.setWrapText(true);
            detayGrid.add(key, 0, r);
            detayGrid.add(val, 1, r);
            r++;
        }

        // — Açıklama —
        VBox aciklamaBox = new VBox(6);
        if (!ilan.getAciklama().isEmpty()) {
            Label aciklamaBaslik = new Label("Açıklama");
            aciklamaBaslik.setStyle("-fx-font-weight: bold; -fx-text-fill: #7f8c8d;");
            Label aciklamaLbl = new Label(ilan.getAciklama());
            aciklamaLbl.setWrapText(true);
            aciklamaLbl.setStyle("-fx-text-fill: #2c3e50; -fx-background-color: #f8f9fa; -fx-background-radius: 8; -fx-padding: 10;");
            aciklamaBox.getChildren().addAll(aciklamaBaslik, aciklamaLbl);
        }

        // — İletişim & tarih —
        HBox iletisimRow = new HBox(20);
        Label iletisimLbl = new Label("📞  " + ilan.getIletisim());
        iletisimLbl.setStyle("-fx-text-fill: #555; -fx-font-size: 13;");
        Label tarihLbl = new Label("🕐  " + ilan.getTarihStr());
        tarihLbl.setStyle("-fx-text-fill: #aaa; -fx-font-size: 12;");
        iletisimRow.getChildren().addAll(iletisimLbl, tarihLbl);

        // — Fotoğraflar —
        VBox fotografSection = new VBox(10);
        if (!ilan.getFotografYollari().isEmpty()) {
            Label fotoBaslik = new Label("Fotoğraflar (" + ilan.getFotografYollari().size() + ")");
            fotoBaslik.setStyle("-fx-font-weight: bold; -fx-text-fill: #7f8c8d;");
            FlowPane fotografPane = new FlowPane(12, 12);
            fotografPane.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 8; -fx-padding: 12;");
            for (String yol : ilan.getFotografYollari()) {
                try {
                    File f = new File(yol);
                    if (f.exists()) {
                        ImageView iv = new ImageView(new Image(f.toURI().toString()));
                        iv.setFitWidth(180); iv.setFitHeight(135); iv.setPreserveRatio(true);
                        iv.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 6, 0, 0, 2); -fx-cursor: hand;");
                        iv.setOnMouseClicked(ev -> showFullPhoto(f));
                        fotografPane.getChildren().add(iv);
                    } else {
                        Label missing = new Label("📷\nDosya\nBulunamadı");
                        missing.setPrefSize(180, 135);
                        missing.setAlignment(Pos.CENTER);
                        missing.setStyle("-fx-background-color: #ecf0f1; -fx-text-fill: #bdc3c7; -fx-background-radius: 6; -fx-text-alignment: center;");
                        fotografPane.getChildren().add(missing);
                    }
                } catch (Exception ignored) {}
            }
            fotografSection.getChildren().addAll(fotoBaslik, fotografPane);
        }

        Separator sep = new Separator();
        detayIcerik.getChildren().addAll(baslikRow, fiyatRow, sep);
        if (!ilan.getDetaylar().isEmpty()) detayIcerik.getChildren().add(detayGrid);
        if (!aciklamaBox.getChildren().isEmpty()) detayIcerik.getChildren().add(aciklamaBox);
        detayIcerik.getChildren().add(iletisimRow);
        if (!fotografSection.getChildren().isEmpty()) detayIcerik.getChildren().add(fotografSection);

        ilanListesiView.setVisible(false);
        ilanListesiView.setManaged(false);
        detayView.setVisible(true);
        detayView.setManaged(true);
    }

    @FXML
    protected void onGeriClick() {
        detayView.setVisible(false);
        detayView.setManaged(false);
        ilanListesiView.setVisible(true);
        ilanListesiView.setManaged(true);
    }

    // -------------------------------------------------------------------------
    // YARDIMCI METODLAR
    // -------------------------------------------------------------------------

    private TextField tf(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        return f;
    }

    @SuppressWarnings("unchecked")
    private ComboBox<String> combo(String... items) {
        ComboBox<String> c = new ComboBox<>();
        c.setMaxWidth(Double.MAX_VALUE);
        c.getItems().addAll(items);
        c.getSelectionModel().select(0);
        return c;
    }

    private ComboBox<String> comboWithPrompt(String prompt, java.util.List<String> items) {
        ComboBox<String> c = new ComboBox<>();
        c.setMaxWidth(Double.MAX_VALUE);
        c.getItems().add(prompt);
        c.getItems().addAll(items);
        c.getSelectionModel().select(0);
        return c;
    }

    private CheckBox cb(String text) { return new CheckBox(text); }

    private GridPane panel4ColGrid() {
        GridPane g = new GridPane();
        g.setHgap(12); g.setVgap(8);
        ColumnConstraints c0 = new ColumnConstraints(); c0.setPrefWidth(130); c0.setMinWidth(100);
        ColumnConstraints c1 = new ColumnConstraints(); c1.setHgrow(Priority.ALWAYS);
        ColumnConstraints c2 = new ColumnConstraints(); c2.setPrefWidth(130); c2.setMinWidth(100);
        ColumnConstraints c3 = new ColumnConstraints(); c3.setHgrow(Priority.ALWAYS);
        g.getColumnConstraints().addAll(c0, c1, c2, c3);
        return g;
    }

    private void addRow(GridPane g, int row, String lbl1, Node ctrl1, String lbl2, Node ctrl2) {
        Label l1 = new Label(lbl1);
        l1.setStyle("-fx-text-fill: #2c3e50;");
        g.add(l1, 0, row);
        g.add(ctrl1, 1, row);
        if (!lbl2.isEmpty()) {
            Label l2 = new Label(lbl2);
            l2.setStyle("-fx-text-fill: #2c3e50;");
            g.add(l2, 2, row);
        }
        g.add(ctrl2, 3, row);
    }

    private VBox panelBoxVBox(String baslik) {
        Label header = new Label(baslik);
        header.setStyle("-fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #2c3e50;");
        VBox box = new VBox(8);
        box.setPadding(new Insets(10, 0, 4, 0));
        box.setStyle("-fx-border-color: #d5e8d4; -fx-border-width: 1 0 0 0;");
        box.getChildren().add(header);
        return box;
    }

    private Node panelBox(String baslik, GridPane grid) {
        VBox box = panelBoxVBox(baslik);
        box.getChildren().add(grid);
        return box;
    }

    private Label photoPlaceholder() {
        Label lbl = new Label("📷\nFotoğraf\nYok");
        lbl.setPrefSize(130, 95);
        lbl.setAlignment(Pos.CENTER);
        lbl.setStyle("-fx-background-color: #ecf0f1; -fx-text-fill: #95a5a6; -fx-background-radius: 6; -fx-text-alignment: center;");
        return lbl;
    }

    private void showFullPhoto(File f) {
        try {
            Stage photoStage = new Stage();
            photoStage.setTitle(f.getName());
            photoStage.initModality(Modality.APPLICATION_MODAL);
            Image img = new Image(f.toURI().toString());
            ImageView iv = new ImageView(img);
            iv.setPreserveRatio(true);
            double maxW = Math.min(img.getWidth(), 1000);
            double maxH = Math.min(img.getHeight(), 700);
            iv.setFitWidth(maxW);
            iv.setFitHeight(maxH);
            StackPane pane = new StackPane(iv);
            pane.setStyle("-fx-background-color: #1a1a2e;");
            pane.setOnMouseClicked(e -> photoStage.close());
            photoStage.setScene(new Scene(pane));
            photoStage.show();
        } catch (Exception ignored) {}
    }

    private String copyToAppDir(File source) {
        try {
            File dir = new File(System.getProperty("user.home") + File.separator + ".valuwise" + File.separator + "photos");
            if (!dir.exists()) dir.mkdirs();
            String name = source.getName();
            String ext = name.contains(".") ? name.substring(name.lastIndexOf('.')) : ".jpg";
            File dest = new File(dir, UUID.randomUUID().toString() + ext);
            Files.copy(source.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return dest.getAbsolutePath();
        } catch (Exception e) {
            return source.getAbsolutePath();
        }
    }
}
