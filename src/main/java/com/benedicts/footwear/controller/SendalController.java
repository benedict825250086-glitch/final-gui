package com.benedicts.footwear.controller;

import com.benedicts.footwear.dao.SendalDAO;
import com.benedicts.footwear.model.Penjualan;
import com.benedicts.footwear.model.Sendal;
import com.benedicts.footwear.util.AlertHelper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class SendalController {

    @FXML private TableView<Sendal> sendalTable;
    @FXML private TableColumn<Sendal, String> colKode;
    @FXML private TableColumn<Sendal, String> colNama;
    @FXML private TableColumn<Sendal, String> colMerk;
    @FXML private TableColumn<Sendal, String> colJenis;
    @FXML private TableColumn<Sendal, String> colUkuran;
    @FXML private TableColumn<Sendal, String> colWarna;
    @FXML private TableColumn<Sendal, String> colHarga;
    @FXML private TableColumn<Sendal, Number> colStok;

    @FXML private TextField kodeField;
    @FXML private TextField namaField;
    @FXML private TextField merkField;
    @FXML private TextField jenisSendalField;
    @FXML private TextField ukuranField;
    @FXML private TextField warnaField;
    @FXML private TextField hargaField;
    @FXML private TextField stokField;

    private final SendalDAO dao = new SendalDAO();
    private Sendal selected;

    @FXML
    public void initialize() {
        colKode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKode()));
        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));
        colMerk.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMerk()));
        colJenis.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getJenisSendal()));
        colUkuran.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUkuran()));
        colWarna.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getWarna()));
        colHarga.setCellValueFactory(d -> new SimpleStringProperty(Penjualan.formatRupiah(d.getValue().getHarga())));
        colStok.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getStok()));

        sendalTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selected = newVal;
            if (newVal != null) {
                kodeField.setText(newVal.getKode());
                kodeField.setDisable(true);
                namaField.setText(newVal.getNama());
                merkField.setText(newVal.getMerk());
                jenisSendalField.setText(newVal.getJenisSendal());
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
        Sendal item = buildFromForm();
        if (item == null) return;
        try {
            dao.insert(item);
            AlertHelper.showInfo("Sukses", "Sendal " + item.getKode() + " berhasil ditambahkan.");
            handleClear();
            loadData();
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    public void handleUpdate() {
        if (selected == null) {
            AlertHelper.showError("Validasi", "Pilih Sendal dari tabel terlebih dahulu.");
            return;
        }
        Sendal item = buildFromForm();
        if (item == null) return;
        try {
            dao.update(item);
            AlertHelper.showInfo("Sukses", "Sendal " + item.getKode() + " berhasil diperbarui.");
            handleClear();
            loadData();
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    public void handleDelete() {
        if (selected == null) {
            AlertHelper.showError("Validasi", "Pilih Sendal yang akan dihapus.");
            return;
        }
        if (!AlertHelper.showConfirm("Konfirmasi Hapus", "Hapus Sendal " + selected.getKode() + "?")) {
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
        sendalTable.getSelectionModel().clearSelection();
        kodeField.setDisable(false);
        kodeField.clear();
        namaField.clear();
        merkField.clear();
        jenisSendalField.clear();
        ukuranField.clear();
        warnaField.clear();
        hargaField.clear();
        stokField.clear();
    }

    private Sendal buildFromForm() {
        String kode = kodeField.getText().trim();
        String nama = namaField.getText().trim();
        String merk = merkField.getText().trim();
        String jenis = jenisSendalField.getText().trim();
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
            return new Sendal(kode, ukuran, warna, harga, nama, stok, merk, jenis);
        } catch (NumberFormatException e) {
            AlertHelper.showError("Validasi", "Harga dan stok harus berupa angka.");
            return null;
        }
    }

    private void loadData() {
        try {
            sendalTable.setItems(FXCollections.observableArrayList(dao.findAll()));
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", e.getMessage());
        }
    }
}
