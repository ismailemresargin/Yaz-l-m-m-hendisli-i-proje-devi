package com.example.valuwise.service.pricing;

import com.example.valuwise.model.House;
import com.example.valuwise.util.BolgeFiyatManager;

public class HousePricingEngine {
    public double tahminiDegerHesapla(House house) {
        // baz fiyat
        double m2BirimFiyati = BolgeFiyatManager.getBirimFiyat(house.getAdres(), house.getIlce());
        double tabanFiyat = house.getMetrekare() * m2BirimFiyati;

        double carpan = 1.0;

        // konut tipi carpanlari piyasa gercegine cektik
        switch (house.getKonutTipi()) {
            case "Yalı / Yalı Dairesi": carpan *= 3.0; break;
            case "Villa": carpan *= 1.8; break;
            case "Rezidans": carpan *= 1.35; break;
            case "Yazlık": carpan *= 1.20; break;
            case "Müstakil Ev": carpan *= 1.10; break;
            case "Daire": carpan *= 1.0; break;
            case "Köy Evi": carpan *= 0.80; break;
            case "Prefabrik Ev": carpan *= 0.65; break;
            case "Gecekondu": carpan *= 0.45; break;
        }

        // isitma tipi
        if (house.getIsinmaTipi() != null) {
            switch (house.getIsinmaTipi()) {
                case "Kombi (Doğalgaz)": carpan *= 1.05; break; // katar
                case "Merkezi": carpan *= 1.02; break;
                case "Soba": carpan *= 0.85; break;
                case "Klima": carpan *= 0.90; break;
                case "Elektrikli Isıtıcı": carpan *= 0.88; break;
                case "Yok": carpan *= 0.75; break;
            }
        }

        // kat avantaji
        int kat = house.getBulunduguKat();
        if (kat == 0) carpan *= 0.90; // giris kat ucuz
        else if (kat >= 1 && kat <= 5) carpan *= 1.03; // ideal ara kat pahali
        else if (kat > 5) carpan *= 1.05; // yuksek kat pahali

        // yipranma payi veya yapim asamasi (topraktan) indirimi
        if (house.getBinaYasi() == -1) {
            carpan *= 0.85; // yapim asamasinda ise fiyati direkt yuzde 15 dusur
        } else {
            // normal bitmis evler icin yipranma hesabi
            double yipranmaPayi = house.getBinaYasi() * 0.01;
            if (yipranmaPayi > 0.60) yipranmaPayi = 0.60;
            carpan *= (1.0 - yipranmaPayi);
        }

        // ekstra ozellikler yuzdelikler
        if (house.isKrediyeUygunMu()) carpan *= 1.05;
        if (house.isBalkonVarMi()) carpan *= 1.02;
        if (house.isDepremeDayanikliMi()) carpan *= 1.25;
        if (house.isEsyaliMi()) carpan *= 1.15;

        // oda ve banyo bonusu sabit para yerine ufak oransal duzeltmeler
        // standart odayi baz aliyoruz ustu artirir alti dusurur
        carpan *= (1.0 + ((house.getOdaSayisi() - 3) * 0.02));
        carpan *= (1.0 + ((house.getBanyoSayisi() - 1) * 0.02));

        // ana carpim islemi
        double hesaplananDeger = tabanFiyat * carpan;

        // sabit eklentiler en son eklenir ki oranlari sisirmesin
        if (house.isDenizManzarasiVarMi()) hesaplananDeger += 600000;
        if (house.isOtoparkVarMi()) hesaplananDeger += 150000;
        if (house.isAsansorVarMi()) hesaplananDeger += 100000;

        // sifirin altina dusmesini engelleyen kilit
        house.setTahminiDeger(Math.max(hesaplananDeger, 50000));
        return house.getTahminiDeger();
    }
}