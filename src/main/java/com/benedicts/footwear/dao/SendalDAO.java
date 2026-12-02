package com.benedicts.footwear.dao;

import com.benedicts.footwear.model.Sendal;
import com.benedicts.footwear.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SendalDAO {

    public List<Sendal> findAll() throws SQLException {
        String sql = """
            SELECT p.kode, p.ukuran, p.warna, p.harga, p.nama, p.stok, ak.merk, sd.jenis_sendal
            FROM produk p
            INNER JOIN alas_kaki ak ON p.kode = ak.kode_produk
            INNER JOIN sendal sd    ON p.kode = sd.kode_produk
            ORDER BY p.kode
            """;
        List<Sendal> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Sendal(
                    rs.getString("kode"),
                    rs.getString("ukuran"),
                    rs.getString("warna"),
                    rs.getFloat("harga"),
                    rs.getString("nama"),
                    rs.getInt("stok"),
                    rs.getString("merk"),
                    rs.getString("jenis_sendal")
                ));
            }
        }
        return list;
    }

    public void insert(Sendal sendal) throws SQLException {
        String sql = "INSERT INTO sendal (kode_produk, jenis_sendal) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                AlasKakiDAO.insertAlasKaki(conn, sendal, "SENDAL");
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, sendal.getKode());
                    ps.setString(2, sendal.getJenisSendal());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void update(Sendal sendal) throws SQLException {
        String sql = "UPDATE sendal SET jenis_sendal = ? WHERE kode_produk = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                AlasKakiDAO.updateAlasKaki(conn, sendal);
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, sendal.getJenisSendal());
                    ps.setString(2, sendal.getKode());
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
        String sql = "DELETE FROM produk WHERE kode = ? AND kategori = 'SENDAL'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        }
    }
}
