package com.benedicts.footwear.controller;

import com.benedicts.footwear.util.AlertHelper;
import com.benedicts.footwear.util.DatabaseConnection;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;

public class DashboardController {

    @FXML
    private StackPane contentContainer;

    @FXML
    private Label dbStatusLabel;

    @FXML
    public void initialize() {
        boolean connected = DatabaseConnection.testConnection();
        if (connected) {
            dbStatusLabel.setText("PostgreSQL: Connected");
            dbStatusLabel.getStyleClass().setAll("status-ok");
        } else {
            dbStatusLabel.setText("PostgreSQL: Disconnected");
            dbStatusLabel.getStyleClass().setAll("status-err");
        }
        openPenjualanView();
    }

    @FXML
    public void openPenjualanView() {
        loadView("/fxml/PenjualanView.fxml");
    }

    @FXML
    public void openPersonView() {
        loadView("/fxml/PersonView.fxml");
    }

    @FXML
    public void openBuyerView() {
        loadView("/fxml/BuyerView.fxml");
    }

    @FXML
    public void openSellerView() {
        loadView("/fxml/SellerView.fxml");
    }

    @FXML
    public void openProdukView() {
        loadView("/fxml/ProdukView.fxml");
    }

    @FXML
    public void openKaosKakiView() {
        loadView("/fxml/KaosKakiView.fxml");
    }

    @FXML
    public void openAlasKakiView() {
        loadView("/fxml/AlasKakiView.fxml");
    }

    @FXML
    public void openSendalView() {
        loadView("/fxml/SendalView.fxml");
    }

    @FXML
    public void openSepatuView() {
        loadView("/fxml/SepatuView.fxml");
    }

    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node view = loader.load();
            contentContainer.getChildren().setAll(view);
        } catch (IOException e) {
            AlertHelper.showError("Gagal Memuat Halaman", "Tidak dapat membuka " + fxmlPath + ":\n" + e.getMessage());
        }
    }
}
