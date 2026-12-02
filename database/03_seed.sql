-- Seller (admin / admin123)
WITH new_seller AS (
    INSERT INTO person (email, nama, no_hp, username, password, role)
    VALUES ('toko@example.com', 'Admin Toko', '081234567890', 'admin', '$2a$12$h80zlR1SYUKIHqk22uZ8DOkLZzZvdrbSOLjMClwYPZAP8zwve6Zfq', 'SELLER')
    RETURNING id
)
INSERT INTO seller (person_id, nama_toko, alamat_toko)
SELECT id, 'Benedict''s Footwear', 'Jl. Contoh No. 1'
FROM new_seller;

-- Buyers (ben / ben123, Rott / Jarotganteng)
WITH b1 AS (
    INSERT INTO person (email, nama, no_hp, username, password, role)
    VALUES ('benedict@gmail.com', 'Benedict', '089781829', 'ben', '$2a$12$QMJbNG.iBH3t690.CUxuoeM/EclBZ381ThmqrvifC.FyHEWn0hyGO', 'BUYER')
    RETURNING id
)
INSERT INTO buyer (person_id, alamat_pribadi)
SELECT id, 'Greengarden' FROM b1;

WITH b2 AS (
    INSERT INTO person (email, nama, no_hp, username, password, role)
    VALUES ('jarot108@gmail.com', 'Jarot Hermawan', '081293865387', 'Rott', '$2a$12$Zyy/Lt/i94O97b6TX40C1OrIzOjnGNGkIY2YspuWcBFSwfxQfHLnW', 'BUYER')
    RETURNING id
)
INSERT INTO buyer (person_id, alamat_pribadi)
SELECT id, 'Duri' FROM b2;

-- Produk
INSERT INTO produk (kode, nama, ukuran, warna, harga, stok, kategori)
VALUES
    ('KK001', 'Nike',   'M', 'Hitam', 75000, 15, 'KAOSKAKI'),
    ('KK002', 'Adidas', 'L', 'Putih', 85000, 15, 'KAOSKAKI');

INSERT INTO kaos_kaki (kode_produk, motif)
VALUES
    ('KK001', 'Sport'),
    ('KK002', 'Casual');

INSERT INTO produk (kode, nama, ukuran, warna, harga, stok, kategori)
VALUES
    ('SD001', 'Adilette',      '42', 'Hitam',  350000, 10, 'SENDAL'),
    ('SD002', 'Eiger Outdoor', '41', 'Coklat', 275000,  8, 'SENDAL');

INSERT INTO alas_kaki (kode_produk, merk)
VALUES
    ('SD001', 'Adidas'),
    ('SD002', 'Eiger');

INSERT INTO sendal (kode_produk, jenis_sendal)
VALUES
    ('SD001', 'Slides'),
    ('SD002', 'Outdoor');

INSERT INTO produk (kode, nama, ukuran, warna, harga, stok, kategori)
VALUES
    ('SP001', 'Air Force 1', '42', 'Putih', 1800000, 7, 'SEPATU'),
    ('SP002', 'Ultraboost',  '43', 'Hitam', 2200000, 5, 'SEPATU');

INSERT INTO alas_kaki (kode_produk, merk)
VALUES
    ('SP001', 'Nike'),
    ('SP002', 'Adidas');

INSERT INTO sepatu (kode_produk, jenis_sepatu)
VALUES
    ('SP001', 'Lifestyle'),
    ('SP002', 'Running');

-- Transaksi awal
INSERT INTO penjualan (penjualan_id, waktu_penjualan, seller_id, buyer_id, metode_pengiriman, metode_pembayaran, total_harga)
VALUES (
    'TRX20261008234814274',
    TIMESTAMP '2026-10-08 23:48:14',
    (SELECT id FROM person WHERE username = 'admin'),
    (SELECT id FROM person WHERE username = 'ben'),
    'JNE',
    'Transfer Bank',
    375000
);

INSERT INTO penjualan_detail (penjualan_id, kode_produk, qty, harga_satuan, subtotal)
VALUES ('TRX20261008234814274', 'KK001', 5, 75000, 375000);
