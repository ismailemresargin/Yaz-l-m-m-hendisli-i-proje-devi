package com.example.valuwise.controller;

import com.example.valuwise.model.Car;
import com.example.valuwise.service.pricing.CarPricingEngine;
import com.example.valuwise.util.CarVerileri;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

public class CarController {

    @FXML private ComboBox<String> carBrandCombo;
    @FXML private ComboBox<String> carModelCombo;
    @FXML private ComboBox<String> carYearCombo;
    @FXML private ComboBox<String> carKasaCombo;
    @FXML private ComboBox<String> carKmCombo;
    @FXML private ComboBox<String> carYakitCombo;
    @FXML private ComboBox<String> carVitesCombo;
    @FXML private ComboBox<String> carMotorCombo;
    @FXML private ComboBox<String> carCekisCombo;
    @FXML private ComboBox<String> carRenkCombo;
    @FXML private ComboBox<String> carTramerCombo;
    @FXML private ComboBox<String> carHasarCombo;
    @FXML private Label carResultLabel;
    @FXML private ComboBox<String> arabaGecmisComboBox;

    @FXML
    public void initialize() {
        carBrandCombo.getItems().add("Marka Seçiniz");
        carBrandCombo.getItems().addAll(CarVerileri.getMarkalar());
        carBrandCombo.getSelectionModel().select(0);

        carModelCombo.getItems().add("Model Seçiniz");
        carModelCombo.getSelectionModel().select(0);
        carModelCombo.setDisable(true);

        carBrandCombo.setOnAction(e -> {
            String marka = carBrandCombo.getValue();
            carModelCombo.getItems().clear();
            carModelCombo.getItems().add("Model Seçiniz");
            if (marka != null && !marka.equals("Marka Seçiniz")) {
                carModelCombo.getItems().addAll(CarVerileri.getModeller(marka));
                carModelCombo.setDisable(false);
            } else {
                carModelCombo.setDisable(true);
            }
            carModelCombo.getSelectionModel().select(0);
        });

        carYearCombo.getItems().add("Yıl Seçiniz");
        carYearCombo.getItems().addAll(CarVerileri.getYillar());
        carYearCombo.getSelectionModel().select(0);

        carKasaCombo.getItems().add("Kasa Tipi Seçiniz");
        carKasaCombo.getItems().addAll(CarVerileri.getKasaTipleri());
        carKasaCombo.getSelectionModel().select(0);

        carKmCombo.getItems().add("Kilometre Seçiniz");
        carKmCombo.getItems().addAll(CarVerileri.getKmAraliklari());
        carKmCombo.getSelectionModel().select(0);

        carYakitCombo.getItems().add("Yakıt Tipi Seçiniz");
        carYakitCombo.getItems().addAll("Benzin", "Dizel", "LPG", "Hibrit", "Elektrik");
        carYakitCombo.getSelectionModel().select(0);

        carVitesCombo.getItems().add("Vites Tipi Seçiniz");
        carVitesCombo.getItems().addAll("Manuel", "Otomatik", "Yarı Otomatik");
        carVitesCombo.getSelectionModel().select(0);

        carMotorCombo.getItems().add("Motor Hacmi Seçiniz");
        carMotorCombo.getItems().addAll(CarVerileri.getMotorHacmi());
        carMotorCombo.getSelectionModel().select(0);

        carCekisCombo.getItems().add("Çekiş Seçiniz");
        carCekisCombo.getItems().addAll(CarVerileri.getCekisSecenekleri());
        carCekisCombo.getSelectionModel().select(0);

        carRenkCombo.getItems().add("Renk Seçiniz");
        carRenkCombo.getItems().addAll(CarVerileri.getRenkler());
        carRenkCombo.getSelectionModel().select(0);

        carTramerCombo.getItems().add("Tramer Seçiniz");
        carTramerCombo.getItems().addAll(CarVerileri.getTramerAraliklari());
        carTramerCombo.getSelectionModel().select(0);

        carHasarCombo.getItems().add("Boyalı / Değişen Seçiniz");
        carHasarCombo.getItems().addAll(CarVerileri.getDegisenParca());
        carHasarCombo.getSelectionModel().select(0);
    }

    @FXML
    protected void onCalculateButtonClick() {
        carResultLabel.setStyle("-fx-text-fill: #27ae60;");

        if (!zorunluAlanlarDolu()) {
            carResultLabel.setText("Hata: Tüm alanları seçiniz!");
            carResultLabel.setStyle("-fx-text-fill: #d9a400;");
            return;
        }

        try {
            Car arac = buildCar();
            double sonuc = new CarPricingEngine().tahminiDegerHesapla(arac);
            carResultLabel.setText(String.format("Tahmini Değer: %,.0f ₺", sonuc));

            // Geçmişe ekle
            String zaman = java.time.LocalDateTime.now().format(
                java.time.format.DateTimeFormatter.ofPattern("dd/MM HH:mm"));
            String kayit = String.format("[%s] %s %s %s → %,.0f ₺",
                zaman, arac.getMarka(), arac.getModel(), arac.getModelYili(), sonuc);
            arabaGecmisComboBox.getItems().add(0, kayit);
            arabaGecmisComboBox.getSelectionModel().select(0);
        } catch (Exception e) {
            carResultLabel.setText("Hata: Verileri kontrol edin!");
            carResultLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    protected void onClearButtonClick() {
        carBrandCombo.getSelectionModel().select(0);
        carModelCombo.getItems().clear();
        carModelCombo.getItems().add("Model Seçiniz");
        carModelCombo.getSelectionModel().select(0);
        carModelCombo.setDisable(true);
        carYearCombo.getSelectionModel().select(0);
        carKasaCombo.getSelectionModel().select(0);
        carKmCombo.getSelectionModel().select(0);
        carYakitCombo.getSelectionModel().select(0);
        carVitesCombo.getSelectionModel().select(0);
        carMotorCombo.getSelectionModel().select(0);
        carCekisCombo.getSelectionModel().select(0);
        carRenkCombo.getSelectionModel().select(0);
        carTramerCombo.getSelectionModel().select(0);
        carHasarCombo.getSelectionModel().select(0);
        carResultLabel.setText("Tahmini Değer: -- ₺");
        carResultLabel.setStyle("-fx-text-fill: #27ae60;");
    }

    public Car buildCar() {
        return new Car(
            "ID-" + System.currentTimeMillis(),
            carBrandCombo.getValue(),
            carModelCombo.getValue(),
            Integer.parseInt(carYearCombo.getValue()),
            carYakitCombo.getValue(),
            CarVerileri.kmDeger(carKmCombo.getValue()),
            carVitesCombo.getValue(),
            CarVerileri.tramerDeger(carTramerCombo.getValue()),
            CarVerileri.parcaDeger(carHasarCombo.getValue()),
            carKasaCombo.getValue(),
            carMotorCombo.getValue(),
            carCekisCombo.getValue(),
            carRenkCombo.getValue()
        );
    }

    private boolean zorunluAlanlarDolu() {
        ComboBox<?>[] zorunlu = {
            carBrandCombo, carModelCombo, carYearCombo, carKasaCombo,
            carKmCombo, carYakitCombo, carVitesCombo, carMotorCombo,
            carCekisCombo, carTramerCombo, carHasarCombo
        };
        for (ComboBox<?> c : zorunlu) {
            String v = c.getValue() == null ? "" : c.getValue().toString();
            if (v.isEmpty() || v.contains("Seçiniz")) return false;
        }
        return true;
    }
}
