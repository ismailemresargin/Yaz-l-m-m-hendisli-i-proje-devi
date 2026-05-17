package com.example.valuwise.model;

public class User {
    private final String id;
    private final String kullaniciAdi;
    private final String sifreHash;

    public User(String id, String kullaniciAdi, String sifreHash) {
        this.id = id;
        this.kullaniciAdi = kullaniciAdi;
        this.sifreHash = sifreHash;
    }

    public String getId()           { return id; }
    public String getKullaniciAdi() { return kullaniciAdi; }
    public String getSifreHash()    { return sifreHash; }
}
