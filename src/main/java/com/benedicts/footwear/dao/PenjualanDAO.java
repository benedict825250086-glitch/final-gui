package com.benedicts.footwear.dao;

import com.benedicts.footwear.model.Buyer;
import com.benedicts.footwear.model.KaosKaki;
import com.benedicts.footwear.model.Penjualan;
import com.benedicts.footwear.model.Produk;
import com.benedicts.footwear.model.Seller;
import com.benedicts.footwear.model.Sendal;
import com.benedicts.footwear.model.Sepatu;
import com.benedicts.footwear.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PenjualanDAO {
    private static final DateTimeFormatter DISPLAY_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public void saveTransaction(Penjualan penjualan) throws SQLException {
        String insertHeader = """
            INSERT INTO penjualan (penjualan_id, waktu_penjualan, seller_id, buyer_id,
                                   metode_pengiriman, metode_pembayaran, total_harga)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        String insertDetail = """
            INSERT INTO penjualan_detail (penjualan_id, kode_produk, qty, harga_satuan, subtotal)
            VALUES (?, ?, ?, ?, ?)
            """;
        String updateStok = """
            UPDATE produk SET stok = stok - ?
            WHERE kode = ? AND stok >= ?
            """;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                penjualan.hitungTotalHarga();

                try (PreparedStatement ps = conn.prepareStatement(insertHeader)) {
                    ps.setString(1, penjualan.getPenjualanID());
                    ps.setTimestamp(2, parseTimestamp(penjualan.getWaktuPenjualan()));
                    ps.setInt(3, penjualan.getSeller().getId());
                    ps.setInt(4, penjualan.getBuyer().getId());
                    ps.setString(5, penjualan.getMetodePengiriman());
                    ps.setString(6, penjualan.getMetodePembayaran());
                    ps.setFloat(7, penjualan.getTotalHarga());
                    ps.executeUpdate();
                }

                Map<String, Produk> uniqueProduk = penjualan.getProdukUnikMap();
                Map<String, Integer> qtyMap = penjualan.getQtyPerKode();

                for (Map.Entry<String, Integer> entry : qtyMap.entrySet()) {
                    String kode = entry.getKey();
                    int qty = entry.getValue();
                    Produk produk = uniqueProduk.get(kode);

                    try (PreparedStatement psStok = conn.prepareStatement(updateStok)) {
                        psStok.setInt(1, qty);
                        psStok.setString(2, kode);
                        psStok.setInt(3, qty);
                        int updated = psStok.executeUpdate();
                        if (updated == 0) {
                            throw new SQLException("Stok tidak mencukupi untuk produk " + kode);
                        }
                    }

                    try (PreparedStatement psDetail = conn.prepareStatement(insertDetail)) {
                        psDetail.setString(1, penjualan.getPenjualanID());
                        psDetail.setString(2, kode);
                        psDetail.setInt(3, qty);
                        psDetail.setFloat(4, produk.getHarga());
                        psDetail.setFloat(5, produk.getHarga() * qty);
                        psDetail.executeUpdate();
                    }
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Penjualan> findAll() throws SQLException {
        return findByFilter(null, null);
    }

    public List<Penjualan> findByBuyerId(int buyerId) throws SQLException {
        return findByFilter("pj.buyer_id = ?", buyerId);
    }

    public List<Penjualan> findBySellerId(int sellerId) throws SQLException {
        return findByFilter("pj.seller_id = ?", sellerId);
    }

    private List<Penjualan> findByFilter(String whereClause, Integer filterId) throws SQLException {
        String sql = """
            SELECT pj.penjualan_id, pj.waktu_penjualan, pj.metode_pengiriman,
                   pj.metode_pembayaran, pj.total_harga,
                   pb.id AS b_id, pb.email AS b_email, pb.nama AS b_nama, pb.no_hp AS b_no_hp,
                   pb.username AS b_username, b.alamat_pribadi,
                   ps.id AS s_id, ps.email AS s_email, ps.nama AS s_nama, ps.no_hp AS s_no_hp,
                   ps.username AS s_username, s.nama_toko, s.alamat_toko
            FROM penjualan pj
            INNER JOIN buyer b   ON pj.buyer_id = b.person_id
            INNER JOIN person pb ON b.person_id = pb.id
            INNER JOIN seller s  ON pj.seller_id = s.person_id
            INNER JOIN person ps ON s.person_id = ps.id
            """ + (whereClause != null ? " WHERE " + whereClause + "\n" : "") + """
            ORDER BY pj.waktu_penjualan DESC
            """;

        List<Penjualan> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (filterId != null) {
                ps.setInt(1, filterId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Buyer buyer = new Buyer(
                        rs.getInt("b_id"), rs.getString("b_email"), rs.getString("b_nama"),
                        rs.getString("b_no_hp"), rs.getString("b_username"), "",
                        rs.getString("alamat_pribadi")
                    );
                    Seller seller = new Seller(
                        rs.getInt("s_id"), rs.getString("s_email"), rs.getString("s_nama"),
                        rs.getString("s_no_hp"), rs.getString("s_username"), "",
                        rs.getString("nama_toko"), rs.getString("alamat_toko")
                    );
                    Timestamp ts = rs.getTimestamp("waktu_penjualan");
                    String waktu = ts != null ? ts.toLocalDateTime().format(DISPLAY_FMT) : "";

                    Penjualan penjualan = new Penjualan(
                        rs.getString("penjualan_id"),
                        waktu,
                        seller,
                        buyer,
                        rs.getString("metode_pengiriman"),
                        rs.getString("metode_pembayaran")
                    );
                    loadDetails(conn, penjualan);
                    penjualan.setTotalHarga(rs.getFloat("total_harga"));
                    list.add(penjualan);
                }
            }
        }
        return list;
    }

    public boolean deleteById(String penjualanID) throws SQLException {
        String sql = "DELETE FROM penjualan WHERE penjualan_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, penjualanID);
            return ps.executeUpdate() > 0;
        }
    }

    private void loadDetails(Connection conn, Penjualan penjualan) throws SQLException {
        String sql = """
            SELECT d.qty, d.harga_satuan,
                   p.kode, p.nama, p.ukuran, p.warna, p.stok, p.kategori,
                   kk.motif, ak.merk, sd.jenis_sendal, sp.jenis_sepatu
            FROM penjualan_detail d
            INNER JOIN produk p     ON d.kode_produk = p.kode
            LEFT JOIN kaos_kaki kk  ON p.kode = kk.kode_produk
            LEFT JOIN alas_kaki ak  ON p.kode = ak.kode_produk
            LEFT JOIN sendal sd     ON p.kode = sd.kode_produk
            LEFT JOIN sepatu sp     ON p.kode = sp.kode_produk
            WHERE d.penjualan_id = ?
            ORDER BY d.id
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, penjualan.getPenjualanID());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String kategori = rs.getString("kategori");
                    float harga = rs.getFloat("harga_satuan");
                    Produk produk = switch (kategori) {
                        case "KAOSKAKI" -> new KaosKaki(
                            rs.getString("kode"), rs.getString("ukuran"), rs.getString("warna"),
                            harga, rs.getString("nama"), rs.getInt("stok"), rs.getString("motif")
                        );
                        case "SENDAL" -> new Sendal(
                            rs.getString("kode"), rs.getString("ukuran"), rs.getString("warna"),
                            harga, rs.getString("nama"), rs.getInt("stok"),
                            rs.getString("merk"), rs.getString("jenis_sendal")
                        );
                        case "SEPATU" -> new Sepatu(
                            rs.getString("kode"), rs.getString("ukuran"), rs.getString("warna"),
                            harga, rs.getString("nama"), rs.getInt("stok"),
                            rs.getString("merk"), rs.getString("jenis_sepatu")
                        );
                        default -> null;
                    };
                    if (produk != null) {
                        penjualan.addProduk(produk, rs.getInt("qty"));
                    }
                }
            }
        }
    }

    private Timestamp parseTimestamp(String waktuStr) {
        try {
            return Timestamp.valueOf(LocalDateTime.parse(waktuStr, DISPLAY_FMT));
        } catch (Exception e) {
            return Timestamp.valueOf(LocalDateTime.now());
        }
    }
}
