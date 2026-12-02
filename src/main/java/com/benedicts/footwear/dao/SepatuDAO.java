package com.benedicts.footwear.dao;

import com.benedicts.footwear.model.Sepatu;
import com.benedicts.footwear.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SepatuDAO {

    public List<Sepatu> findAll() throws SQLException {
        String sql = """
            SELECT p.kode, p.ukuran, p.warna, p.harga, p.nama, p.stok, ak.merk, sp.jenis_sepatu
            FROM produk p
            INNER JOIN alas_kaki ak ON p.kode = ak.kode_produk
            INNER JOIN sepatu sp    ON p.kode = sp.kode_produk
            ORDER BY p.kode
            """;
        List<Sepatu> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Sepatu(
                    rs.getString("kode"),
                    rs.getString("ukuran"),
                    rs.getString("warna"),
                    rs.getFloat("harga"),
                    rs.getString("nama"),
                    rs.getInt("stok"),
                    rs.getString("merk"),
                    rs.getString("jenis_sepatu")
                ));
            }
        }
        return list;
    }

    public void insert(Sepatu sepatu) throws SQLException {
        String sql = "INSERT INTO sepatu (kode_produk, jenis_sepatu) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                AlasKakiDAO.insertAlasKaki(conn, sepatu, "SEPATU");
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, sepatu.getKode());
                    ps.setString(2, sepatu.getJenisSepatu());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void update(Sepatu sepatu) throws SQLException {
        String sql = "UPDATE sepatu SET jenis_sepatu = ? WHERE kode_produk = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                AlasKakiDAO.updateAlasKaki(conn, sepatu);
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, sepatu.getJenisSepatu());
                    ps.setString(2, sepatu.getKode());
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
        String sql = "DELETE FROM produk WHERE kode = ? AND kategori = 'SEPATU'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        }
    }
}
