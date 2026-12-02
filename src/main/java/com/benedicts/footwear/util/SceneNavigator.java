package com.benedicts.footwear.util;

import com.benedicts.footwear.model.Buyer;
import com.benedicts.footwear.model.Seller;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.ScrollEvent;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public final class SceneNavigator {
    private static Stage primaryStage;
    private static final String STYLESHEET = "/css/styles.css";

    private static final double DEFAULT_FONT_SIZE = 13.0;
    private static final double MIN_FONT_SIZE = 11.0;
    private static final double MAX_FONT_SIZE = 16.0;
    private static double currentFontSize = DEFAULT_FONT_SIZE;

    private SceneNavigator() {
    }

    public static void init(Stage stage) {
        primaryStage = stage;
        primaryStage.setMinWidth(1040);
        primaryStage.setMinHeight(680);
    }

    public static void showAuthPortal() {
        switchScene("/fxml/AuthView.fxml", "Benedict's Footwear - Masuk", 980, 680);
    }

    public static void showBuyerPortal() {
        Buyer buyer = SessionManager.getCurrentBuyer();
        String suffix = buyer != null ? " - " + buyer.getNama() : "";
        switchScene("/fxml/BuyerShell.fxml", "Benedict's Footwear" + suffix, 1240, 760);
    }

    public static void showSellerPortal() {
        Seller seller = SessionManager.getCurrentSeller();
        String suffix = seller != null ? " - " + seller.getNamaToko() : "";
        switchScene("/fxml/SellerShell.fxml", "Benedict's Footwear" + suffix, 1260, 760);
    }

    private static void switchScene(String fxmlPath, String title, double defaultWidth, double defaultHeight) {
        if (primaryStage == null) {
            throw new IllegalStateException("SceneNavigator belum diinisialisasi.");
        }
        try {
            URL resource = SceneNavigator.class.getResource(fxmlPath);
            if (resource == null) {
                throw new IOException("Resource FXML tidak ditemukan: " + fxmlPath);
            }
            Parent root = FXMLLoader.load(resource);

            Scene currentScene = primaryStage.getScene();
            if (currentScene == null) {
                Scene scene = new Scene(root, defaultWidth, defaultHeight);
                scene.getStylesheets().add(SceneNavigator.class.getResource(STYLESHEET).toExternalForm());
                installZoomHandlers(scene);
                primaryStage.setScene(scene);
            } else {
                currentScene.setRoot(root);
                if (!primaryStage.isMaximized()) {
                    if (primaryStage.getWidth() < defaultWidth) {
                        primaryStage.setWidth(defaultWidth);
                    }
                    if (primaryStage.getHeight() < defaultHeight) {
                        primaryStage.setHeight(defaultHeight);
                    }
                }
            }
            applyZoom(primaryStage.getScene());
            primaryStage.setTitle(title);
            if (!primaryStage.isShowing()) {
                primaryStage.show();
            }
        } catch (IOException e) {
            AlertHelper.showError("Gagal Membuka Halaman", "Tidak dapat memuat halaman:\n" + e.getMessage());
        }
    }

    private static void installZoomHandlers(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (!event.isControlDown()) {
                return;
            }
            KeyCode code = event.getCode();
            if (code == KeyCode.EQUALS || code == KeyCode.PLUS || code == KeyCode.ADD) {
                adjustZoom(scene, 1.0);
                event.consume();
            } else if (code == KeyCode.MINUS || code == KeyCode.SUBTRACT) {
                adjustZoom(scene, -1.0);
                event.consume();
            } else if (code == KeyCode.DIGIT0 || code == KeyCode.NUMPAD0) {
                currentFontSize = DEFAULT_FONT_SIZE;
                applyZoom(scene);
                event.consume();
            }
        });

        scene.addEventFilter(ScrollEvent.SCROLL, event -> {
            if (event.isControlDown() && event.getDeltaY() != 0) {
                adjustZoom(scene, event.getDeltaY() > 0 ? 1.0 : -1.0);
                event.consume();
            }
        });
    }

    private static void adjustZoom(Scene scene, double delta) {
        double next = Math.max(MIN_FONT_SIZE, Math.min(MAX_FONT_SIZE, currentFontSize + delta));
        if (next != currentFontSize) {
            currentFontSize = next;
            applyZoom(scene);
        }
    }

    private static void applyZoom(Scene scene) {
        if (scene != null && scene.getRoot() != null) {
            scene.getRoot().setStyle(String.format("-fx-font-size: %.1fpx;", currentFontSize));
        }
    }
}
