package com.benedicts.footwear.model;

public abstract class Person {
    private int id;
    private String email;
    private String nama;
    private String noHp;
    private String username;
    private String password;

    public Person(int id, String email, String nama, String noHp, String username, String password) {
        this.id = id;
        this.email = email;
        this.nama = nama;
        this.noHp = noHp;
        this.username = username;
        this.password = password;
    }

    public Person(String email, String nama, String noHp, String username, String password) {
        this(0, email, nama, noHp, username, password);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public abstract String getRole();

    public abstract String getInfo();

    @Override
    public String toString() {
        return nama + " (@" + username + ")";
    }
}
