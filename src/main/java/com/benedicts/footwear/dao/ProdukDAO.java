package com.benedicts.footwear.dao;

import com.benedicts.footwear.model.KaosKaki;
import com.benedicts.footwear.model.Produk;
import com.benedicts.footwear.model.Sendal;
import com.benedicts.footwear.model.Sepatu;
import com.benedicts.footwear.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdukDAO {

    public List<Produk> findAll() throws SQLException {
        String sql = """
            SELECT p.kode, p.nama, p.ukuran, p.warna, p.harga, p.stok, p.kategori,
                   kk.motif, ak.merk, sd.jenis_sendal, sp.jenis_sepatu
            FROM produk p
            LEFT JOIN kaos_kaki kk ON p.kode = kk.kode_produk
            LEFT JOIN alas_kaki ak ON p.kode = ak.kode_produk
            LEFT JOIN sendal sd    ON p.kode = sd.kode_produk
            LEFT JOIN sepatu sp    ON p.kode = sp.kode_produk
            ORDER BY p.kode
            """;
        List<Produk> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Produk produk = mapProduk(rs);
                if (produk != null) {
                    list.add(produk);
                }
            }
        }
        return list;
    }

    public Produk findByKode(String kode) throws SQLException {
        String sql = """
            SELECT p.kode, p.nama, p.ukuran, p.warna, p.harga, p.stok, p.kategori,
                   kk.motif, ak.merk, sd.jenis_sendal, sp.jenis_sepatu
            FROM produk p
            LEFT JOIN kaos_kaki kk ON p.kode = kk.kode_produk
            LEFT JOIN alas_kaki ak ON p.kode = ak.kode_produk
            LEFT JOIN sendal sd    ON p.kode = sd.kode_produk
            LEFT JOIN sepatu sp    ON p.kode = sp.kode_produk
            WHERE p.kode = ?
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapProduk(rs);
                }
            }
        }
        return null;
    }

    public void updateStok(String kode, int stokBaru) throws SQLException {
        String sql = "UPDATE produk SET stok = ? WHERE kode = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stokBaru);
            ps.setString(2, kode);
            ps.executeUpdate();
        }
    }

    public boolean deleteByKode(String kode) throws SQLException {
        String sql = "DELETE FROM produk WHERE kode = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        }
    }

    protected static void insertProduk(Connection conn, Produk produk, String kategori) throws SQLException {
        String sql = "INSERT INTO produk (kode, nama, ukuran, warna, harga, stok, kategori) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, produk.getKode());
            ps.setString(2, produk.getNama());
            ps.setString(3, produk.getUkuran());
            ps.setString(4, produk.getWarna());
            ps.setFloat(5, produk.getHarga());
            ps.setInt(6, produk.getStok());
            ps.setString(7, kategori);
            ps.executeUpdate();
        }
    }

    protected static void updateProduk(Connection conn, Produk produk) throws SQLException {
        String sql = "UPDATE produk SET nama = ?, ukuran = ?, warna = ?, harga = ?, stok = ? WHERE kode = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, produk.getNama());
            ps.setString(2, produk.getUkuran());
            ps.setString(3, produk.getWarna());
            ps.setFloat(4, produk.getHarga());
            ps.setInt(5, produk.getStok());
            ps.setString(6, produk.getKode());
            ps.executeUpdate();
        }
    }

    private Produk mapProduk(ResultSet rs) throws SQLException {
        String kategori = rs.getString("kategori");
        String kode = rs.getString("kode");
        String ukuran = rs.getString("ukuran");
        String warna = rs.getString("warna");
        float harga = rs.getFloat("harga");
        String nama = rs.getString("nama");
        int stok = rs.getInt("stok");

        return switch (kategori) {
            case "KAOSKAKI" -> new KaosKaki(kode, ukuran, warna, harga, nama, stok, rs.getString("motif"));
            case "SENDAL"   -> new Sendal(kode, ukuran, warna, harga, nama, stok, rs.getString("merk"), rs.getString("jenis_sendal"));
            case "SEPATU"   -> new Sepatu(kode, ukuran, warna, harga, nama, stok, rs.getString("merk"), rs.getString("jenis_sepatu"));
            default         -> null;
        };
    }
}
