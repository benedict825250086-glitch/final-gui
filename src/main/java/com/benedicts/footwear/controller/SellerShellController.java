package com.benedicts.footwear.controller;

import com.benedicts.footwear.model.Seller;
import com.benedicts.footwear.util.AlertHelper;
import com.benedicts.footwear.util.SceneNavigator;
import com.benedicts.footwear.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.util.List;

public class SellerShellController {

    private static SellerShellController activeInstance;

    @FXML private Label storeNameLabel;
    @FXML private Label sellerUserLabel;
    @FXML private StackPane contentContainer;

    @FXML private Button navHomeBtn;
    @FXML private Button navPenjualanBtn;
    @FXML private Button navProdukBtn;
    @FXML private Button navSepatuBtn;
    @FXML private Button navSendalBtn;
    @FXML private Button navKaosKakiBtn;
    @FXML private Button navProfileBtn;

    private List<Button> navButtons;

    public static SellerShellController getActiveInstance() {
        return activeInstance;
    }

    @FXML
    public void initialize() {
        activeInstance = this;
        navButtons = List.of(
            navHomeBtn, navPenjualanBtn, navProdukBtn,
            navSepatuBtn, navSendalBtn, navKaosKakiBtn, navProfileBtn
        );

        refreshSellerBadge();
        openHomeView();
    }

    public void refreshSellerBadge() {
        Seller seller = SessionManager.getCurrentSeller();
        if (seller != null) {
            storeNameLabel.setText(seller.getNamaToko());
            sellerUserLabel.setText(seller.getNama() + " (@" + seller.getUsername() + ")");
        }
    }

    @FXML public void openHomeView()      { loadView("/fxml/SellerHomeView.fxml", navHomeBtn); }
    @FXML public void openPenjualanView() { loadView("/fxml/PenjualanView.fxml", navPenjualanBtn); }
    @FXML public void openProdukView()    { loadView("/fxml/ProdukView.fxml", navProdukBtn); }
    @FXML public void openSepatuView()    { loadView("/fxml/SepatuView.fxml", navSepatuBtn); }
    @FXML public void openSendalView()    { loadView("/fxml/SendalView.fxml", navSendalBtn); }
    @FXML public void openKaosKakiView()  { loadView("/fxml/KaosKakiView.fxml", navKaosKakiBtn); }
    @FXML public void openProfileView()   { loadView("/fxml/SellerProfileView.fxml", navProfileBtn); }

    @FXML
    public void handleLogout() {
        if (!AlertHelper.showConfirm("Konfirmasi Keluar", "Keluar dari akun toko saat ini?")) {
            return;
        }
        activeInstance = null;
        SessionManager.logout();
        SceneNavigator.showAuthPortal();
    }

    private void loadView(String fxmlPath, Button activeBtn) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node view = loader.load();
            contentContainer.getChildren().setAll(view);

            for (Button btn : navButtons) {
                btn.getStyleClass().remove("nav-button-active");
            }
            if (activeBtn != null && !activeBtn.getStyleClass().contains("nav-button-active")) {
                activeBtn.getStyleClass().add("nav-button-active");
            }
        } catch (IOException e) {
            AlertHelper.showError("Gagal Memuat Halaman", "Tidak dapat membuka halaman ini:\n" + e.getMessage());
        }
    }
}
