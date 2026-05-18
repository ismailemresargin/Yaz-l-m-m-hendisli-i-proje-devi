package com.example.valuwise.model;

public class Car extends Asset {
    private String marka;
    private String model;
    private int modelYili;
    private String yakitTipi;
    private int kilometre;
    private String vitesTipi;
    private double tramerKaydi;
    private int degisenParcaSayisi;
    // Yeni alanlar
    private String kasaTipi;
    private String motorHacmi;
    private String cekis;

    public Car(String id, String marka, String model, int modelYili,
               String yakitTipi, int kilometre, String vitesTipi,
               double tramerKaydi, int degisenParcaSayisi,
               String kasaTipi, String motorHacmi, String cekis) {
        super(id);
        this.marka = marka;
        this.model = model;
        this.modelYili = modelYili;
        this.yakitTipi = yakitTipi;
        this.kilometre = kilometre;
        this.vitesTipi = vitesTipi;
        this.tramerKaydi = tramerKaydi;
        this.degisenParcaSayisi = degisenParcaSayisi;
        this.kasaTipi = kasaTipi;
        this.motorHacmi = motorHacmi;
        this.cekis = cekis;
    }

    public String getMarka()              { return marka; }
    public String getModel()              { return model; }
    public int    getModelYili()          { return modelYili; }
    public String getYakitTipi()          { return yakitTipi; }
    public int    getKilometre()          { return kilometre; }
    public String getVitesTipi()          { return vitesTipi; }
    public double getTramerKaydi()        { return tramerKaydi; }
    public int    getDegisenParcaSayisi() { return degisenParcaSayisi; }
    public String getKasaTipi()           { return kasaTipi; }
    public String getMotorHacmi()         { return motorHacmi; }
    public String getCekis()              { return cekis; }

    @Override
    public void tahminiDegerHesapla() {}
}
