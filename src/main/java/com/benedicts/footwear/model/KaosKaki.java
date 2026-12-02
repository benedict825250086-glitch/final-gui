package com.benedicts.footwear.model;

public class KaosKaki extends Produk {
    private String motif;

    public KaosKaki(String kode, String ukuran, String warna, float harga, String nama, int stok, String motif) {
        super(kode, ukuran, warna, harga, nama, stok);
        this.motif = motif;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    @Override
    public String getKategori() {
        return "KAOSKAKI";
    }

    @Override
    public String getInfo() {
        return "Kaos Kaki " + getNama() + ", Ukuran = " + getUkuran() + ", Warna = " + getWarna() + ", Motif = " + motif;
    }
}
