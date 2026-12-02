package com.benedicts.footwear.model;

public class Sepatu extends AlasKaki {
    private String jenisSepatu;

    public Sepatu(String kode, String ukuran, String warna, float harga, String nama, int stok, String merk, String jenisSepatu) {
        super(kode, ukuran, warna, harga, nama, stok, merk);
        this.jenisSepatu = jenisSepatu;
    }

    public String getJenisSepatu() {
        return jenisSepatu;
    }

    public void setJenisSepatu(String jenisSepatu) {
        this.jenisSepatu = jenisSepatu;
    }

    @Override
    public String getKategori() {
        return "SEPATU";
    }

    @Override
    public String getInfo() {
        return "Sepatu " + super.getInfo() + ", Jenis = " + jenisSepatu;
    }
}
