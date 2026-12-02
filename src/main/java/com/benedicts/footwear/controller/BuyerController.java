package com.benedicts.footwear.controller;

import com.benedicts.footwear.dao.BuyerDAO;
import com.benedicts.footwear.model.Buyer;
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

public class BuyerController {

    @FXML private TableView<Buyer> buyerTable;
    @FXML private TableColumn<Buyer, Number> colId;
    @FXML private TableColumn<Buyer, String> colNama;
    @FXML private TableColumn<Buyer, String> colUsername;
    @FXML private TableColumn<Buyer, String> colEmail;
    @FXML private TableColumn<Buyer, String> colNoHp;
    @FXML private TableColumn<Buyer, String> colAlamat;

    @FXML private TextField emailField;
    @FXML private TextField namaField;
    @FXML private TextField noHpField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField alamatField;

    private final BuyerDAO buyerDAO = new BuyerDAO();
    private Buyer selectedBuyer;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()));
        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));
        colUsername.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUsername()));
        colEmail.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));
        colNoHp.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNoHp()));
        colAlamat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAlamatPribadi()));

        buyerTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selectedBuyer = newVal;
            if (newVal != null) {
                emailField.setText(newVal.getEmail());
                namaField.setText(newVal.getNama());
                noHpField.setText(newVal.getNoHp());
                usernameField.setText(newVal.getUsername());
                passwordField.clear();
                passwordField.setPromptText("Kosongkan jika password tidak diubah");
                alamatField.setText(newVal.getAlamatPribadi());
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
            Buyer buyer = new Buyer(
                emailField.getText().trim(), namaField.getText().trim(), noHpField.getText().trim(),
                usernameField.getText().trim(), passwordField.getText(), alamatField.getText().trim()
            );
            buyerDAO.insert(buyer);
            AlertHelper.showInfo("Sukses", "Buyer baru berhasil ditambahkan (ID: " + buyer.getId() + ", password terenkripsi BCrypt).");
            handleClear();
            loadData();
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    public void handleUpdate() {
        if (selectedBuyer == null) {
            AlertHelper.showError("Validasi", "Pilih Buyer dari tabel terlebih dahulu.");
            return;
        }
        if (!validateForm(false)) return;
        try {
            selectedBuyer.setEmail(emailField.getText().trim());
            selectedBuyer.setNama(namaField.getText().trim());
            selectedBuyer.setNoHp(noHpField.getText().trim());
            selectedBuyer.setUsername(usernameField.getText().trim());
            selectedBuyer.setPassword(passwordField.getText());
            selectedBuyer.setAlamatPribadi(alamatField.getText().trim());
            buyerDAO.update(selectedBuyer);
            AlertHelper.showInfo("Sukses", "Data Buyer berhasil diperbarui.");
            handleClear();
            loadData();
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    public void handleDelete() {
        if (selectedBuyer == null) {
            AlertHelper.showError("Validasi", "Pilih Buyer yang akan dihapus.");
            return;
        }
        if (!AlertHelper.showConfirm("Konfirmasi Hapus", "Hapus Buyer " + selectedBuyer.getNama() + "?")) {
            return;
        }
        try {
            buyerDAO.delete(selectedBuyer.getId());
            handleClear();
            loadData();
        } catch (SQLException e) {
            AlertHelper.showError("Gagal Menghapus", "Buyer tidak dapat dihapus (mungkin sudah terkait transaksi):\n" + e.getMessage());
        }
    }

    @FXML
    public void handleClear() {
        selectedBuyer = null;
        buyerTable.getSelectionModel().clearSelection();
        emailField.clear();
        namaField.clear();
        noHpField.clear();
        usernameField.clear();
        passwordField.clear();
        passwordField.setPromptText("Password (akan di-hash BCrypt)");
        alamatField.clear();
    }

    private boolean validateForm(boolean requirePassword) {
        if (emailField.getText().trim().isEmpty() || namaField.getText().trim().isEmpty()
                || noHpField.getText().trim().isEmpty() || usernameField.getText().trim().isEmpty()
                || alamatField.getText().trim().isEmpty()) {
            AlertHelper.showError("Validasi", "Semua field Buyer wajib diisi.");
            return false;
        }
        if (requirePassword && passwordField.getText().isEmpty()) {
            AlertHelper.showError("Validasi", "Password wajib diisi untuk Buyer baru.");
            return false;
        }
        return true;
    }

    private void loadData() {
        try {
            buyerTable.setItems(FXCollections.observableArrayList(buyerDAO.findAll()));
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", "Gagal memuat data Buyer:\n" + e.getMessage());
        }
    }
}
