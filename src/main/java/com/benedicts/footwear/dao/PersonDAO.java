package com.benedicts.footwear.dao;

import com.benedicts.footwear.model.Buyer;
import com.benedicts.footwear.model.Person;
import com.benedicts.footwear.model.Seller;
import com.benedicts.footwear.util.DatabaseConnection;
import com.benedicts.footwear.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PersonDAO {

    private static final String BASE_SELECT = """
        SELECT p.id, p.email, p.nama, p.no_hp, p.username, p.password, p.role,
               b.alamat_pribadi, s.nama_toko, s.alamat_toko
        FROM person p
        LEFT JOIN buyer b ON p.id = b.person_id
        LEFT JOIN seller s ON p.id = s.person_id
        """;

    public List<Person> findAll() throws SQLException {
        String sql = BASE_SELECT + " ORDER BY p.id";
        List<Person> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapPerson(rs));
            }
        }
        return result;
    }

    public Person findByUsernameOrEmail(String identifier) throws SQLException {
        String sql = BASE_SELECT + " WHERE LOWER(p.username) = LOWER(?) OR LOWER(p.email) = LOWER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, identifier);
            ps.setString(2, identifier);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPerson(rs);
                }
            }
        }
        return null;
    }

    public Person authenticate(String usernameOrEmail, String plainPassword) throws SQLException {
        Person person = findByUsernameOrEmail(usernameOrEmail);
        if (person == null) {
            return null;
        }
        if (PasswordUtil.verifyPassword(plainPassword, person.getPassword())) {
            return person;
        }
        return null;
    }

    public Person authenticateByRole(String usernameOrEmail, String plainPassword, String requiredRole) throws SQLException {
        Person person = authenticate(usernameOrEmail, plainPassword);
        if (person != null && requiredRole.equalsIgnoreCase(person.getRole())) {
            return person;
        }
        return null;
    }

    public boolean existsByUsername(String username) throws SQLException {
        String sql = "SELECT 1 FROM person WHERE LOWER(username) = LOWER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existsByEmail(String email) throws SQLException {
        String sql = "SELECT 1 FROM person WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean updatePassword(int personId, String newPlainPassword) throws SQLException {
        String hashed = PasswordUtil.hashPassword(newPlainPassword);
        String sql = "UPDATE person SET password = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hashed);
            ps.setInt(2, personId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int id) throws SQLException {
        String sql = "DELETE FROM person WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    protected static int insertPerson(Connection conn, Person person, String role) throws SQLException {
        String hashedPassword = PasswordUtil.hashPassword(person.getPassword());
        person.setPassword(hashedPassword);

        String sql = "INSERT INTO person (email, nama, no_hp, username, password, role) VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, person.getEmail());
            ps.setString(2, person.getNama());
            ps.setString(3, person.getNoHp());
            ps.setString(4, person.getUsername());
            ps.setString(5, hashedPassword);
            ps.setString(6, role);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int generatedId = rs.getInt("id");
                    person.setId(generatedId);
                    return generatedId;
                }
            }
        }
        throw new SQLException("Gagal membuat record person.");
    }

    protected static void updatePerson(Connection conn, Person person) throws SQLException {
        boolean hasNewPassword = person.getPassword() != null && !person.getPassword().isEmpty();
        if (hasNewPassword) {
            String hashedPassword = PasswordUtil.hashPassword(person.getPassword());
            person.setPassword(hashedPassword);
            String sql = "UPDATE person SET email = ?, nama = ?, no_hp = ?, username = ?, password = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, person.getEmail());
                ps.setString(2, person.getNama());
                ps.setString(3, person.getNoHp());
                ps.setString(4, person.getUsername());
                ps.setString(5, hashedPassword);
                ps.setInt(6, person.getId());
                ps.executeUpdate();
            }
        } else {
            String sql = "UPDATE person SET email = ?, nama = ?, no_hp = ?, username = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, person.getEmail());
                ps.setString(2, person.getNama());
                ps.setString(3, person.getNoHp());
                ps.setString(4, person.getUsername());
                ps.setInt(5, person.getId());
                ps.executeUpdate();
            }
        }
    }

    private Person mapPerson(ResultSet rs) throws SQLException {
        String role = rs.getString("role");
        if ("SELLER".equalsIgnoreCase(role)) {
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
