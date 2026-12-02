package com.benedicts.footwear.controller;

import com.benedicts.footwear.dao.BuyerDAO;
import com.benedicts.footwear.dao.PersonDAO;
import com.benedicts.footwear.model.Buyer;
import com.benedicts.footwear.util.AlertHelper;
import com.benedicts.footwear.util.PasswordUtil;
import com.benedicts.footwear.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class BuyerProfileController {

    @FXML private TextField namaField;
    @FXML private TextField emailField;
    @FXML private TextField noHpField;
    @FXML private TextField usernameField;
    @FXML private TextField alamatField;

    @FXML private PasswordField oldPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;

    private final BuyerDAO buyerDAO = new BuyerDAO();
    private final PersonDAO personDAO = new PersonDAO();

    @FXML
    public void initialize() {
        loadProfileFields();
    }

    private void loadProfileFields() {
        Buyer buyer = SessionManager.getCurrentBuyer();
        if (buyer != null) {
            namaField.setText(buyer.getNama());
            emailField.setText(buyer.getEmail());
            noHpField.setText(buyer.getNoHp());
            usernameField.setText(buyer.getUsername());
            alamatField.setText(buyer.getAlamatPribadi());
        }
    }

    @FXML
    public void handleSaveProfile() {
        Buyer buyer = SessionManager.getCurrentBuyer();
        if (buyer == null) return;

        String nama = namaField.getText().trim();
        String email = emailField.getText().trim();
        String noHp = noHpField.getText().trim();
        String username = usernameField.getText().trim();
        String alamat = alamatField.getText().trim();

        if (nama.isEmpty() || email.isEmpty() || noHp.isEmpty() || username.isEmpty() || alamat.isEmpty()) {
            AlertHelper.showError("Validasi", "Semua data profil wajib diisi.");
            return;
        }

        try {
            Buyer updated = new Buyer(buyer.getId(), email, nama, noHp, username, "", alamat);
            buyerDAO.update(updated);

            buyer.setNama(nama);
            buyer.setEmail(email);
            buyer.setNoHp(noHp);
            buyer.setUsername(username);
            buyer.setAlamatPribadi(alamat);
            SessionManager.updateCurrentUser(buyer);

            if (BuyerShellController.getActiveInstance() != null) {
                BuyerShellController.getActiveInstance().refreshUserBadge();
            }
            AlertHelper.showInfo("Profil Diperbarui", "Perubahan profil Buyer berhasil disimpan.");
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    public void handleChangePassword() {
        Buyer buyer = SessionManager.getCurrentBuyer();
        if (buyer == null) return;

        String oldPass = oldPasswordField.getText();
        String newPass = newPasswordField.getText();
        String confirmPass = confirmPasswordField.getText();

        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            AlertHelper.showError("Validasi", "Isi password lama, password baru, dan konfirmasi password.");
            return;
        }
        if (!PasswordUtil.verifyPassword(oldPass, buyer.getPassword())) {
            AlertHelper.showError("Verifikasi Gagal", "Password saat ini tidak sesuai.");
            return;
        }
        if (newPass.length() < 6) {
            AlertHelper.showError("Validasi", "Password baru minimal 6 karakter.");
            return;
        }
        if (!newPass.equals(confirmPass)) {
            AlertHelper.showError("Validasi", "Konfirmasi password baru tidak cocok.");
            return;
        }

        try {
            personDAO.updatePassword(buyer.getId(), newPass);
            Buyer refreshed = buyerDAO.findById(buyer.getId());
            if (refreshed != null) {
                SessionManager.updateCurrentUser(refreshed);
            }
            oldPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();
            AlertHelper.showInfo("Password Diubah", "Password Anda berhasil diperbarui.");
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", e.getMessage());
        }
    }
}
