package com.benedicts.footwear.controller;

import com.benedicts.footwear.dao.ProdukDAO;
import com.benedicts.footwear.model.Penjualan;
import com.benedicts.footwear.model.Produk;
import com.benedicts.footwear.util.AlertHelper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class ProdukController {

    @FXML private TableView<Produk> produkTable;
    @FXML private TableColumn<Produk, String> colKode;
    @FXML private TableColumn<Produk, String> colKategori;
    @FXML private TableColumn<Produk, String> colNama;
    @FXML private TableColumn<Produk, String> colUkuran;
    @FXML private TableColumn<Produk, String> colWarna;
    @FXML private TableColumn<Produk, String> colHarga;
    @FXML private TableColumn<Produk, Number> colStok;

    @FXML private TextField stokBaruField;
    @FXML private TextArea infoArea;

    private final ProdukDAO produkDAO = new ProdukDAO();
    private Produk selectedProduk;

    @FXML
    public void initialize() {
        colKode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKode()));
        colKategori.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKategori()));
        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));
        colUkuran.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUkuran()));
        colWarna.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getWarna()));
        colHarga.setCellValueFactory(d -> new SimpleStringProperty(Penjualan.formatRupiah(d.getValue().getHarga())));
        colStok.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getStok()));

        produkTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selectedProduk = newVal;
            if (newVal != null) {
                stokBaruField.setText(String.valueOf(newVal.getStok()));
                infoArea.setText(newVal.getInfo());
            } else {
                stokBaruField.clear();
                infoArea.clear();
            }
        });

        loadData();
    }

    @FXML
    public void handleUpdateStok() {
        if (selectedProduk == null) {
            AlertHelper.showError("Validasi", "Pilih produk terlebih dahulu.");
            return;
        }
        try {
            int stokBaru = Integer.parseInt(stokBaruField.getText().trim());
            if (stokBaru < 0) {
                AlertHelper.showError("Validasi", "Stok tidak boleh negatif.");
                return;
            }
            produkDAO.updateStok(selectedProduk.getKode(), stokBaru);
            AlertHelper.showInfo("Sukses", "Stok " + selectedProduk.getKode() + " diperbarui menjadi " + stokBaru + ".");
            loadData();
        } catch (NumberFormatException e) {
            AlertHelper.showError("Validasi", "Masukkan angka stok yang valid.");
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    public void handleRefresh() {
        loadData();
    }

    private void loadData() {
        try {
            produkTable.setItems(FXCollections.observableArrayList(produkDAO.findAll()));
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", "Gagal memuat katalog Produk:\n" + e.getMessage());
        }
    }
}
