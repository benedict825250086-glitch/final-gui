package com.benedicts.footwear.model;

public abstract class Produk {
    private String kode;
    private String ukuran;
    private String warna;
    private float harga;
    private String nama;
    private int stok;

    public Produk(String kode, String ukuran, String warna, float harga, String nama, int stok) {
        this.kode = kode;
        this.ukuran = ukuran;
        this.warna = warna;
        this.harga = harga;
        this.nama = nama;
        this.stok = stok;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = kode;
    }

    public String getUkuran() {
        return ukuran;
    }

    public void setUkuran(String ukuran) {
        this.ukuran = ukuran;
    }

    public String getWarna() {
        return warna;
    }

    public void setWarna(String warna) {
        this.warna = warna;
    }

    public float getHarga() {
        return harga;
    }

    public void setHarga(float harga) {
        this.harga = harga;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public abstract String getKategori();

    public abstract String getInfo();

    @Override
    public String toString() {
        return "[" + kode + "] " + nama + " (Stok: " + stok + ")";
    }
}
