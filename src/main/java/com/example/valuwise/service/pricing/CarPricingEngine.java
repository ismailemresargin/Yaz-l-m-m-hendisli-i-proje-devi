package com.example.valuwise.service.pricing;

import com.example.valuwise.model.Car;

public class CarPricingEngine implements IPricingStrategy<Car> {

    private static final int    CURRENT_YEAR = 2026;
    private static final double BASE_PRICE   = 1_500_000.0;

    @Override
    public double tahminiDegerHesapla(Car car) {
        double fiyat = BASE_PRICE;

        fiyat *= getYasCarpani(CURRENT_YEAR - car.getModelYili());
        fiyat *= getKmCarpani(car.getKilometre());
        fiyat *= getYakitCarpani(car.getYakitTipi());
        fiyat *= getVitesCarpani(car.getVitesTipi());
        fiyat *= getTramerCarpani(car.getTramerKaydi());
        fiyat *= getParcaCarpani(car.getDegisenParcaSayisi());
        fiyat *= getKasaTipiCarpani(car.getKasaTipi());
        fiyat *= getCekisCarpani(car.getCekis());
        fiyat *= getMotorHacmiCarpani(car.getMotorHacmi());

        car.setTahminiDeger(fiyat);
        return fiyat;
    }

    private double getYasCarpani(int yas) {
        if (yas <= 1)  return 0.95;
        if (yas <= 3)  return 0.85;
        if (yas <= 5)  return 0.75;
        if (yas <= 8)  return 0.65;
        if (yas <= 12) return 0.55;
        if (yas <= 17) return 0.45;
        return 0.40;
    }

    private double getKmCarpani(int km) {
        if (km <= 10_000)  return 1.05;
        if (km <= 30_000)  return 1.00;
        if (km <= 50_000)  return 0.95;
        if (km <= 75_000)  return 0.88;
        if (km <= 100_000) return 0.80;
        if (km <= 150_000) return 0.70;
        if (km <= 200_000) return 0.60;
        if (km <= 300_000) return 0.50;
        return 0.42;
    }

    private double getYakitCarpani(String yakitTipi) {
        if (yakitTipi == null) return 1.00;
        return switch (yakitTipi.trim().toLowerCase()) {
            case "elektrik"     -> 1.22;
            case "hibrit"       -> 1.12;
            case "dizel"        -> 1.05;
            case "lpg"          -> 0.88;
            default             -> 1.00;
        };
    }

    private double getVitesCarpani(String vitesTipi) {
        if (vitesTipi == null) return 1.00;
        return switch (vitesTipi.trim().toLowerCase()) {
            case "otomatik"       -> 1.10;
            case "yarı otomatik"  -> 1.05;
            default               -> 1.00;
        };
    }

    private double getTramerCarpani(double tramer) {
        if (tramer <= 0)       return 1.00;
        if (tramer <= 5_000)   return 0.97;
        if (tramer <= 20_000)  return 0.88;
        if (tramer <= 50_000)  return 0.75;
        return 0.62;
    }

    private double getParcaCarpani(int parcaSayisi) {
        if (parcaSayisi <= 0) return 1.00;
        if (parcaSayisi <= 2) return 0.95;
        if (parcaSayisi <= 5) return 0.85;
        return 0.75;
    }

    private double getKasaTipiCarpani(String kasaTipi) {
        if (kasaTipi == null) return 1.00;
        return switch (kasaTipi) {
            case "SUV", "Pickup"         -> 1.15;
            case "Van / Minivan"         -> 1.08;
            case "Cabrio / Roadster"     -> 1.10;
            case "Coupe"                 -> 1.06;
            case "Station Wagon"         -> 1.03;
            case "Crossover"             -> 1.08;
            default                      -> 1.00;
        };
    }

    private double getCekisCarpani(String cekis) {
        if (cekis == null) return 1.00;
        return (cekis.contains("4x4") || cekis.contains("AWD")) ? 1.12 : 1.00;
    }

    private double getMotorHacmiCarpani(String hacim) {
        if (hacim == null) return 1.00;
        try {
            double h = Double.parseDouble(hacim.replace("+", "").trim());
            if (h >= 3.0) return 1.25;
            if (h >= 2.5) return 1.18;
            if (h >= 2.0) return 1.10;
            if (h >= 1.8) return 1.05;
            if (h <= 1.0) return 0.92;
            return 1.00;
        } catch (NumberFormatException e) { return 1.00; }
    }
}
