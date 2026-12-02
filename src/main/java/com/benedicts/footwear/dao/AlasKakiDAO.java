package com.benedicts.footwear.dao;

import com.benedicts.footwear.model.AlasKaki;
import com.benedicts.footwear.model.Sendal;
import com.benedicts.footwear.model.Sepatu;
import com.benedicts.footwear.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AlasKakiDAO {

    public List<AlasKaki> findAll() throws SQLException {
        String sql = """
            SELECT p.kode, p.ukuran, p.warna, p.harga, p.nama, p.stok, p.kategori,
                   ak.merk, sd.jenis_sendal, sp.jenis_sepatu
            FROM produk p
            INNER JOIN alas_kaki ak ON p.kode = ak.kode_produk
            LEFT JOIN sendal sd     ON p.kode = sd.kode_produk
            LEFT JOIN sepatu sp     ON p.kode = sp.kode_produk
            ORDER BY p.kode
            """;
        List<AlasKaki> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String kategori = rs.getString("kategori");
                if ("SENDAL".equalsIgnoreCase(kategori)) {
                    list.add(new Sendal(
                        rs.getString("kode"), rs.getString("ukuran"), rs.getString("warna"),
                        rs.getFloat("harga"), rs.getString("nama"), rs.getInt("stok"),
                        rs.getString("merk"), rs.getString("jenis_sendal")
                    ));
                } else if ("SEPATU".equalsIgnoreCase(kategori)) {
                    list.add(new Sepatu(
                        rs.getString("kode"), rs.getString("ukuran"), rs.getString("warna"),
                        rs.getFloat("harga"), rs.getString("nama"), rs.getInt("stok"),
                        rs.getString("merk"), rs.getString("jenis_sepatu")
                    ));
                }
            }
        }
        return list;
    }

    protected static void insertAlasKaki(Connection conn, AlasKaki alasKaki, String kategori) throws SQLException {
        ProdukDAO.insertProduk(conn, alasKaki, kategori);
        String sql = "INSERT INTO alas_kaki (kode_produk, merk) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, alasKaki.getKode());
            ps.setString(2, alasKaki.getMerk());
            ps.executeUpdate();
        }
    }

    protected static void updateAlasKaki(Connection conn, AlasKaki alasKaki) throws SQLException {
        ProdukDAO.updateProduk(conn, alasKaki);
        String sql = "UPDATE alas_kaki SET merk = ? WHERE kode_produk = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, alasKaki.getMerk());
            ps.setString(2, alasKaki.getKode());
            ps.executeUpdate();
        }
    }
}
