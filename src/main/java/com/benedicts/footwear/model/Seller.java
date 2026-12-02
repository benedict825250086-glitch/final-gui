package com.benedicts.footwear.model;

public class Seller extends Person {
    private String namaToko;
    private String alamatToko;

    public Seller(int id, String email, String nama, String noHp, String username, String password, String namaToko, String alamatToko) {
        super(id, email, nama, noHp, username, password);
        this.namaToko = namaToko;
        this.alamatToko = alamatToko;
    }

    public Seller(String email, String nama, String noHp, String username, String password, String namaToko, String alamatToko) {
        super(email, nama, noHp, username, password);
        this.namaToko = namaToko;
        this.alamatToko = alamatToko;
    }

    public String getNamaToko() {
        return namaToko;
    }

    public void setNamaToko(String namaToko) {
        this.namaToko = namaToko;
    }

    public String getAlamatToko() {
        return alamatToko;
    }

    public void setAlamatToko(String alamatToko) {
        this.alamatToko = alamatToko;
    }

    @Override
    public String getRole() {
        return "SELLER";
    }

    @Override
    public String getInfo() {
        return "Toko    : " + namaToko + "\n" +
               "Alamat  : " + alamatToko + "\n" +
               "Penjual : " + getNama() + " (@" + getUsername() + ")\n" +
               "Email   : " + getEmail() + "\n" +
               "No. HP  : " + getNoHp();
    }

    @Override
    public String toString() {
        return namaToko + " (" + getNama() + ")";
    }
}
