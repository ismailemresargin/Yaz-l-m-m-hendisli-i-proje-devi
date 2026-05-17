package com.example.valuwise.controller;

import com.example.valuwise.HelloController;
import com.example.valuwise.model.User;
import com.example.valuwise.service.SessionManager;
import com.example.valuwise.service.UserService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class AuthController {

    @FXML private TabPane authTabPane;

    @FXML private TextField     loginUsernameField;
    @FXML private PasswordField loginPasswordField;
    @FXML private Label         loginErrorLabel;

    @FXML private TextField     registerUsernameField;
    @FXML private PasswordField registerPasswordField;
    @FXML private PasswordField registerPasswordConfirmField;
    @FXML private Label         registerErrorLabel;

    private Stage stage;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @FXML
    private void onLoginClick() {
        String kullaniciAdi = loginUsernameField.getText().trim();
        String sifre        = loginPasswordField.getText();

        if (kullaniciAdi.isEmpty() || sifre.isEmpty()) {
            showError(loginErrorLabel, "Tüm alanları doldurunuz.");
            return;
        }

        if (!UserService.getInstance().isMongoAvailable()) {
            showError(loginErrorLabel, "Veritabanı bağlantısı kurulamadı.");
            return;
        }

        User user = UserService.getInstance().girisYap(kullaniciAdi, sifre);
        if (user == null) {
            showError(loginErrorLabel, "Kullanıcı adı veya şifre hatalı.");
            return;
        }

        SessionManager.getInstance().login(user);
        HelloController.instance.refreshAuthButton();
        stage.close();
    }

    @FXML
    private void onRegisterClick() {
        String kullaniciAdi = registerUsernameField.getText().trim();
        String sifre        = registerPasswordField.getText();
        String sifreTekrar  = registerPasswordConfirmField.getText();

        if (kullaniciAdi.isEmpty() || sifre.isEmpty() || sifreTekrar.isEmpty()) {
            showError(registerErrorLabel, "Tüm alanları doldurunuz.");
            return;
        }

        if (kullaniciAdi.length() < 3) {
            showError(registerErrorLabel, "Kullanıcı adı en az 3 karakter olmalıdır.");
            return;
        }

        if (sifre.length() < 4) {
            showError(registerErrorLabel, "Şifre en az 4 karakter olmalıdır.");
            return;
        }

        if (!sifre.equals(sifreTekrar)) {
            showError(registerErrorLabel, "Şifreler eşleşmiyor.");
            return;
        }

        if (!UserService.getInstance().isMongoAvailable()) {
            showError(registerErrorLabel, "Veritabanı bağlantısı kurulamadı.");
            return;
        }

        User user = UserService.getInstance().kullaniciOlustur(kullaniciAdi, sifre);
        if (user == null) {
            showError(registerErrorLabel, "Bu kullanıcı adı zaten kullanımda.");
            return;
        }

        SessionManager.getInstance().login(user);
        HelloController.instance.refreshAuthButton();
        stage.close();
    }

    private void showError(Label label, String mesaj) {
        label.setText(mesaj);
        label.setVisible(true);
        label.setManaged(true);
    }
}
