package com.example.valuwise.service.pricing;

import com.example.valuwise.model.Car;

import java.util.HashMap;
import java.util.Map;

public class CarPricingEngine implements IPricingStrategy<Car> {

    private static final int CURRENT_YEAR = 2026;

    private static final Map<String, Map<String, Integer>> SIFIR_FIYAT = new HashMap<>();
    private static final Map<String, Integer> MARKA_ORTALAMA = new HashMap<>();

    static {
        // Fiyatlar: Mayıs 2026 arabam.com sıfır fiyatları (premium markalar için ÖTV etkisi nedeniyle
        // piyasa ikinci el değerine göre ~%80 düzeltme uygulandı)

        ekle("Audi",
             "A1",2_800_000, "A3",3_400_000, "A4",4_500_000, "A5",5_200_000,
             "A6",6_300_000, "A7",7_500_000, "Q2",3_200_000, "Q3",4_200_000,
             "Q5",5_800_000, "Q7",9_000_000, "Q8",10_500_000, "TT",5_000_000, "e-tron",6_500_000);

        ekle("BMW",
             "1 Serisi",2_600_000, "2 Serisi",3_000_000, "3 Serisi",4_800_000,
             "4 Serisi",5_200_000, "5 Serisi",6_800_000, "7 Serisi",16_500_000,
             "X1",3_200_000, "X2",3_500_000, "X3",4_800_000, "X4",5_500_000,
             "X5",13_500_000, "X6",14_500_000, "X7",18_000_000, "iX",6_500_000);

        ekle("Citroën",
             "C1",1_000_000, "C3",1_400_000, "C3 Aircross",1_600_000,
             "C4",1_800_000, "C4 Cactus",1_600_000, "C5 X",2_400_000,
             "Berlingo",1_500_000, "Dispatch",1_800_000);

        ekle("Dacia",
             "Duster",1_825_000, "Sandero",1_295_000, "Logan",1_100_000,
             "Spring",1_200_000, "Jogger",1_500_000, "Dokker",1_200_000);

        ekle("Fiat",
             "Egea",1_500_000, "Egea Cross",1_750_000, "Tipo",1_400_000,
             "500",1_400_000, "Panda",1_200_000, "Doblo",1_600_000, "Ducato",2_000_000,
             "Bravo",1_200_000, "Punto",1_100_000, "Tempra",1_100_000);

        ekle("Ford",
             "Fiesta",1_500_000, "Focus",2_000_000, "Mondeo",2_400_000,
             "Mustang",7_000_000, "Puma",2_100_000, "Kuga",2_700_000,
             "Ranger",3_500_000, "Transit",2_200_000, "Transit Connect",1_800_000, "Tourneo",2_400_000);

        ekle("Honda",
             "Civic",2_400_000, "Jazz",1_730_000, "CR-V",5_000_000,
             "HR-V",2_600_000, "Accord",3_000_000, "City",1_700_000, "e",2_000_000);

        ekle("Hyundai",
             "i10",1_200_000, "i20",1_600_000, "i30",2_100_000, "i40",2_200_000,
             "Elantra",2_200_000, "Tucson",2_700_000, "Santa Fe",4_500_000,
             "Kona",2_200_000, "Ioniq 5",3_500_000, "NEXO",4_500_000);

        ekle("Kia",
             "Picanto",1_350_000, "Rio",1_500_000, "Ceed",2_070_000, "Pro Ceed",2_300_000,
             "Sportage",2_250_000, "Sorento",6_400_000, "Stonic",1_740_000,
             "Niro",2_300_000, "EV6",3_760_000, "Carnival",3_500_000);

        ekle("Land Rover",
             "Discovery",14_500_000, "Discovery Sport",7_500_000,
             "Defender",12_000_000, "Range Rover",26_000_000,
             "Range Rover Sport",22_000_000, "Range Rover Evoque",6_350_000);

        ekle("Mazda",
             "Mazda2",1_500_000, "Mazda3",2_100_000, "Mazda6",2_600_000,
             "CX-3",1_900_000, "CX-30",2_300_000, "CX-5",2_900_000,
             "CX-60",4_000_000, "MX-5",3_500_000);

        ekle("Mercedes-Benz",
             "A Serisi",2_800_000, "B Serisi",2_500_000, "C Serisi",5_100_000,
             "E Serisi",7_500_000, "S Serisi",14_000_000, "CLA",3_600_000, "CLS",8_000_000,
             "GLA",3_500_000, "GLB",4_000_000, "GLC",5_800_000, "GLE",9_500_000,
             "GLS",13_000_000, "Sprinter",3_000_000, "Vito",2_800_000);

        ekle("Mitsubishi",
             "Colt",1_300_000, "Eclipse Cross",2_000_000, "Outlander",2_800_000,
             "ASX",1_700_000, "L200",2_500_000, "Galant",1_000_000, "Space Star",1_100_000);

        ekle("Nissan",
             "Micra",1_400_000, "Note",1_300_000, "Juke",2_100_000,
             "Qashqai",2_700_000, "X-Trail",5_100_000, "Navara",2_800_000,
             "Leaf",2_500_000, "Ariya",3_500_000);

        ekle("Opel",
             "Corsa",1_550_000, "Astra",2_000_000, "Insignia",2_200_000,
             "Mokka",2_000_000, "Crossland",1_800_000, "Grandland",2_500_000,
             "Zafira",1_800_000, "Vectra",1_200_000, "Combo",1_600_000);

        ekle("Peugeot",
             "108",1_100_000, "208",1_700_000, "308",2_000_000, "408",2_175_000, "508",3_000_000,
             "2008",2_200_000, "3008",2_850_000, "5008",3_300_000,
             "Partner",1_400_000, "Expert",1_800_000);

        ekle("Porsche",
             "Cayenne",15_000_000, "Macan",10_000_000, "Panamera",15_000_000,
             "911",22_000_000, "Boxster",9_000_000, "Cayman",10_000_000, "Taycan",12_000_000);

        ekle("Renault",
             "Clio",1_735_000, "Megane",2_000_000, "Laguna",1_700_000,
             "Symbol",1_300_000, "Fluence",1_600_000, "Zoe",1_800_000, "Kadjar",2_000_000,
             "Captur",1_900_000, "Arkana",2_100_000, "Austral",2_500_000,
             "Kangoo",1_500_000, "Trafic",2_200_000);

        ekle("SEAT",
             "Ibiza",1_650_000, "Leon",2_250_000, "Arona",1_750_000,
             "Ateca",2_600_000, "Tarraco",3_200_000, "Toledo",1_700_000);

        ekle("Skoda",
             "Fabia",1_835_000, "Octavia",2_650_000, "Superb",3_800_000,
             "Karoq",3_200_000, "Kodiaq",3_700_000, "Kamiq",2_030_000,
             "Scala",1_900_000, "Enyaq",3_700_000);

        ekle("Suzuki",
             "Swift",2_080_000, "Baleno",1_400_000, "Vitara",2_070_000,
             "S-Cross",2_210_000, "Jimny",2_500_000, "SX4",1_500_000, "Across",2_800_000);

        ekle("Tesla",
             "Model 3",2_800_000, "Model S",5_500_000, "Model X",6_500_000,
             "Model Y",2_475_000, "Cybertruck",6_000_000);

        // Tofaş: Klasik araçlar; baz fiyat, 30+ yaş çarpanı uygulandığında gerçek
        // piyasa değerlerine (~250-350K) ulaşacak şekilde ayarlanmıştır.
        ekle("Tofaş",
             "Doğan",1_100_000, "Şahin",1_000_000, "Kartal",950_000,
             "Serçe",800_000, "Kadet",1_000_000, "Bora",1_000_000);

        ekle("Toyota",
             "Yaris",1_700_000, "Yaris Cross",2_000_000, "Corolla",2_200_000,
             "Corolla Cross",2_500_000, "Auris",1_800_000, "Avensis",2_000_000,
             "Camry",3_200_000, "C-HR",2_300_000, "RAV4",3_500_000,
             "Land Cruiser",17_500_000, "Hilux",3_200_000, "bZ4X",3_800_000);

        ekle("Volkswagen",
             "Polo",1_700_000, "Golf",2_200_000, "Passat",3_500_000,
             "Arteon",4_000_000, "T-Cross",2_000_000, "T-Roc",2_300_000,
             "Tiguan",3_350_000, "Touareg",10_700_000, "ID.3",2_800_000,
             "ID.4",3_500_000, "Transporter",2_800_000, "Caddy",2_000_000);

        ekle("Volvo",
             "V40",2_800_000, "V60",5_100_000, "V90",6_000_000,
             "S60",4_500_000, "S90",6_000_000, "XC40",3_800_000,
             "XC60",6_200_000, "XC90",9_500_000, "C40",4_000_000);

        ekle("Alfa Romeo",
             "Giulia",4_000_000, "Stelvio",5_000_000, "Tonale",3_300_000,
             "Giulietta",2_200_000, "147",1_000_000, "156",1_200_000, "159",1_700_000);

        ekle("Chevrolet",
             "Spark",1_000_000, "Cruze",1_400_000, "Aveo",1_100_000,
             "Captiva",1_800_000, "Camaro",5_000_000, "Trax",1_500_000);

        ekle("Jeep",
             "Renegade",2_800_000, "Compass",3_000_000, "Cherokee",5_500_000,
             "Grand Cherokee",8_000_000, "Wrangler",7_000_000, "Gladiator",6_500_000);

        for (var entry : SIFIR_FIYAT.entrySet()) {
            long toplam = 0;
            int sayac = 0;
            for (int f : entry.getValue().values()) { toplam += f; sayac++; }
            MARKA_ORTALAMA.put(entry.getKey(), (int) (toplam / sayac));
        }
    }

    private static void ekle(String marka, Object... modelFiyatlar) {
        Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i < modelFiyatlar.length; i += 2) {
            map.put((String) modelFiyatlar[i], (Integer) modelFiyatlar[i + 1]);
        }
        SIFIR_FIYAT.put(marka, map);
    }

    @Override
    public double tahminiDegerHesapla(Car car) {
        double tabanFiyat = getTabanFiyat(car.getMarka(), car.getModel());

        double fiyat = tabanFiyat;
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

    private double getTabanFiyat(String marka, String model) {
        Map<String, Integer> modeller = SIFIR_FIYAT.get(marka);
        if (modeller != null) {
            Integer fiyat = modeller.get(model);
            if (fiyat != null) return fiyat;
        }
        return MARKA_ORTALAMA.getOrDefault(marka, 2_000_000);
    }

    // Kalibrasyon: Fiat Egea, BMW 320i, VW Golf, Renault Clio, Hyundai Tucson,
    // Mercedes C Serisi gerçek ikinci el verilerine göre ayarlandı (Mayıs 2026).
    // Not: Türkiye'de ithal araçlar yerel üretimden daha yüksek değer korur (ÖTV etkisi).
    private double getYasCarpani(int yas) {
        if (yas <= 0)  return 1.00;
        if (yas <= 1)  return 0.88;
        if (yas <= 3)  return 0.76;
        if (yas <= 5)  return 0.68;
        if (yas <= 8)  return 0.64;
        if (yas <= 12) return 0.50;
        if (yas <= 17) return 0.39;
        return 0.30;
    }

    private double getKmCarpani(int km) {
        if (km <= 5_000)   return 1.02;
        if (km <= 15_000)  return 1.00;
        if (km <= 30_000)  return 0.97;
        if (km <= 50_000)  return 0.94;
        if (km <= 75_000)  return 0.89;
        if (km <= 100_000) return 0.85;
        if (km <= 150_000) return 0.79;
        if (km <= 200_000) return 0.71;
        if (km <= 300_000) return 0.62;
        return 0.52;
    }

    private double getYakitCarpani(String yakitTipi) {
        if (yakitTipi == null) return 1.00;
        return switch (yakitTipi.trim().toLowerCase()) {
            case "elektrik" -> 1.07;
            case "hibrit"   -> 1.05;
            case "dizel"    -> 1.03;
            case "lpg"      -> 0.95;
            default         -> 1.00;
        };
    }

    private double getVitesCarpani(String vitesTipi) {
        if (vitesTipi == null) return 1.00;
        return switch (vitesTipi.trim().toLowerCase()) {
            case "otomatik"      -> 1.03;
            case "yarı otomatik" -> 1.01;
            default              -> 0.97;
        };
    }

    private double getTramerCarpani(double tramer) {
        if (tramer <= 0)       return 1.00;
        if (tramer <= 5_000)   return 0.97;
        if (tramer <= 20_000)  return 0.91;
        if (tramer <= 50_000)  return 0.82;
        return 0.67;
    }

    private double getParcaCarpani(int parcaSayisi) {
        if (parcaSayisi <= 0) return 1.00;
        if (parcaSayisi <= 2) return 0.95;
        if (parcaSayisi <= 5) return 0.87;
        return 0.76;
    }

    private double getKasaTipiCarpani(String kasaTipi) {
        if (kasaTipi == null) return 1.00;
        return switch (kasaTipi) {
            case "SUV", "Pickup"         -> 1.04;
            case "Van / Minivan",
                 "Cabrio / Roadster"     -> 1.03;
            case "Coupe", "Crossover"    -> 1.02;
            case "Station Wagon"         -> 1.01;
            default                      -> 1.00;
        };
    }

    private double getCekisCarpani(String cekis) {
        if (cekis == null) return 1.00;
        return (cekis.contains("4x4") || cekis.contains("AWD")) ? 1.04 : 1.00;
    }

    private double getMotorHacmiCarpani(String hacim) {
        if (hacim == null) return 1.00;
        try {
            double h = Double.parseDouble(hacim.replace("+", "").trim());
            if (h >= 3.0) return 1.07;
            if (h >= 2.5) return 1.05;
            if (h >= 2.0) return 1.03;
            if (h >= 1.8) return 1.01;
            if (h <= 1.0) return 0.97;
            return 1.00;
        } catch (NumberFormatException e) { return 1.00; }
    }
}
