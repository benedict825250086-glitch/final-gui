package com.benedicts.footwear.controller;

import com.benedicts.footwear.dao.SellerDAO;
import com.benedicts.footwear.model.Seller;
import com.benedicts.footwear.util.AlertHelper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class SellerController {

    @FXML private TableView<Seller> sellerTable;
    @FXML private TableColumn<Seller, Number> colId;
    @FXML private TableColumn<Seller, String> colNamaToko;
    @FXML private TableColumn<Seller, String> colAlamatToko;
    @FXML private TableColumn<Seller, String> colNama;
    @FXML private TableColumn<Seller, String> colUsername;
    @FXML private TableColumn<Seller, String> colEmail;
    @FXML private TableColumn<Seller, String> colNoHp;

    @FXML private TextField emailField;
    @FXML private TextField namaField;
    @FXML private TextField noHpField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField namaTokoField;
    @FXML private TextField alamatTokoField;

    private final SellerDAO sellerDAO = new SellerDAO();
    private Seller selectedSeller;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()));
        colNamaToko.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNamaToko()));
        colAlamatToko.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAlamatToko()));
        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));
        colUsername.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUsername()));
        colEmail.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));
        colNoHp.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNoHp()));

        sellerTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selectedSeller = newVal;
            if (newVal != null) {
                emailField.setText(newVal.getEmail());
                namaField.setText(newVal.getNama());
                noHpField.setText(newVal.getNoHp());
                usernameField.setText(newVal.getUsername());
                passwordField.clear();
                passwordField.setPromptText("Kosongkan jika password tidak diubah");
                namaTokoField.setText(newVal.getNamaToko());
                alamatTokoField.setText(newVal.getAlamatToko());
            } else {
                passwordField.setPromptText("Password (akan di-hash BCrypt)");
            }
        });

        loadData();
    }

    @FXML
    public void handleAdd() {
        if (!validateForm(true)) return;
        try {
            Seller seller = new Seller(
                emailField.getText().trim(), namaField.getText().trim(), noHpField.getText().trim(),
                usernameField.getText().trim(), passwordField.getText(),
                namaTokoField.getText().trim(), alamatTokoField.getText().trim()
            );
            sellerDAO.insert(seller);
            AlertHelper.showInfo("Sukses", "Seller baru berhasil ditambahkan (ID: " + seller.getId() + ", password terenkripsi BCrypt).");
            handleClear();
            loadData();
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    public void handleUpdate() {
        if (selectedSeller == null) {
            AlertHelper.showError("Validasi", "Pilih Seller dari tabel terlebih dahulu.");
            return;
        }
        if (!validateForm(false)) return;
        try {
            selectedSeller.setEmail(emailField.getText().trim());
            selectedSeller.setNama(namaField.getText().trim());
            selectedSeller.setNoHp(noHpField.getText().trim());
            selectedSeller.setUsername(usernameField.getText().trim());
            selectedSeller.setPassword(passwordField.getText());
            selectedSeller.setNamaToko(namaTokoField.getText().trim());
            selectedSeller.setAlamatToko(alamatTokoField.getText().trim());
            sellerDAO.update(selectedSeller);
            AlertHelper.showInfo("Sukses", "Data Seller berhasil diperbarui.");
            handleClear();
            loadData();
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    public void handleDelete() {
        if (selectedSeller == null) {
            AlertHelper.showError("Validasi", "Pilih Seller yang akan dihapus.");
            return;
        }
        if (!AlertHelper.showConfirm("Konfirmasi Hapus", "Hapus Seller " + selectedSeller.getNamaToko() + "?")) {
            return;
        }
        try {
            sellerDAO.delete(selectedSeller.getId());
            handleClear();
            loadData();
        } catch (SQLException e) {
            AlertHelper.showError("Gagal Menghapus", "Seller tidak dapat dihapus:\n" + e.getMessage());
        }
    }

    @FXML
    public void handleClear() {
        selectedSeller = null;
        sellerTable.getSelectionModel().clearSelection();
        emailField.clear();
        namaField.clear();
        noHpField.clear();
        usernameField.clear();
        passwordField.clear();
        passwordField.setPromptText("Password (akan di-hash BCrypt)");
        namaTokoField.clear();
        alamatTokoField.clear();
    }

    private boolean validateForm(boolean requirePassword) {
        if (emailField.getText().trim().isEmpty() || namaField.getText().trim().isEmpty()
                || noHpField.getText().trim().isEmpty() || usernameField.getText().trim().isEmpty()
                || namaTokoField.getText().trim().isEmpty()
                || alamatTokoField.getText().trim().isEmpty()) {
            AlertHelper.showError("Validasi", "Semua field Seller wajib diisi.");
            return false;
        }
        if (requirePassword && passwordField.getText().isEmpty()) {
            AlertHelper.showError("Validasi", "Password wajib diisi untuk Seller baru.");
            return false;
        }
        return true;
    }

    private void loadData() {
        try {
            sellerTable.setItems(FXCollections.observableArrayList(sellerDAO.findAll()));
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", "Gagal memuat data Seller:\n" + e.getMessage());
        }
    }
}
