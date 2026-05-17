package com.example.valuwise;

import com.example.valuwise.controller.AuthController;
import com.example.valuwise.service.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloController {

    @FXML private TabPane mainTabPane;
    @FXML private Tab     karsilastirTab;
    @FXML private Label   welcomeText;
    @FXML private Button  authButton;

    public static HelloController instance;

    @FXML
    public void initialize() {
        instance = this;
        refreshAuthButton();
    }

    public void refreshAuthButton() {
        if (authButton == null) return;
        if (SessionManager.getInstance().isLoggedIn()) {
            String ad = SessionManager.getInstance().getCurrentUser().getKullaniciAdi();
            authButton.setText("👤 " + ad + "   |   Çıkış");
            authButton.setStyle(
                "-fx-background-color: #27ae60bb; -fx-text-fill: white; " +
                "-fx-background-radius: 20; -fx-cursor: hand; " +
                "-fx-font-size: 13px; -fx-padding: 7 16;"
            );
        } else {
            authButton.setText("Giriş Yap / Kayıt Ol");
            authButton.setStyle(
                "-fx-background-color: #2c3e50bb; -fx-text-fill: white; " +
                "-fx-background-radius: 20; -fx-cursor: hand; " +
                "-fx-font-size: 13px; -fx-padding: 7 16;"
            );
        }
    }

    @FXML
    private void onAuthButtonClick() {
        if (SessionManager.getInstance().isLoggedIn()) {
            SessionManager.getInstance().logout();
            refreshAuthButton();
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("auth-view.fxml")
            );
            Parent root = loader.load();
            AuthController authController = loader.getController();

            Stage dialog = new Stage();
            dialog.setTitle("Giriş Yap / Kayıt Ol");
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setScene(new Scene(root));
            dialog.setResizable(false);
            authController.setStage(dialog);
            dialog.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void karsilastirTabineGit() {
        karsilastirTab.setDisable(false);
        mainTabPane.getSelectionModel().select(karsilastirTab);
    }

    @FXML
    protected void onHelloButtonClick() {
        if (welcomeText != null)
            welcomeText.setText("Welcome to JavaFX Application!");
    }
}
