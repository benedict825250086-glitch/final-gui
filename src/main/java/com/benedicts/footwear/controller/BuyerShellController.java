package com.benedicts.footwear.controller;

import com.benedicts.footwear.model.Buyer;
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

public class BuyerShellController {

    private static BuyerShellController activeInstance;

    @FXML private Button navCatalogBtn;
    @FXML private Button navCartBtn;
    @FXML private Button navOrdersBtn;
    @FXML private Button navProfileBtn;
    @FXML private Label buyerNameLabel;
    @FXML private Label buyerUsernameLabel;
    @FXML private StackPane buyerContentContainer;

    private List<Button> navButtons;

    public static BuyerShellController getActiveInstance() {
        return activeInstance;
    }

    @FXML
    public void initialize() {
        activeInstance = this;
        navButtons = List.of(navCatalogBtn, navCartBtn, navOrdersBtn, navProfileBtn);

        refreshUserBadge();
        updateCartBadge(SessionManager.getCartTotalQuantity());
        SessionManager.cartCountProperty().addListener((obs, oldVal, newVal) ->
            updateCartBadge(newVal.intValue())
        );

        openCatalog();
    }

    public void refreshUserBadge() {
        Buyer buyer = SessionManager.getCurrentBuyer();
        if (buyer != null) {
            buyerNameLabel.setText(buyer.getNama());
            buyerUsernameLabel.setText("@" + buyer.getUsername());
        }
    }

    private void updateCartBadge(int count) {
        navCartBtn.setText(count > 0 ? "Keranjang (" + count + ")" : "Keranjang");
    }

    @FXML
    public void openCatalog() {
        loadView("/fxml/BuyerCatalogView.fxml", navCatalogBtn);
    }

    @FXML
    public void openCart() {
        loadView("/fxml/BuyerCartView.fxml", navCartBtn);
    }

    @FXML
    public void openOrders() {
        loadView("/fxml/BuyerOrdersView.fxml", navOrdersBtn);
    }

    @FXML
    public void openProfile() {
        loadView("/fxml/BuyerProfileView.fxml", navProfileBtn);
    }

    @FXML
    public void handleLogout() {
        if (!AlertHelper.showConfirm("Konfirmasi Keluar", "Keluar dari akun Buyer saat ini?")) {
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
            buyerContentContainer.getChildren().setAll(view);

            for (Button btn : navButtons) {
                btn.getStyleClass().remove("buyer-nav-active");
            }
            if (activeBtn != null && !activeBtn.getStyleClass().contains("buyer-nav-active")) {
                activeBtn.getStyleClass().add("buyer-nav-active");
            }
        } catch (IOException e) {
            AlertHelper.showError("Gagal Memuat Halaman", "Tidak dapat membuka " + fxmlPath + ":\n" + e.getMessage());
        }
    }
}
