package com.benedicts.footwear.dao;

import com.benedicts.footwear.model.Seller;
import com.benedicts.footwear.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SellerDAO {

    public List<Seller> findAll() throws SQLException {
        String sql = """
            SELECT p.id, p.email, p.nama, p.no_hp, p.username, p.password, s.nama_toko, s.alamat_toko
            FROM person p
            INNER JOIN seller s ON p.id = s.person_id
            ORDER BY p.id
            """;
        List<Seller> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Seller findById(int id) throws SQLException {
        String sql = """
            SELECT p.id, p.email, p.nama, p.no_hp, p.username, p.password, s.nama_toko, s.alamat_toko
            FROM person p
            INNER JOIN seller s ON p.id = s.person_id
            WHERE p.id = ?
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public int insert(Seller seller) throws SQLException {
        String sellerSql = "INSERT INTO seller (person_id, nama_toko, alamat_toko) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int id = PersonDAO.insertPerson(conn, seller, "SELLER");
                try (PreparedStatement ps = conn.prepareStatement(sellerSql)) {
                    ps.setInt(1, id);
                    ps.setString(2, seller.getNamaToko());
                    ps.setString(3, seller.getAlamatToko());
                    ps.executeUpdate();
                }
                conn.commit();
                return id;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void update(Seller seller) throws SQLException {
        String sellerSql = "UPDATE seller SET nama_toko = ?, alamat_toko = ? WHERE person_id = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                PersonDAO.updatePerson(conn, seller);
                try (PreparedStatement ps = conn.prepareStatement(sellerSql)) {
                    ps.setString(1, seller.getNamaToko());
                    ps.setString(2, seller.getAlamatToko());
                    ps.setInt(3, seller.getId());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM person WHERE id = ? AND role = 'SELLER'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Seller mapRow(ResultSet rs) throws SQLException {
        return new Seller(
            rs.getInt("id"),
            rs.getString("email"),
            rs.getString("nama"),
            rs.getString("no_hp"),
            rs.getString("username"),
            rs.getString("password"),
            rs.getString("nama_toko"),
            rs.getString("alamat_toko")
        );
    }
}
