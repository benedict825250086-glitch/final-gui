package com.benedicts.footwear.controller;

import com.benedicts.footwear.dao.KaosKakiDAO;
import com.benedicts.footwear.model.KaosKaki;
import com.benedicts.footwear.model.Penjualan;
import com.benedicts.footwear.util.AlertHelper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class KaosKakiController {

    @FXML private TableView<KaosKaki> kaosKakiTable;
    @FXML private TableColumn<KaosKaki, String> colKode;
    @FXML private TableColumn<KaosKaki, String> colNama;
    @FXML private TableColumn<KaosKaki, String> colUkuran;
    @FXML private TableColumn<KaosKaki, String> colWarna;
    @FXML private TableColumn<KaosKaki, String> colMotif;
    @FXML private TableColumn<KaosKaki, String> colHarga;
    @FXML private TableColumn<KaosKaki, Number> colStok;

    @FXML private TextField kodeField;
    @FXML private TextField namaField;
    @FXML private TextField ukuranField;
    @FXML private TextField warnaField;
    @FXML private TextField motifField;
    @FXML private TextField hargaField;
    @FXML private TextField stokField;

    private final KaosKakiDAO dao = new KaosKakiDAO();
    private KaosKaki selected;

    @FXML
    public void initialize() {
        colKode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKode()));
        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));
        colUkuran.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUkuran()));
        colWarna.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getWarna()));
        colMotif.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMotif()));
        colHarga.setCellValueFactory(d -> new SimpleStringProperty(Penjualan.formatRupiah(d.getValue().getHarga())));
        colStok.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getStok()));

        kaosKakiTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selected = newVal;
            if (newVal != null) {
                kodeField.setText(newVal.getKode());
                kodeField.setDisable(true);
                namaField.setText(newVal.getNama());
                ukuranField.setText(newVal.getUkuran());
                warnaField.setText(newVal.getWarna());
                motifField.setText(newVal.getMotif());
                hargaField.setText(String.valueOf((long) newVal.getHarga()));
                stokField.setText(String.valueOf(newVal.getStok()));
            }
        });

        loadData();
    }

    @FXML
    public void handleAdd() {
        KaosKaki item = buildFromForm();
        if (item == null) return;
        try {
            dao.insert(item);
            AlertHelper.showInfo("Sukses", "Kaos Kaki " + item.getKode() + " berhasil ditambahkan.");
            handleClear();
            loadData();
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    public void handleUpdate() {
        if (selected == null) {
            AlertHelper.showError("Validasi", "Pilih Kaos Kaki dari tabel terlebih dahulu.");
            return;
        }
        KaosKaki item = buildFromForm();
        if (item == null) return;
        try {
            dao.update(item);
            AlertHelper.showInfo("Sukses", "Kaos Kaki " + item.getKode() + " berhasil diperbarui.");
            handleClear();
            loadData();
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    public void handleDelete() {
        if (selected == null) {
            AlertHelper.showError("Validasi", "Pilih Kaos Kaki yang akan dihapus.");
            return;
        }
        if (!AlertHelper.showConfirm("Konfirmasi Hapus", "Hapus Kaos Kaki " + selected.getKode() + "?")) {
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
        kaosKakiTable.getSelectionModel().clearSelection();
        kodeField.setDisable(false);
        kodeField.clear();
        namaField.clear();
        ukuranField.clear();
        warnaField.clear();
        motifField.clear();
        hargaField.clear();
        stokField.clear();
    }

    private KaosKaki buildFromForm() {
        String kode = kodeField.getText().trim();
        String nama = namaField.getText().trim();
        String ukuran = ukuranField.getText().trim();
        String warna = warnaField.getText().trim();
        String motif = motifField.getText().trim();
        if (kode.isEmpty() || nama.isEmpty() || ukuran.isEmpty() || warna.isEmpty() || motif.isEmpty()) {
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
            return new KaosKaki(kode, ukuran, warna, harga, nama, stok, motif);
        } catch (NumberFormatException e) {
            AlertHelper.showError("Validasi", "Harga dan stok harus berupa angka.");
            return null;
        }
    }

    private void loadData() {
        try {
            kaosKakiTable.setItems(FXCollections.observableArrayList(dao.findAll()));
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", e.getMessage());
        }
    }
}
