package com.benedicts.footwear.controller;

import com.benedicts.footwear.dao.AlasKakiDAO;
import com.benedicts.footwear.model.AlasKaki;
import com.benedicts.footwear.model.Penjualan;
import com.benedicts.footwear.util.AlertHelper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;

import java.sql.SQLException;

public class AlasKakiController {

    @FXML private TableView<AlasKaki> alasKakiTable;
    @FXML private TableColumn<AlasKaki, String> colKode;
    @FXML private TableColumn<AlasKaki, String> colKategori;
    @FXML private TableColumn<AlasKaki, String> colMerk;
    @FXML private TableColumn<AlasKaki, String> colNama;
    @FXML private TableColumn<AlasKaki, String> colUkuran;
    @FXML private TableColumn<AlasKaki, String> colWarna;
    @FXML private TableColumn<AlasKaki, String> colHarga;
    @FXML private TableColumn<AlasKaki, Number> colStok;
    @FXML private TextArea infoArea;

    private final AlasKakiDAO dao = new AlasKakiDAO();

    @FXML
    public void initialize() {
        colKode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKode()));
        colKategori.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKategori()));
        colMerk.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMerk()));
        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));
        colUkuran.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUkuran()));
        colWarna.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getWarna()));
        colHarga.setCellValueFactory(d -> new SimpleStringProperty(Penjualan.formatRupiah(d.getValue().getHarga())));
        colStok.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getStok()));

        alasKakiTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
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

    private void loadData() {
        try {
            alasKakiTable.setItems(FXCollections.observableArrayList(dao.findAll()));
        } catch (SQLException e) {
            AlertHelper.showError("Database Error", "Gagal memuat data Alas Kaki:\n" + e.getMessage());
        }
    }
}
