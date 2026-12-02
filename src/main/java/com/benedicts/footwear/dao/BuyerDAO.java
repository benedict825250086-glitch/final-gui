package com.benedicts.footwear.dao;

import com.benedicts.footwear.model.Buyer;
import com.benedicts.footwear.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BuyerDAO {

    public List<Buyer> findAll() throws SQLException {
        String sql = """
            SELECT p.id, p.email, p.nama, p.no_hp, p.username, p.password, b.alamat_pribadi
            FROM person p
            INNER JOIN buyer b ON p.id = b.person_id
            ORDER BY p.id
            """;
        List<Buyer> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Buyer findById(int id) throws SQLException {
        String sql = """
            SELECT p.id, p.email, p.nama, p.no_hp, p.username, p.password, b.alamat_pribadi
            FROM person p
            INNER JOIN buyer b ON p.id = b.person_id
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

    public int insert(Buyer buyer) throws SQLException {
        String buyerSql = "INSERT INTO buyer (person_id, alamat_pribadi) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int id = PersonDAO.insertPerson(conn, buyer, "BUYER");
                try (PreparedStatement ps = conn.prepareStatement(buyerSql)) {
                    ps.setInt(1, id);
                    ps.setString(2, buyer.getAlamatPribadi());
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

    public void update(Buyer buyer) throws SQLException {
        String buyerSql = "UPDATE buyer SET alamat_pribadi = ? WHERE person_id = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                PersonDAO.updatePerson(conn, buyer);
                try (PreparedStatement ps = conn.prepareStatement(buyerSql)) {
                    ps.setString(1, buyer.getAlamatPribadi());
                    ps.setInt(2, buyer.getId());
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
        String sql = "DELETE FROM person WHERE id = ? AND role = 'BUYER'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Buyer mapRow(ResultSet rs) throws SQLException {
        return new Buyer(
            rs.getInt("id"),
            rs.getString("email"),
            rs.getString("nama"),
            rs.getString("no_hp"),
            rs.getString("username"),
            rs.getString("password"),
            rs.getString("alamat_pribadi")
        );
    }
}
