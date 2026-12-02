package com.benedicts.footwear.controller;

import com.benedicts.footwear.dao.PenjualanDAO;
import com.benedicts.footwear.dao.SellerDAO;
import com.benedicts.footwear.model.Buyer;
import com.benedicts.footwear.model.Cetak;
import com.benedicts.footwear.model.Penjualan;
import com.benedicts.footwear.model.Seller;
import com.benedicts.footwear.util.AlertHelper;
import com.benedicts.footwear.util.SessionManager;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BuyerCartController {

    @FXML private TableView<SessionManager.CartItem> cartTable;
    @FXML private TableColumn<SessionManager.CartItem, String> colKode;
    @FXML private TableColumn<SessionManager.CartItem, String> colNama;
    @FXML private TableColumn<SessionManager.CartItem, String> colSpec;
    @FXML private TableColumn<SessionManager.CartItem, String> colHarga;
    @FXML private TableColumn<SessionManager.CartItem, Number> colQty;
    @FXML private TableColumn<SessionManager.CartItem, String> colSubtotal;

    @FXML private Label buyerShippingLabel;
    @FXML private ComboBox<Seller> sellerCombo;
    @FXML private ComboBox<String> pengirimanCombo;
    @FXML private ComboBox<String> pembayaranCombo;
    @FXML private Label totalItemsLabel;
    @FXML private Label totalPriceLabel;

    private final SellerDAO sellerDAO = new SellerDAO();
    private final PenjualanDAO penjualanDAO = new PenjualanDAO();

    @FXML
    public void initialize() {
        colKode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProduk().getKode()));
        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProduk().getNama()));
        colSpec.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getProduk().getUkuran() + " / " + d.getValue().getProduk().getWarna()
        ));
        colHarga.setCellValueFactory(d -> new SimpleStringProperty(Penjualan.formatRupiah(d.getValue().getProduk().getHarga())));
        colQty.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQty()));
        colSubtotal.setCellValueFactory(d -> new SimpleStringProperty(Penjualan.formatRupiah(d.getValue().getSubtotal())));

        cartTable.setItems(SessionManager.getCartItems());

        pengirimanCombo.setItems(FXCollections.observableArrayList("JNE", "J&T", "SiCepat", "Ambil di Toko"));
        pembayaranCombo.setItems(FXCollections.observableArrayList("Transfer Bank", "E-Wallet", "COD"));
        pengirimanCombo.getSelectionModel().selectFirst();
        pembayaranCombo.getSelectionModel().selectFirst();

        Buyer buyer = SessionManager.getCurrentBuyer();
        if (buyer != null) {
            buyerShippingLabel.setText(
                buyer.getNama() + " (" + buyer.getNoHp() + ")\n" + buyer.getAlamatPribadi()
            );
        }

        try {
            sellerCombo.setItems(FXCollections.observableArrayList(sellerDAO.findAll()));
            if (!sellerCombo.getItems().isEmpty()) {
                sellerCombo.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", "Gagal memuat daftar toko:\n" + e.getMessage());
        }

        refreshTotals();
    }

    @FXML
    public void handleIncrementQty() {
        SessionManager.CartItem selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Validasi", "Pilih item di keranjang terlebih dahulu.");
            return;
        }
        String err = SessionManager.updateCartQty(selected.getProduk().getKode(), selected.getQty() + 1);
        if (err != null) {
            AlertHelper.showError("Stok Maksimal", err);
        } else {
            cartTable.refresh();
            refreshTotals();
        }
    }

    @FXML
    public void handleDecrementQty() {
        SessionManager.CartItem selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Validasi", "Pilih item di keranjang terlebih dahulu.");
            return;
        }
        SessionManager.updateCartQty(selected.getProduk().getKode(), selected.getQty() - 1);
        cartTable.refresh();
        refreshTotals();
    }

    @FXML
    public void handleRemoveItem() {
        SessionManager.CartItem selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Validasi", "Pilih item yang akan dihapus.");
            return;
        }
        SessionManager.removeFromCart(selected.getProduk().getKode());
        refreshTotals();
    }

    @FXML
    public void handleClearCart() {
        if (SessionManager.getCartItems().isEmpty()) return;
        if (AlertHelper.showConfirm("Kosongkan Keranjang", "Hapus semua produk dari keranjang belanja?")) {
            SessionManager.clearCart();
            refreshTotals();
        }
    }

    @FXML
    public void handleBackToCatalog() {
        if (BuyerShellController.getActiveInstance() != null) {
            BuyerShellController.getActiveInstance().openCatalog();
        }
    }

    @FXML
    public void handleCheckout() {
        Buyer buyer = SessionManager.getCurrentBuyer();
        Seller seller = sellerCombo.getValue();
        if (buyer == null) {
            AlertHelper.showError("Sesi Tidak Valid", "Silakan login ulang sebagai Buyer.");
            return;
        }
        if (SessionManager.getCartItems().isEmpty()) {
            AlertHelper.showError("Keranjang Kosong", "Tambahkan minimal 1 produk dari katalog sebelum checkout.");
            return;
        }
        if (seller == null) {
            AlertHelper.showError("Validasi", "Pilih toko/seller terlebih dahulu.");
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        String trxId = "TRX" + now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        String waktu = now.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));

        Penjualan penjualan = new Penjualan(
            trxId, waktu, seller, buyer,
            pengirimanCombo.getValue(), pembayaranCombo.getValue()
        );
        for (SessionManager.CartItem item : SessionManager.getCartItems()) {
            penjualan.addProduk(item.getProduk(), item.getQty());
        }

        try {
            penjualanDAO.saveTransaction(penjualan);
            Cetak struk = penjualan;
            struk.cetakStruk();

            SessionManager.clearCart();
            refreshTotals();

            showReceiptDialog(trxId, struk.generateStrukText());

            if (BuyerShellController.getActiveInstance() != null) {
                BuyerShellController.getActiveInstance().openOrders();
            }
        } catch (SQLException e) {
            AlertHelper.showError("Checkout Gagal", e.getMessage());
        }
    }

    private void showReceiptDialog(String trxId, String receiptText) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Pesanan Berhasil - " + trxId);
        dialog.setHeaderText("Pesanan Anda berhasil disimpan dan struk telah dicetak.");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);

        TextArea area = new TextArea(receiptText);
        area.setEditable(false);
        area.setPrefSize(440, 380);
        area.getStyleClass().add("receipt-area");
        dialog.getDialogPane().setContent(area);
        dialog.showAndWait();
    }

    private void refreshTotals() {
        totalItemsLabel.setText(SessionManager.getCartTotalQuantity() + " item");
        totalPriceLabel.setText(Penjualan.formatRupiah(SessionManager.getCartTotalPrice()));
    }
}
