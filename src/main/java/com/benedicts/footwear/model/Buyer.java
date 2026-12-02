package com.benedicts.footwear.model;

public class Buyer extends Person {
    private String alamatPribadi;

    public Buyer(int id, String email, String nama, String noHp, String username, String password, String alamatPribadi) {
        super(id, email, nama, noHp, username, password);
        this.alamatPribadi = alamatPribadi;
    }

    public Buyer(String email, String nama, String noHp, String username, String password, String alamatPribadi) {
        super(email, nama, noHp, username, password);
        this.alamatPribadi = alamatPribadi;
    }

    public String getAlamatPribadi() {
        return alamatPribadi;
    }

    public void setAlamatPribadi(String alamatPribadi) {
        this.alamatPribadi = alamatPribadi;
    }

    @Override
    public String getRole() {
        return "BUYER";
    }

    @Override
    public String getInfo() {
        return "Pembeli : " + getNama() + " (@" + getUsername() + ")\n" +
               "Email   : " + getEmail() + "\n" +
               "No. HP  : " + getNoHp() + "\n" +
               "Alamat  : " + alamatPribadi;
    }
}
