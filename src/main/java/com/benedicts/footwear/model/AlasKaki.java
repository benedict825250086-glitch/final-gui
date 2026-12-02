package com.benedicts.footwear.model;

public abstract class AlasKaki extends Produk {
    private String merk;

    public AlasKaki(String kode, String ukuran, String warna, float harga, String nama, int stok, String merk) {
        super(kode, ukuran, warna, harga, nama, stok);
        this.merk = merk;
    }

    public String getMerk() {
        return merk;
    }

    public void setMerk(String merk) {
        this.merk = merk;
    }

    @Override
    public String getInfo() {
        return getNama() + " (" + merk + "), Ukuran = " + getUkuran() + ", Warna = " + getWarna();
    }
}
