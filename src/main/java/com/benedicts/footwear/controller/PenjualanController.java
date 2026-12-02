package com.benedicts.footwear.controller;

import com.benedicts.footwear.dao.BuyerDAO;
import com.benedicts.footwear.dao.PenjualanDAO;
import com.benedicts.footwear.dao.ProdukDAO;
import com.benedicts.footwear.dao.SellerDAO;
import com.benedicts.footwear.model.Buyer;
import com.benedicts.footwear.model.Cetak;
import com.benedicts.footwear.model.Penjualan;
import com.benedicts.footwear.model.Produk;
import com.benedicts.footwear.model.Seller;
import com.benedicts.footwear.util.AlertHelper;
import com.benedicts.footwear.util.SessionManager;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public class PenjualanController {

    public static class CartRow {
        private final Produk produk;
        private int qty;

        public CartRow(Produk produk, int qty) {
            this.produk = produk;
            this.qty = qty;
        }

        public Produk getProduk() { return produk; }
        public int getQty() { return qty; }
        public void addQty(int delta) { this.qty += delta; }
        public float getSubtotal() { return produk.getHarga() * qty; }
    }

    @FXML private ComboBox<Buyer> buyerCombo;
    @FXML private ComboBox<Seller> sellerCombo;
    @FXML private ComboBox<String> pengirimanCombo;
    @FXML private ComboBox<String> pembayaranCombo;
    @FXML private ComboBox<Produk> produkCombo;
    @FXML private TextField qtyField;

    @FXML private TableView<CartRow> cartTable;
    @FXML private TableColumn<CartRow, String> colCartKode;
    @FXML private TableColumn<CartRow, String> colCartNama;
    @FXML private TableColumn<CartRow, String> colCartHarga;
    @FXML private TableColumn<CartRow, Number> colCartQty;
    @FXML private TableColumn<CartRow, String> colCartSubtotal;
    @FXML private Label totalLabel;

    @FXML private TableView<Penjualan> historyTable;
    @FXML private TableColumn<Penjualan, String> colTrxId;
    @FXML private TableColumn<Penjualan, String> colWaktu;
    @FXML private TableColumn<Penjualan, String> colBuyer;
    @FXML private TableColumn<Penjualan, String> colPengiriman;
    @FXML private TableColumn<Penjualan, String> colPembayaran;
    @FXML private TableColumn<Penjualan, String> colTotal;
    @FXML private TextArea strukArea;

    private final BuyerDAO buyerDAO = new BuyerDAO();
    private final SellerDAO sellerDAO = new SellerDAO();
    private final ProdukDAO produkDAO = new ProdukDAO();
    private final PenjualanDAO penjualanDAO = new PenjualanDAO();

    private final ObservableList<CartRow> cartItems = FXCollections.observableArrayList();
    private final Map<String, CartRow> cartByKode = new LinkedHashMap<>();

    @FXML
    public void initialize() {
        pengirimanCombo.setItems(FXCollections.observableArrayList("JNE", "J&T", "SiCepat", "Ambil di Toko"));
        pembayaranCombo.setItems(FXCollections.observableArrayList("Transfer Bank", "E-Wallet", "COD"));
        pengirimanCombo.getSelectionModel().selectFirst();
        pembayaranCombo.getSelectionModel().selectFirst();

        colCartKode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProduk().getKode()));
        colCartNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProduk().getNama()));
        colCartHarga.setCellValueFactory(d -> new SimpleStringProperty(Penjualan.formatRupiah(d.getValue().getProduk().getHarga())));
        colCartQty.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQty()));
        colCartSubtotal.setCellValueFactory(d -> new SimpleStringProperty(Penjualan.formatRupiah(d.getValue().getSubtotal())));
        cartTable.setItems(cartItems);

        colTrxId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPenjualanID()));
        colWaktu.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getWaktuPenjualan()));
        colBuyer.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBuyer() != null ? d.getValue().getBuyer().getNama() : "-"));
        colPengiriman.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMetodePengiriman()));
        colPembayaran.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMetodePembayaran()));
        colTotal.setCellValueFactory(d -> new SimpleStringProperty(Penjualan.formatRupiah(d.getValue().getTotalHarga())));

        historyTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                Cetak struk = newVal;
                strukArea.setText(struk.generateStrukText());
            }
        });

        loadAllDropdownsAndHistory();
    }

    @FXML
    public void handleAddToCart() {
        Produk selectedProduk = produkCombo.getValue();
        if (selectedProduk == null) {
            AlertHelper.showError("Validasi", "Pilih produk terlebih dahulu.");
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(qtyField.getText().trim());
        } catch (NumberFormatException e) {
            AlertHelper.showError("Validasi", "Jumlah harus berupa angka.");
            return;
        }
        if (qty <= 0) {
            AlertHelper.showError("Validasi", "Jumlah harus lebih dari 0.");
            return;
        }

        CartRow existing = cartByKode.get(selectedProduk.getKode());
        int totalRequested = qty + (existing != null ? existing.getQty() : 0);
        if (totalRequested > selectedProduk.getStok()) {
            AlertHelper.showError("Stok Tidak Cukup",
                "Stok " + selectedProduk.getNama() + " tersisa " + selectedProduk.getStok() + ".");
            return;
        }

        if (existing != null) {
            existing.addQty(qty);
            cartTable.refresh();
        } else {
            CartRow row = new CartRow(selectedProduk, qty);
            cartByKode.put(selectedProduk.getKode(), row);
            cartItems.add(row);
        }
        qtyField.setText("1");
        updateTotalLabel();
    }

    @FXML
    public void handleRemoveFromCart() {
        CartRow selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            cartByKode.remove(selected.getProduk().getKode());
            cartItems.remove(selected);
            updateTotalLabel();
        }
    }

    @FXML
    public void handleClearCart() {
        cartByKode.clear();
        cartItems.clear();
        updateTotalLabel();
    }

    @FXML
    public void handleCheckout() {
        Buyer buyer = buyerCombo.getValue();
        Seller seller = sellerCombo.getValue();
        String pengiriman = pengirimanCombo.getValue();
        String pembayaran = pembayaranCombo.getValue();

        if (buyer == null || seller == null) {
            AlertHelper.showError("Validasi", "Pilih Buyer dan Seller terlebih dahulu.");
            return;
        }
        if (cartItems.isEmpty()) {
            AlertHelper.showError("Validasi", "Keranjang masih kosong. Tambahkan minimal 1 produk.");
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        String trxId = "TRX" + now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        String waktu = now.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));

        Penjualan penjualan = new Penjualan(trxId, waktu, seller, buyer, pengiriman, pembayaran);
        for (CartRow row : cartItems) {
            penjualan.addProduk(row.getProduk(), row.getQty());
        }

        try {
            penjualanDAO.saveTransaction(penjualan);
            Cetak struk = penjualan;
            struk.cetakStruk();
            strukArea.setText(struk.generateStrukText());
            AlertHelper.showInfo("Transaksi Berhasil",
                "Transaksi " + trxId + " berhasil disimpan.\nTotal: " + Penjualan.formatRupiah(penjualan.getTotalHarga()));
            handleClearCart();
            loadAllDropdownsAndHistory();
        } catch (SQLException e) {
            AlertHelper.showError("Gagal Menyimpan Transaksi", e.getMessage());
        }
    }

    @FXML
    public void handleExportSelectedStruk() {
        Penjualan selected = historyTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Validasi", "Pilih transaksi di Riwayat terlebih dahulu.");
            return;
        }
        Cetak struk = selected;
        struk.cetakStruk();
        strukArea.setText(struk.generateStrukText());
        AlertHelper.showInfo("Struk Dicetak", "Struk " + selected.getPenjualanID() + " berhasil disimpan ke folder struk/.");
    }

    @FXML
    public void handleRefreshAll() {
        loadAllDropdownsAndHistory();
    }

    private void updateTotalLabel() {
        float total = 0;
        for (CartRow row : cartItems) {
            total += row.getSubtotal();
        }
        totalLabel.setText("Total: " + Penjualan.formatRupiah(total));
    }

    private void loadAllDropdownsAndHistory() {
        try {
            buyerCombo.setItems(FXCollections.observableArrayList(buyerDAO.findAll()));
            sellerCombo.setItems(FXCollections.observableArrayList(sellerDAO.findAll()));
            produkCombo.setItems(FXCollections.observableArrayList(produkDAO.findAll()));
            historyTable.setItems(FXCollections.observableArrayList(penjualanDAO.findAll()));

            if (!buyerCombo.getItems().isEmpty() && buyerCombo.getValue() == null) {
                buyerCombo.getSelectionModel().selectFirst();
            }
            Seller loggedInSeller = SessionManager.getCurrentSeller();
            if (loggedInSeller != null) {
                for (Seller s : sellerCombo.getItems()) {
                    if (s.getId() == loggedInSeller.getId()) {
                        sellerCombo.setValue(s);
                        break;
                    }
                }
            }
            if (!sellerCombo.getItems().isEmpty() && sellerCombo.getValue() == null) {
                sellerCombo.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", "Gagal memuat data transaksi:\n" + e.getMessage());
        }
    }
}
