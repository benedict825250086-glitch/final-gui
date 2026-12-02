package com.benedicts.footwear.controller;

import com.benedicts.footwear.dao.PersonDAO;
import com.benedicts.footwear.dao.SellerDAO;
import com.benedicts.footwear.model.Seller;
import com.benedicts.footwear.util.AlertHelper;
import com.benedicts.footwear.util.PasswordUtil;
import com.benedicts.footwear.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class SellerProfileController {

    @FXML private TextField namaTokoField;
    @FXML private TextField alamatTokoField;
    @FXML private TextField namaField;
    @FXML private TextField emailField;
    @FXML private TextField noHpField;
    @FXML private TextField usernameField;

    @FXML private PasswordField oldPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;

    private final SellerDAO sellerDAO = new SellerDAO();
    private final PersonDAO personDAO = new PersonDAO();

    @FXML
    public void initialize() {
        Seller seller = SessionManager.getCurrentSeller();
        if (seller != null) {
            namaTokoField.setText(seller.getNamaToko());
            alamatTokoField.setText(seller.getAlamatToko());
            namaField.setText(seller.getNama());
            emailField.setText(seller.getEmail());
            noHpField.setText(seller.getNoHp());
            usernameField.setText(seller.getUsername());
        }
    }

    @FXML
    public void handleSaveProfile() {
        Seller seller = SessionManager.getCurrentSeller();
        if (seller == null) return;

        String namaToko = namaTokoField.getText().trim();
        String alamatToko = alamatTokoField.getText().trim();
        String nama = namaField.getText().trim();
        String email = emailField.getText().trim();
        String noHp = noHpField.getText().trim();
        String username = usernameField.getText().trim();

        if (namaToko.isEmpty() || alamatToko.isEmpty() || nama.isEmpty()
                || email.isEmpty() || noHp.isEmpty() || username.isEmpty()) {
            AlertHelper.showError("Validasi", "Semua data profil toko wajib diisi.");
            return;
        }

        try {
            Seller updated = new Seller(seller.getId(), email, nama, noHp, username, "", namaToko, alamatToko);
            sellerDAO.update(updated);

            seller.setNamaToko(namaToko);
            seller.setAlamatToko(alamatToko);
            seller.setNama(nama);
            seller.setEmail(email);
            seller.setNoHp(noHp);
            seller.setUsername(username);
            SessionManager.updateCurrentUser(seller);

            if (SellerShellController.getActiveInstance() != null) {
                SellerShellController.getActiveInstance().refreshSellerBadge();
            }
            AlertHelper.showInfo("Profil Toko Diperbarui", "Perubahan profil toko berhasil disimpan.");
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    public void handleChangePassword() {
        Seller seller = SessionManager.getCurrentSeller();
        if (seller == null) return;

        String oldPass = oldPasswordField.getText();
        String newPass = newPasswordField.getText();
        String confirmPass = confirmPasswordField.getText();

        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            AlertHelper.showError("Validasi", "Isi password lama, password baru, dan konfirmasi password.");
            return;
        }
        if (!PasswordUtil.verifyPassword(oldPass, seller.getPassword())) {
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
            personDAO.updatePassword(seller.getId(), newPass);
            Seller refreshed = sellerDAO.findById(seller.getId());
            if (refreshed != null) {
                SessionManager.updateCurrentUser(refreshed);
            }
            oldPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();
            AlertHelper.showInfo("Password Diubah", "Password akun toko berhasil diperbarui.");
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", e.getMessage());
        }
    }
}
