package com.example.valuwise.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Listing {
    private final String id;
    private final String kategori;
    private final String baslik;
    private final String aciklama;
    private final double fiyat;
    private final String iletisim;
    private final double tahminiDeger;
    private final List<String> fotografYollari = new ArrayList<>();
    private final LocalDateTime olusturmaTarihi;
    private final Map<String, String> detaylar = new LinkedHashMap<>();

    public Listing(String id, String kategori, String baslik, String aciklama,
                   double fiyat, String iletisim, double tahminiDeger) {
        this(id, kategori, baslik, aciklama, fiyat, iletisim, tahminiDeger, LocalDateTime.now());
    }

    public Listing(String id, String kategori, String baslik, String aciklama,
                   double fiyat, String iletisim, double tahminiDeger, LocalDateTime olusturmaTarihi) {
        this.id = id;
        this.kategori = kategori;
        this.baslik = baslik;
        this.aciklama = aciklama;
        this.fiyat = fiyat;
        this.iletisim = iletisim;
        this.tahminiDeger = tahminiDeger;
        this.olusturmaTarihi = olusturmaTarihi;
    }

    public String getId() { return id; }
    public String getKategori() { return kategori; }
    public String getBaslik() { return baslik; }
    public String getAciklama() { return aciklama; }
    public double getFiyat() { return fiyat; }
    public String getIletisim() { return iletisim; }
    public double getTahminiDeger() { return tahminiDeger; }
    public List<String> getFotografYollari() { return fotografYollari; }

    public LocalDateTime getOlusturmaTarihi() { return olusturmaTarihi; }
    public void fotografEkle(String yol) { fotografYollari.add(yol); }
    public Map<String, String> getDetaylar() { return detaylar; }
    public void detayEkle(String anahtar, String deger) { detaylar.put(anahtar, deger); }

    public String getTarihStr() {
        return olusturmaTarihi.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }
}
