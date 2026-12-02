package com.benedicts.footwear.dao;

import com.benedicts.footwear.model.KaosKaki;
import com.benedicts.footwear.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KaosKakiDAO {

    public List<KaosKaki> findAll() throws SQLException {
        String sql = """
            SELECT p.kode, p.ukuran, p.warna, p.harga, p.nama, p.stok, kk.motif
            FROM produk p
            INNER JOIN kaos_kaki kk ON p.kode = kk.kode_produk
            ORDER BY p.kode
            """;
        List<KaosKaki> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new KaosKaki(
                    rs.getString("kode"),
                    rs.getString("ukuran"),
                    rs.getString("warna"),
                    rs.getFloat("harga"),
                    rs.getString("nama"),
                    rs.getInt("stok"),
                    rs.getString("motif")
                ));
            }
        }
        return list;
    }

    public void insert(KaosKaki kaosKaki) throws SQLException {
        String sql = "INSERT INTO kaos_kaki (kode_produk, motif) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                ProdukDAO.insertProduk(conn, kaosKaki, "KAOSKAKI");
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, kaosKaki.getKode());
                    ps.setString(2, kaosKaki.getMotif());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void update(KaosKaki kaosKaki) throws SQLException {
        String sql = "UPDATE kaos_kaki SET motif = ? WHERE kode_produk = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                ProdukDAO.updateProduk(conn, kaosKaki);
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, kaosKaki.getMotif());
                    ps.setString(2, kaosKaki.getKode());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public boolean delete(String kode) throws SQLException {
        String sql = "DELETE FROM produk WHERE kode = ? AND kategori = 'KAOSKAKI'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        }
    }
}
