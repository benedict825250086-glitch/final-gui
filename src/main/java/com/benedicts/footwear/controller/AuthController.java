package com.benedicts.footwear.controller;

import com.benedicts.footwear.dao.BuyerDAO;
import com.benedicts.footwear.dao.PersonDAO;
import com.benedicts.footwear.dao.SellerDAO;
import com.benedicts.footwear.model.Buyer;
import com.benedicts.footwear.model.Person;
import com.benedicts.footwear.model.Seller;
import com.benedicts.footwear.util.AlertHelper;
import com.benedicts.footwear.util.SceneNavigator;
import com.benedicts.footwear.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.sql.SQLException;

public class AuthController {

    @FXML private Button buyerPortalBtn;
    @FXML private Button sellerPortalBtn;
    @FXML private Label roleSubtitleLabel;

    @FXML private VBox buyerPortalPane;
    @FXML private Button buyerLoginTabBtn;
    @FXML private Button buyerRegisterTabBtn;
    @FXML private VBox buyerLoginBox;
    @FXML private VBox buyerRegisterBox;

    @FXML private TextField buyerLoginUserField;
    @FXML private PasswordField buyerLoginPassField;
    @FXML private Label buyerLoginErrorLabel;

    @FXML private TextField buyerRegNamaField;
    @FXML private TextField buyerRegEmailField;
    @FXML private TextField buyerRegNoHpField;
    @FXML private TextField buyerRegUsernameField;
    @FXML private TextField buyerRegAlamatField;
    @FXML private PasswordField buyerRegPassField;
    @FXML private PasswordField buyerRegConfirmField;
    @FXML private Label buyerRegErrorLabel;

    @FXML private VBox sellerPortalPane;
    @FXML private Button sellerLoginTabBtn;
    @FXML private Button sellerRegisterTabBtn;
    @FXML private VBox sellerLoginBox;
    @FXML private VBox sellerRegisterBox;

    @FXML private TextField sellerLoginUserField;
    @FXML private PasswordField sellerLoginPassField;
    @FXML private Label sellerLoginErrorLabel;

    @FXML private TextField sellerRegNamaTokoField;
    @FXML private TextField sellerRegAlamatTokoField;
    @FXML private TextField sellerRegNamaField;
    @FXML private TextField sellerRegEmailField;
    @FXML private TextField sellerRegNoHpField;
    @FXML private TextField sellerRegUsernameField;
    @FXML private PasswordField sellerRegPassField;
    @FXML private PasswordField sellerRegConfirmField;
    @FXML private Label sellerRegErrorLabel;

    private final PersonDAO personDAO = new PersonDAO();
    private final BuyerDAO buyerDAO = new BuyerDAO();
    private final SellerDAO sellerDAO = new SellerDAO();

    @FXML
    public void initialize() {
        selectBuyerPortal();
    }

    @FXML
    public void selectBuyerPortal() {
        buyerPortalPane.setVisible(true);
        buyerPortalPane.setManaged(true);
        sellerPortalPane.setVisible(false);
        sellerPortalPane.setManaged(false);

        setActiveStyle(buyerPortalBtn, "segmented-btn-active");
        clearStyle(sellerPortalBtn, "segmented-btn-active");
        roleSubtitleLabel.setText("Belanja koleksi sepatu, sendal, dan kaos kaki.");

        showBuyerLoginTab();
    }

    @FXML
    public void selectSellerPortal() {
        buyerPortalPane.setVisible(false);
        buyerPortalPane.setManaged(false);
        sellerPortalPane.setVisible(true);
        sellerPortalPane.setManaged(true);

        setActiveStyle(sellerPortalBtn, "segmented-btn-active");
        clearStyle(buyerPortalBtn, "segmented-btn-active");
        roleSubtitleLabel.setText("Kelola produk, stok, dan transaksi toko Anda.");

        showSellerLoginTab();
    }

    @FXML
    public void showBuyerLoginTab() {
        buyerLoginBox.setVisible(true);
        buyerLoginBox.setManaged(true);
        buyerRegisterBox.setVisible(false);
        buyerRegisterBox.setManaged(false);
        setActiveStyle(buyerLoginTabBtn, "mode-tab-active");
        clearStyle(buyerRegisterTabBtn, "mode-tab-active");
        clearErrors();
    }

    @FXML
    public void showBuyerRegisterTab() {
        buyerLoginBox.setVisible(false);
        buyerLoginBox.setManaged(false);
        buyerRegisterBox.setVisible(true);
        buyerRegisterBox.setManaged(true);
        setActiveStyle(buyerRegisterTabBtn, "mode-tab-active");
        clearStyle(buyerLoginTabBtn, "mode-tab-active");
        clearErrors();
    }

    @FXML
    public void showSellerLoginTab() {
        sellerLoginBox.setVisible(true);
        sellerLoginBox.setManaged(true);
        sellerRegisterBox.setVisible(false);
        sellerRegisterBox.setManaged(false);
        setActiveStyle(sellerLoginTabBtn, "mode-tab-active");
        clearStyle(sellerRegisterTabBtn, "mode-tab-active");
        clearErrors();
    }

    @FXML
    public void showSellerRegisterTab() {
        sellerLoginBox.setVisible(false);
        sellerLoginBox.setManaged(false);
        sellerRegisterBox.setVisible(true);
        sellerRegisterBox.setManaged(true);
        setActiveStyle(sellerRegisterTabBtn, "mode-tab-active");
        clearStyle(sellerLoginTabBtn, "mode-tab-active");
        clearErrors();
    }

    @FXML
    public void handleBuyerLogin() {
        clearErrors();
        String user = buyerLoginUserField.getText().trim();
        String pass = buyerLoginPassField.getText();
        if (user.isEmpty() || pass.isEmpty()) {
            buyerLoginErrorLabel.setText("Masukkan username atau email beserta password.");
            return;
        }
        try {
            Person person = personDAO.authenticate(user, pass);
            if (person == null) {
                buyerLoginErrorLabel.setText("Username/email atau password salah.");
                return;
            }
            if (!"BUYER".equalsIgnoreCase(person.getRole())) {
                buyerLoginErrorLabel.setText("Akun ini terdaftar sebagai Penjual. Silakan masuk melalui tab Penjual.");
                return;
            }
            SessionManager.login(person);
            SceneNavigator.showBuyerPortal();
        } catch (SQLException e) {
            buyerLoginErrorLabel.setText("Tidak dapat terhubung ke server data. Coba lagi nanti.");
        }
    }

    @FXML
    public void handleSellerLogin() {
        clearErrors();
        String user = sellerLoginUserField.getText().trim();
        String pass = sellerLoginPassField.getText();
        if (user.isEmpty() || pass.isEmpty()) {
            sellerLoginErrorLabel.setText("Masukkan username atau email beserta password.");
            return;
        }
        try {
            Person person = personDAO.authenticate(user, pass);
            if (person == null) {
                sellerLoginErrorLabel.setText("Username/email atau password salah.");
                return;
            }
            if (!"SELLER".equalsIgnoreCase(person.getRole())) {
                sellerLoginErrorLabel.setText("Akun ini terdaftar sebagai Pembeli. Silakan masuk melalui tab Pembeli.");
                return;
            }
            SessionManager.login(person);
            SceneNavigator.showSellerPortal();
        } catch (SQLException e) {
            sellerLoginErrorLabel.setText("Tidak dapat terhubung ke server data. Coba lagi nanti.");
        }
    }

    @FXML
    public void handleBuyerRegister() {
        clearErrors();
        String nama = buyerRegNamaField.getText().trim();
        String email = buyerRegEmailField.getText().trim();
        String noHp = buyerRegNoHpField.getText().trim();
        String username = buyerRegUsernameField.getText().trim();
        String alamat = buyerRegAlamatField.getText().trim();
        String pass = buyerRegPassField.getText();
        String confirm = buyerRegConfirmField.getText();

        if (nama.isEmpty() || email.isEmpty() || noHp.isEmpty() || username.isEmpty() || alamat.isEmpty() || pass.isEmpty()) {
            buyerRegErrorLabel.setText("Semua kolom pendaftaran wajib diisi.");
            return;
        }
        if (pass.length() < 6) {
            buyerRegErrorLabel.setText("Password minimal 6 karakter.");
            return;
        }
        if (!pass.equals(confirm)) {
            buyerRegErrorLabel.setText("Konfirmasi password tidak cocok.");
            return;
        }
        try {
            if (personDAO.existsByUsername(username)) {
                buyerRegErrorLabel.setText("Username sudah digunakan. Pilih username lain.");
                return;
            }
            if (personDAO.existsByEmail(email)) {
                buyerRegErrorLabel.setText("Email sudah terdaftar.");
                return;
            }
            Buyer newBuyer = new Buyer(email, nama, noHp, username, pass, alamat);
            buyerDAO.insert(newBuyer);
            AlertHelper.showInfo("Pendaftaran Berhasil",
                "Akun @" + username + " berhasil dibuat. Silakan masuk untuk mulai berbelanja.");
            clearBuyerRegFields();
            buyerLoginUserField.setText(username);
            buyerLoginPassField.clear();
            showBuyerLoginTab();
        } catch (SQLException e) {
            buyerRegErrorLabel.setText("Gagal membuat akun: " + e.getMessage());
        }
    }

    @FXML
    public void handleSellerRegister() {
        clearErrors();
        String namaToko = sellerRegNamaTokoField.getText().trim();
        String alamatToko = sellerRegAlamatTokoField.getText().trim();
        String nama = sellerRegNamaField.getText().trim();
        String email = sellerRegEmailField.getText().trim();
        String noHp = sellerRegNoHpField.getText().trim();
        String username = sellerRegUsernameField.getText().trim();
        String pass = sellerRegPassField.getText();
        String confirm = sellerRegConfirmField.getText();

        if (namaToko.isEmpty() || alamatToko.isEmpty() || nama.isEmpty() || email.isEmpty()
                || noHp.isEmpty() || username.isEmpty() || pass.isEmpty()) {
            sellerRegErrorLabel.setText("Semua kolom pendaftaran toko wajib diisi.");
            return;
        }
        if (pass.length() < 6) {
            sellerRegErrorLabel.setText("Password minimal 6 karakter.");
            return;
        }
        if (!pass.equals(confirm)) {
            sellerRegErrorLabel.setText("Konfirmasi password tidak cocok.");
            return;
        }
        try {
            if (personDAO.existsByUsername(username)) {
                sellerRegErrorLabel.setText("Username sudah digunakan. Pilih username lain.");
                return;
            }
            if (personDAO.existsByEmail(email)) {
                sellerRegErrorLabel.setText("Email sudah terdaftar.");
                return;
            }
            Seller newSeller = new Seller(email, nama, noHp, username, pass, namaToko, alamatToko);
            sellerDAO.insert(newSeller);
            AlertHelper.showInfo("Pendaftaran Toko Berhasil",
                "Toko '" + namaToko + "' berhasil didaftarkan. Silakan masuk untuk mengelola toko Anda.");
            clearSellerRegFields();
            sellerLoginUserField.setText(username);
            sellerLoginPassField.clear();
            showSellerLoginTab();
        } catch (SQLException e) {
            sellerRegErrorLabel.setText("Gagal mendaftarkan toko: " + e.getMessage());
        }
    }

    private void clearErrors() {
        buyerLoginErrorLabel.setText("");
        buyerRegErrorLabel.setText("");
        sellerLoginErrorLabel.setText("");
        sellerRegErrorLabel.setText("");
    }

    private void clearBuyerRegFields() {
        buyerRegNamaField.clear();
        buyerRegEmailField.clear();
        buyerRegNoHpField.clear();
        buyerRegUsernameField.clear();
        buyerRegAlamatField.clear();
        buyerRegPassField.clear();
        buyerRegConfirmField.clear();
    }

    private void clearSellerRegFields() {
        sellerRegNamaTokoField.clear();
        sellerRegAlamatTokoField.clear();
        sellerRegNamaField.clear();
        sellerRegEmailField.clear();
        sellerRegNoHpField.clear();
        sellerRegUsernameField.clear();
        sellerRegPassField.clear();
        sellerRegConfirmField.clear();
    }

    private void setActiveStyle(Button btn, String styleClass) {
        if (!btn.getStyleClass().contains(styleClass)) {
            btn.getStyleClass().add(styleClass);
        }
    }

    private void clearStyle(Button btn, String styleClass) {
        btn.getStyleClass().remove(styleClass);
    }
}
