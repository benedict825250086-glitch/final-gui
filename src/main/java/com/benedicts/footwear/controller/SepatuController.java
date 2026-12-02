package com.benedicts.footwear.controller;

import com.benedicts.footwear.dao.SepatuDAO;
import com.benedicts.footwear.model.Penjualan;
import com.benedicts.footwear.model.Sepatu;
import com.benedicts.footwear.util.AlertHelper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class SepatuController {

    @FXML private TableView<Sepatu> sepatuTable;
    @FXML private TableColumn<Sepatu, String> colKode;
    @FXML private TableColumn<Sepatu, String> colNama;
    @FXML private TableColumn<Sepatu, String> colMerk;
    @FXML private TableColumn<Sepatu, String> colJenis;
    @FXML private TableColumn<Sepatu, String> colUkuran;
    @FXML private TableColumn<Sepatu, String> colWarna;
    @FXML private TableColumn<Sepatu, String> colHarga;
    @FXML private TableColumn<Sepatu, Number> colStok;

    @FXML private TextField kodeField;
    @FXML private TextField namaField;
    @FXML private TextField merkField;
    @FXML private TextField jenisSepatuField;
    @FXML private TextField ukuranField;
    @FXML private TextField warnaField;
    @FXML private TextField hargaField;
    @FXML private TextField stokField;

    private final SepatuDAO dao = new SepatuDAO();
    private Sepatu selected;

    @FXML
    public void initialize() {
        colKode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKode()));
        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));
        colMerk.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMerk()));
        colJenis.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getJenisSepatu()));
        colUkuran.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUkuran()));
        colWarna.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getWarna()));
        colHarga.setCellValueFactory(d -> new SimpleStringProperty(Penjualan.formatRupiah(d.getValue().getHarga())));
        colStok.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getStok()));

        sepatuTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selected = newVal;
            if (newVal != null) {
                kodeField.setText(newVal.getKode());
                kodeField.setDisable(true);
                namaField.setText(newVal.getNama());
                merkField.setText(newVal.getMerk());
                jenisSepatuField.setText(newVal.getJenisSepatu());
                ukuranField.setText(newVal.getUkuran());
                warnaField.setText(newVal.getWarna());
                hargaField.setText(String.valueOf((long) newVal.getHarga()));
                stokField.setText(String.valueOf(newVal.getStok()));
            }
        });

        loadData();
    }

    @FXML
    public void handleAdd() {
        Sepatu item = buildFromForm();
        if (item == null) return;
        try {
            dao.insert(item);
            AlertHelper.showInfo("Sukses", "Sepatu " + item.getKode() + " berhasil ditambahkan.");
            handleClear();
            loadData();
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    public void handleUpdate() {
        if (selected == null) {
            AlertHelper.showError("Validasi", "Pilih Sepatu dari tabel terlebih dahulu.");
            return;
        }
        Sepatu item = buildFromForm();
        if (item == null) return;
        try {
            dao.update(item);
            AlertHelper.showInfo("Sukses", "Sepatu " + item.getKode() + " berhasil diperbarui.");
            handleClear();
            loadData();
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    public void handleDelete() {
        if (selected == null) {
            AlertHelper.showError("Validasi", "Pilih Sepatu yang akan dihapus.");
            return;
        }
        if (!AlertHelper.showConfirm("Konfirmasi Hapus", "Hapus Sepatu " + selected.getKode() + "?")) {
            return;
        }
        try {
            dao.delete(selected.getKode());
            handleClear();
            loadData();
        } catch (SQLException e) {
            AlertHelper.showError("Gagal Menghapus", e.getMessage());
        }
    }

    @FXML
    public void handleClear() {
        selected = null;
        sepatuTable.getSelectionModel().clearSelection();
        kodeField.setDisable(false);
        kodeField.clear();
        namaField.clear();
        merkField.clear();
        jenisSepatuField.clear();
        ukuranField.clear();
        warnaField.clear();
        hargaField.clear();
        stokField.clear();
    }

    private Sepatu buildFromForm() {
        String kode = kodeField.getText().trim();
        String nama = namaField.getText().trim();
        String merk = merkField.getText().trim();
        String jenis = jenisSepatuField.getText().trim();
        String ukuran = ukuranField.getText().trim();
        String warna = warnaField.getText().trim();
        if (kode.isEmpty() || nama.isEmpty() || merk.isEmpty() || jenis.isEmpty() || ukuran.isEmpty() || warna.isEmpty()) {
            AlertHelper.showError("Validasi", "Semua field wajib diisi.");
            return null;
        }
        try {
            float harga = Float.parseFloat(hargaField.getText().trim());
            int stok = Integer.parseInt(stokField.getText().trim());
            if (harga < 0 || stok < 0) {
                AlertHelper.showError("Validasi", "Harga dan stok tidak boleh negatif.");
                return null;
            }
            return new Sepatu(kode, ukuran, warna, harga, nama, stok, merk, jenis);
        } catch (NumberFormatException e) {
            AlertHelper.showError("Validasi", "Harga dan stok harus berupa angka.");
            return null;
        }
    }

    private void loadData() {
        try {
            sepatuTable.setItems(FXCollections.observableArrayList(dao.findAll()));
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", e.getMessage());
        }
    }
}
