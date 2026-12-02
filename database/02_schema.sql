DROP TABLE IF EXISTS penjualan_detail CASCADE;
DROP TABLE IF EXISTS penjualan CASCADE;
DROP TABLE IF EXISTS sepatu CASCADE;
DROP TABLE IF EXISTS sendal CASCADE;
DROP TABLE IF EXISTS alas_kaki CASCADE;
DROP TABLE IF EXISTS kaos_kaki CASCADE;
DROP TABLE IF EXISTS produk CASCADE;
DROP TABLE IF EXISTS seller CASCADE;
DROP TABLE IF EXISTS buyer CASCADE;
DROP TABLE IF EXISTS person CASCADE;

CREATE TABLE person (
    id          SERIAL PRIMARY KEY,
    email       VARCHAR(120) NOT NULL UNIQUE,
    nama        VARCHAR(120) NOT NULL,
    no_hp       VARCHAR(30)  NOT NULL,
    username    VARCHAR(60)  NOT NULL UNIQUE,
    password    VARCHAR(120) NOT NULL,
    role        VARCHAR(20)  NOT NULL CHECK (role IN ('BUYER', 'SELLER'))
);

CREATE TABLE buyer (
    person_id       INT PRIMARY KEY REFERENCES person(id) ON DELETE CASCADE,
    alamat_pribadi  TEXT NOT NULL
);

CREATE TABLE seller (
    person_id    INT PRIMARY KEY REFERENCES person(id) ON DELETE CASCADE,
    nama_toko    VARCHAR(120) NOT NULL,
    alamat_toko  TEXT NOT NULL
);

CREATE TABLE produk (
    kode      VARCHAR(20)    PRIMARY KEY,
    nama      VARCHAR(120)   NOT NULL,
    ukuran    VARCHAR(20)    NOT NULL,
    warna     VARCHAR(40)    NOT NULL,
    harga     NUMERIC(12, 2) NOT NULL CHECK (harga >= 0),
    stok      INT            NOT NULL CHECK (stok >= 0),
    kategori  VARCHAR(20)    NOT NULL CHECK (kategori IN ('KAOSKAKI', 'SENDAL', 'SEPATU'))
);

CREATE TABLE kaos_kaki (
    kode_produk  VARCHAR(20) PRIMARY KEY REFERENCES produk(kode) ON DELETE CASCADE,
    motif        VARCHAR(60) NOT NULL
);

CREATE TABLE alas_kaki (
    kode_produk  VARCHAR(20) PRIMARY KEY REFERENCES produk(kode) ON DELETE CASCADE,
    merk         VARCHAR(80) NOT NULL
);

CREATE TABLE sendal (
    kode_produk   VARCHAR(20) PRIMARY KEY REFERENCES alas_kaki(kode_produk) ON DELETE CASCADE,
    jenis_sendal  VARCHAR(60) NOT NULL
);

CREATE TABLE sepatu (
    kode_produk   VARCHAR(20) PRIMARY KEY REFERENCES alas_kaki(kode_produk) ON DELETE CASCADE,
    jenis_sepatu  VARCHAR(60) NOT NULL
);

CREATE TABLE penjualan (
    penjualan_id       VARCHAR(30)    PRIMARY KEY,
    waktu_penjualan    TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    seller_id          INT            NOT NULL REFERENCES seller(person_id) ON DELETE RESTRICT,
    buyer_id           INT            NOT NULL REFERENCES buyer(person_id)  ON DELETE RESTRICT,
    metode_pengiriman  VARCHAR(40)    NOT NULL,
    metode_pembayaran  VARCHAR(40)    NOT NULL,
    total_harga        NUMERIC(14, 2) NOT NULL CHECK (total_harga >= 0)
);

CREATE TABLE penjualan_detail (
    id            SERIAL         PRIMARY KEY,
    penjualan_id  VARCHAR(30)    NOT NULL REFERENCES penjualan(penjualan_id) ON DELETE CASCADE,
    kode_produk   VARCHAR(20)    NOT NULL REFERENCES produk(kode)            ON DELETE RESTRICT,
    qty           INT            NOT NULL CHECK (qty > 0),
    harga_satuan  NUMERIC(12, 2) NOT NULL CHECK (harga_satuan >= 0),
    subtotal      NUMERIC(14, 2) NOT NULL CHECK (subtotal >= 0)
);

CREATE INDEX idx_penjualan_buyer  ON penjualan(buyer_id);
CREATE INDEX idx_penjualan_seller ON penjualan(seller_id);
CREATE INDEX idx_detail_penjualan ON penjualan_detail(penjualan_id);
CREATE INDEX idx_detail_produk    ON penjualan_detail(kode_produk);
