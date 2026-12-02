package com.benedicts.footwear.controller;

import com.benedicts.footwear.dao.ProdukDAO;
import com.benedicts.footwear.model.KaosKaki;
import com.benedicts.footwear.model.Penjualan;
import com.benedicts.footwear.model.Produk;
import com.benedicts.footwear.model.Sendal;
import com.benedicts.footwear.model.Sepatu;
import com.benedicts.footwear.util.AlertHelper;
import com.benedicts.footwear.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BuyerCatalogController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> sortCombo;
    @FXML private Button catAllBtn;
    @FXML private Button catSepatuBtn;
    @FXML private Button catSendalBtn;
    @FXML private Button catKaosKakiBtn;
    @FXML private Label catalogSummaryLabel;
    @FXML private Label toastLabel;
    @FXML private FlowPane productGrid;

    private final ProdukDAO produkDAO = new ProdukDAO();
    private List<Produk> allProducts = new ArrayList<>();
    private String selectedCategory = "ALL";
    private List<Button> categoryButtons;

    @FXML
    public void initialize() {
        categoryButtons = List.of(catAllBtn, catSepatuBtn, catSendalBtn, catKaosKakiBtn);
        sortCombo.setItems(FXCollections.observableArrayList(
            "Default (Kode)",
            "Harga Terendah",
            "Harga Tertinggi",
            "Nama A-Z"
        ));
        sortCombo.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((obs, oldVal, newVal) -> renderGrid());
        sortCombo.valueProperty().addListener((obs, oldVal, newVal) -> renderGrid());

        loadProducts();
    }

    @FXML
    public void handleRefresh() {
        loadProducts();
    }

    @FXML
    public void filterAll() {
        setCategory("ALL", catAllBtn);
    }

    @FXML
    public void filterSepatu() {
        setCategory("SEPATU", catSepatuBtn);
    }

    @FXML
    public void filterSendal() {
        setCategory("SENDAL", catSendalBtn);
    }

    @FXML
    public void filterKaosKaki() {
        setCategory("KAOSKAKI", catKaosKakiBtn);
    }

    @FXML
    public void handleOpenCart() {
        if (BuyerShellController.getActiveInstance() != null) {
            BuyerShellController.getActiveInstance().openCart();
        }
    }

    private void setCategory(String category, Button activeBtn) {
        this.selectedCategory = category;
        for (Button btn : categoryButtons) {
            btn.getStyleClass().remove("filter-chip-active");
        }
        if (!activeBtn.getStyleClass().contains("filter-chip-active")) {
            activeBtn.getStyleClass().add("filter-chip-active");
        }
        renderGrid();
    }

    private void loadProducts() {
        try {
            allProducts = produkDAO.findAll();
            toastLabel.setText("");
            renderGrid();
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", "Gagal memuat katalog produk:\n" + e.getMessage());
        }
    }

    private void renderGrid() {
        productGrid.getChildren().clear();

        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        List<Produk> filtered = new ArrayList<>();
        for (Produk p : allProducts) {
            if (!"ALL".equals(selectedCategory) && !selectedCategory.equalsIgnoreCase(p.getKategori())) {
                continue;
            }
            if (!query.isEmpty() && !matchesQuery(p, query)) {
                continue;
            }
            filtered.add(p);
        }

        String sortMode = sortCombo.getValue();
        if ("Harga Terendah".equals(sortMode)) {
            filtered.sort(Comparator.comparingDouble(Produk::getHarga));
        } else if ("Harga Tertinggi".equals(sortMode)) {
            filtered.sort(Comparator.comparingDouble(Produk::getHarga).reversed());
        } else if ("Nama A-Z".equals(sortMode)) {
            filtered.sort(Comparator.comparing(Produk::getNama, String.CASE_INSENSITIVE_ORDER));
        }

        catalogSummaryLabel.setText("Menampilkan " + filtered.size() + " dari " + allProducts.size() + " produk");

        if (filtered.isEmpty()) {
            Label empty = new Label("Tidak ada produk yang cocok dengan filter pencarian.");
            empty.getStyleClass().add("empty-state-label");
            productGrid.getChildren().add(empty);
            return;
        }

        for (Produk produk : filtered) {
            productGrid.getChildren().add(createProductCard(produk));
        }
    }

    private boolean matchesQuery(Produk p, String q) {
        if (p.getNama().toLowerCase().contains(q)
                || p.getKode().toLowerCase().contains(q)
                || p.getWarna().toLowerCase().contains(q)
                || p.getUkuran().toLowerCase().contains(q)
                || p.getKategori().toLowerCase().contains(q)) {
            return true;
        }
        if (p instanceof Sepatu sp) {
            return sp.getMerk().toLowerCase().contains(q) || sp.getJenisSepatu().toLowerCase().contains(q);
        }
        if (p instanceof Sendal sd) {
            return sd.getMerk().toLowerCase().contains(q) || sd.getJenisSendal().toLowerCase().contains(q);
        }
        if (p instanceof KaosKaki kk) {
            return kk.getMotif().toLowerCase().contains(q);
        }
        return false;
    }

    private VBox createProductCard(Produk produk) {
        VBox card = new VBox(11);
        card.setPrefWidth(340);
        card.setMinWidth(Region.USE_PREF_SIZE);
        card.getStyleClass().add("product-card");

        HBox topRow = new HBox(8);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label catBadge = new Label(formatCategoryLabel(produk.getKategori()));
        catBadge.setMinWidth(Region.USE_PREF_SIZE);
        catBadge.getStyleClass().addAll("cat-badge", categoryBadgeStyle(produk.getKategori()));

        Label kodeLabel = new Label(produk.getKode());
        kodeLabel.setMinWidth(Region.USE_PREF_SIZE);
        kodeLabel.getStyleClass().add("product-code-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label stockBadge = new Label(produk.getStok() > 0 ? "Stok: " + produk.getStok() : "Habis");
        stockBadge.setMinWidth(Region.USE_PREF_SIZE);
        stockBadge.getStyleClass().add(
            produk.getStok() == 0 ? "stock-badge-empty"
                : (produk.getStok() <= 5 ? "stock-badge-low" : "stock-badge-ok")
        );
        topRow.getChildren().addAll(catBadge, kodeLabel, spacer, stockBadge);

        VBox titleBox = new VBox(3);
        Label nameLabel = new Label(produk.getNama());
        nameLabel.setWrapText(true);
        nameLabel.setMinHeight(Region.USE_PREF_SIZE);
        nameLabel.getStyleClass().add("product-card-title");

        Label metaLabel = new Label(buildSubtitle(produk));
        metaLabel.setWrapText(true);
        metaLabel.setMinHeight(Region.USE_PREF_SIZE);
        metaLabel.getStyleClass().add("product-card-meta");
        titleBox.getChildren().addAll(nameLabel, metaLabel);

        HBox attrRow = new HBox(8);
        Label sizePill = new Label("Ukuran: " + produk.getUkuran());
        sizePill.setMinWidth(Region.USE_PREF_SIZE);
        sizePill.getStyleClass().add("attr-pill");
        Label colorPill = new Label("Warna: " + produk.getWarna());
        colorPill.setMinWidth(Region.USE_PREF_SIZE);
        colorPill.getStyleClass().add("attr-pill");
        attrRow.getChildren().addAll(sizePill, colorPill);

        Region vSpacer = new Region();
        VBox.setVgrow(vSpacer, Priority.ALWAYS);

        Label priceLabel = new Label(Penjualan.formatRupiah(produk.getHarga()));
        priceLabel.setMinWidth(Region.USE_PREF_SIZE);
        priceLabel.getStyleClass().add("product-card-price");

        HBox actionRow = new HBox(8);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        int maxQty = Math.max(1, produk.getStok());
        Spinner<Integer> qtySpinner = new Spinner<>();
        qtySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, maxQty, 1));
        qtySpinner.setPrefWidth(74);
        qtySpinner.setMinWidth(74);
        qtySpinner.setDisable(produk.getStok() <= 0);

        Button addBtn = new Button(produk.getStok() > 0 ? "+ Keranjang" : "Stok Habis");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setMinWidth(Region.USE_PREF_SIZE);
        addBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(addBtn, Priority.ALWAYS);
        addBtn.setDisable(produk.getStok() <= 0);
        addBtn.setOnAction(e -> {
            int qty = qtySpinner.getValue();
            String error = SessionManager.addToCart(produk, qty);
            if (error != null) {
                AlertHelper.showError("Stok Tidak Mencukupi", error);
            } else {
                toastLabel.setText(qty + "x " + produk.getNama() + " ditambahkan ke keranjang.");
                qtySpinner.getValueFactory().setValue(1);
            }
        });

        Button detailBtn = new Button("Info");
        detailBtn.setMinWidth(Region.USE_PREF_SIZE);
        detailBtn.getStyleClass().add("btn-outline");
        detailBtn.setOnAction(e -> AlertHelper.showInfo("Detail Produk (" + produk.getKode() + ")", produk.getInfo()));

        actionRow.getChildren().addAll(qtySpinner, addBtn, detailBtn);

        card.getChildren().addAll(topRow, titleBox, attrRow, vSpacer, priceLabel, actionRow);
        return card;
    }

    private String buildSubtitle(Produk produk) {
        if (produk instanceof Sepatu sp) {
            return sp.getMerk() + " • " + sp.getJenisSepatu();
        }
        if (produk instanceof Sendal sd) {
            return sd.getMerk() + " • " + sd.getJenisSendal();
        }
        if (produk instanceof KaosKaki kk) {
            return "Motif: " + kk.getMotif();
        }
        return produk.getKategori();
    }

    private String formatCategoryLabel(String kategori) {
        return switch (kategori.toUpperCase()) {
            case "SEPATU" -> "Sepatu";
            case "SENDAL" -> "Sendal";
            case "KAOSKAKI" -> "Kaos Kaki";
            default -> kategori;
        };
    }

    private String categoryBadgeStyle(String kategori) {
        return switch (kategori.toUpperCase()) {
            case "SEPATU" -> "cat-sepatu";
            case "SENDAL" -> "cat-sendal";
            case "KAOSKAKI" -> "cat-kaoskaki";
            default -> "cat-sepatu";
        };
    }
}
