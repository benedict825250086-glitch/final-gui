package com.benedicts.footwear.controller;

import com.benedicts.footwear.dao.PersonDAO;
import com.benedicts.footwear.model.Person;
import com.benedicts.footwear.util.AlertHelper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class PersonController {

    @FXML private TableView<Person> personTable;
    @FXML private TableColumn<Person, Number> colId;
    @FXML private TableColumn<Person, String> colRole;
    @FXML private TableColumn<Person, String> colNama;
    @FXML private TableColumn<Person, String> colUsername;
    @FXML private TableColumn<Person, String> colEmail;
    @FXML private TableColumn<Person, String> colNoHp;
    @FXML private TableColumn<Person, String> colPasswordHash;
    @FXML private TextArea infoArea;
    @FXML private TextField loginUsernameField;
    @FXML private PasswordField loginPasswordField;

    private final PersonDAO personDAO = new PersonDAO();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()));
        colRole.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRole()));
        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));
        colUsername.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUsername()));
        colEmail.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));
        colNoHp.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNoHp()));
        colPasswordHash.setCellValueFactory(d -> {
            String hash = d.getValue().getPassword();
            if (hash == null || hash.isEmpty()) return new SimpleStringProperty("-");
            return new SimpleStringProperty(hash.length() > 28 ? hash.substring(0, 28) + "..." : hash);
        });

        personTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                infoArea.setText(newVal.getInfo());
            } else {
                infoArea.clear();
            }
        });

        loadData();
    }

    @FXML
    public void handleRefresh() {
        loadData();
    }

    @FXML
    public void handleTestLogin() {
        String user = loginUsernameField.getText().trim();
        String pass = loginPasswordField.getText();
        if (user.isEmpty() || pass.isEmpty()) {
            AlertHelper.showError("Validasi", "Masukkan username dan password.");
            return;
        }
        try {
            Person authenticated = personDAO.authenticate(user, pass);
            if (authenticated != null) {
                AlertHelper.showInfo("Login Berhasil",
                    "Selamat datang, " + authenticated.getNama() + " (" + authenticated.getRole() + ").\n\n" + authenticated.getInfo());
            } else {
                AlertHelper.showError("Login Gagal", "Username atau password tidak sesuai.");
            }
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", e.getMessage());
        }
    }

    private void loadData() {
        try {
            personTable.setItems(FXCollections.observableArrayList(personDAO.findAll()));
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", "Gagal memuat data Person:\n" + e.getMessage());
        }
    }
}
