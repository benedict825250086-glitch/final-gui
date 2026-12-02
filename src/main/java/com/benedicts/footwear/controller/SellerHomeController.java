package com.benedicts.footwear.controller;

import com.benedicts.footwear.dao.BuyerDAO;
import com.benedicts.footwear.dao.PenjualanDAO;
import com.benedicts.footwear.dao.ProdukDAO;
import com.benedicts.footwear.model.Penjualan;
import com.benedicts.footwear.model.Produk;
import com.benedicts.footwear.model.Seller;
import com.benedicts.footwear.util.AlertHelper;
import com.benedicts.footwear.util.SessionManager;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SellerHomeController {

    @FXML private Label welcomeTitleLabel;
    @FXML private Label welcomeSubLabel;

    @FXML private Label kpiRevenueLabel;
    @FXML private Label kpiOrdersLabel;
    @FXML private Label kpiProductsLabel;
    @FXML private Label kpiBuyersLabel;
    @FXML private Label kpiLowStockLabel;

    @FXML private TableView<Penjualan> recentOrdersTable;
    @FXML private TableColumn<Penjualan, String> colOrderId;
    @FXML private TableColumn<Penjualan, String> colOrderWaktu;
    @FXML private TableColumn<Penjualan, String> colOrderBuyer;
    @FXML private TableColumn<Penjualan, String> colOrderTotal;

    @FXML private TableView<Produk> lowStockTable;
    @FXML private TableColumn<Produk, String> colLowKode;
    @FXML private TableColumn<Produk, String> colLowNama;
    @FXML private TableColumn<Produk, String> colLowKategori;
    @FXML private TableColumn<Produk, Number> colLowStok;

    private final PenjualanDAO penjualanDAO = new PenjualanDAO();
    private final ProdukDAO produkDAO = new ProdukDAO();
    private final BuyerDAO buyerDAO = new BuyerDAO();

    @FXML
    public void initialize() {
        Seller seller = SessionManager.getCurrentSeller();
        if (seller != null) {
            welcomeTitleLabel.setText("Dashboard - " + seller.getNamaToko());
            welcomeSubLabel.setText("Halo " + seller.getNama() + " (" + seller.getAlamatToko() + "). Pantau operasional toko Anda di sini.");
        }

        colOrderId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPenjualanID()));
        colOrderWaktu.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getWaktuPenjualan()));
        colOrderBuyer.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getBuyer() != null ? d.getValue().getBuyer().getNama() : "-"
        ));
        colOrderTotal.setCellValueFactory(d -> new SimpleStringProperty(Penjualan.formatRupiah(d.getValue().getTotalHarga())));

        colLowKode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKode()));
        colLowNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));
        colLowKategori.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKategori()));
        colLowStok.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getStok()));

        loadDashboardData();
    }

    @FXML
    public void handleRefresh() {
        loadDashboardData();
    }

    @FXML
    public void handleQuickPOS() {
        if (SellerShellController.getActiveInstance() != null) {
            SellerShellController.getActiveInstance().openPenjualanView();
        }
    }

    @FXML
    public void handleQuickProducts() {
        if (SellerShellController.getActiveInstance() != null) {
            SellerShellController.getActiveInstance().openProdukView();
        }
    }

    private void loadDashboardData() {
        try {
            List<Penjualan> allSales = penjualanDAO.findAll();
            List<Produk> allProducts = produkDAO.findAll();
            int buyerCount = buyerDAO.findAll().size();

            float totalRevenue = 0;
            for (Penjualan pj : allSales) {
                totalRevenue += pj.getTotalHarga();
            }

            List<Produk> lowStock = new ArrayList<>();
            for (Produk p : allProducts) {
                if (p.getStok() <= 8) {
                    lowStock.add(p);
                }
            }

            kpiRevenueLabel.setText(Penjualan.formatRupiah(totalRevenue));
            kpiOrdersLabel.setText(String.valueOf(allSales.size()));
            kpiProductsLabel.setText(String.valueOf(allProducts.size()));
            kpiBuyersLabel.setText(String.valueOf(buyerCount));
            kpiLowStockLabel.setText(lowStock.size() + " item");

            recentOrdersTable.setItems(FXCollections.observableArrayList(allSales));
            lowStockTable.setItems(FXCollections.observableArrayList(lowStock));
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", "Gagal memuat ringkasan dashboard:\n" + e.getMessage());
        }
    }
}
