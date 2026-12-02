package com.benedicts.footwear.controller;

import com.benedicts.footwear.dao.PenjualanDAO;
import com.benedicts.footwear.model.Buyer;
import com.benedicts.footwear.model.Cetak;
import com.benedicts.footwear.model.Penjualan;
import com.benedicts.footwear.util.AlertHelper;
import com.benedicts.footwear.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;

import java.sql.SQLException;
import java.util.List;

public class BuyerOrdersController {

    @FXML private Label totalOrdersLabel;
    @FXML private Label totalSpentLabel;
    @FXML private Label lastOrderLabel;

    @FXML private TableView<Penjualan> ordersTable;
    @FXML private TableColumn<Penjualan, String> colTrxId;
    @FXML private TableColumn<Penjualan, String> colWaktu;
    @FXML private TableColumn<Penjualan, String> colToko;
    @FXML private TableColumn<Penjualan, String> colPengiriman;
    @FXML private TableColumn<Penjualan, String> colPembayaran;
    @FXML private TableColumn<Penjualan, String> colTotal;
    @FXML private TextArea strukArea;

    private final PenjualanDAO penjualanDAO = new PenjualanDAO();

    @FXML
    public void initialize() {
        colTrxId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPenjualanID()));
        colWaktu.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getWaktuPenjualan()));
        colToko.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getSeller() != null ? d.getValue().getSeller().getNamaToko() : "-"
        ));
        colPengiriman.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMetodePengiriman()));
        colPembayaran.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMetodePembayaran()));
        colTotal.setCellValueFactory(d -> new SimpleStringProperty(Penjualan.formatRupiah(d.getValue().getTotalHarga())));

        ordersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                Cetak struk = newVal;
                strukArea.setText(struk.generateStrukText());
            } else {
                strukArea.clear();
            }
        });

        loadOrders();
    }

    @FXML
    public void handleRefresh() {
        loadOrders();
    }

    @FXML
    public void handleExportStruk() {
        Penjualan selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Validasi", "Pilih pesanan terlebih dahulu.");
            return;
        }
        Cetak struk = selected;
        struk.cetakStruk();
        strukArea.setText(struk.generateStrukText());
        AlertHelper.showInfo("Struk Disimpan", "Struk " + selected.getPenjualanID() + " disimpan ke folder struk/.");
    }

    private void loadOrders() {
        Buyer buyer = SessionManager.getCurrentBuyer();
        if (buyer == null) return;
        try {
            List<Penjualan> myOrders = penjualanDAO.findByBuyerId(buyer.getId());
            ordersTable.setItems(FXCollections.observableArrayList(myOrders));

            float totalSpent = 0;
            for (Penjualan p : myOrders) {
                totalSpent += p.getTotalHarga();
            }
            totalOrdersLabel.setText(String.valueOf(myOrders.size()));
            totalSpentLabel.setText(Penjualan.formatRupiah(totalSpent));
            lastOrderLabel.setText(myOrders.isEmpty() ? "-" : myOrders.get(0).getWaktuPenjualan());

            if (!myOrders.isEmpty()) {
                ordersTable.getSelectionModel().selectFirst();
            } else {
                strukArea.setText("Belum ada riwayat pesanan.\nMulai berbelanja di halaman Belanja!");
            }
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", "Gagal memuat pesanan Anda:\n" + e.getMessage());
        }
    }
}
