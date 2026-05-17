package com.example.valuwise.util;

import java.util.*;

public class CarVerileri {

    private static final Map<String, List<String>> MARKALAR = new LinkedHashMap<>();

    static {
        MARKALAR.put("Audi",           Arrays.asList("A1","A3","A4","A5","A6","A7","Q2","Q3","Q5","Q7","Q8","TT","e-tron"));
        MARKALAR.put("BMW",            Arrays.asList("1 Serisi","2 Serisi","3 Serisi","4 Serisi","5 Serisi","7 Serisi","X1","X2","X3","X4","X5","X6","X7","iX"));
        MARKALAR.put("Citroën",        Arrays.asList("C1","C3","C3 Aircross","C4","C4 Cactus","C5 X","Berlingo","Dispatch"));
        MARKALAR.put("Dacia",          Arrays.asList("Duster","Sandero","Logan","Spring","Jogger","Dokker"));
        MARKALAR.put("Fiat",           Arrays.asList("Egea","Egea Cross","Tipo","500","Panda","Doblo","Ducato","Bravo","Punto","Tempra"));
        MARKALAR.put("Ford",           Arrays.asList("Fiesta","Focus","Mondeo","Mustang","Puma","Kuga","Ranger","Transit","Transit Connect","Tourneo"));
        MARKALAR.put("Honda",          Arrays.asList("Civic","Jazz","CR-V","HR-V","Accord","City","e"));
        MARKALAR.put("Hyundai",        Arrays.asList("i10","i20","i30","i40","Elantra","Tucson","Santa Fe","Kona","Ioniq 5","NEXO"));
        MARKALAR.put("Kia",            Arrays.asList("Picanto","Rio","Ceed","Pro Ceed","Sportage","Sorento","Stonic","Niro","EV6","Carnival"));
        MARKALAR.put("Land Rover",     Arrays.asList("Discovery","Discovery Sport","Defender","Range Rover","Range Rover Sport","Range Rover Evoque"));
        MARKALAR.put("Mazda",          Arrays.asList("Mazda2","Mazda3","Mazda6","CX-3","CX-30","CX-5","CX-60","MX-5"));
        MARKALAR.put("Mercedes-Benz",  Arrays.asList("A Serisi","B Serisi","C Serisi","E Serisi","S Serisi","CLA","CLS","GLA","GLB","GLC","GLE","GLS","Sprinter","Vito"));
        MARKALAR.put("Mitsubishi",     Arrays.asList("Colt","Eclipse Cross","Outlander","ASX","L200","Galant","Space Star"));
        MARKALAR.put("Nissan",         Arrays.asList("Micra","Note","Juke","Qashqai","X-Trail","Navara","Leaf","Ariya"));
        MARKALAR.put("Opel",           Arrays.asList("Corsa","Astra","Insignia","Mokka","Crossland","Grandland","Zafira","Vectra","Combo"));
        MARKALAR.put("Peugeot",        Arrays.asList("108","208","308","508","2008","3008","5008","Partner","Expert"));
        MARKALAR.put("Porsche",        Arrays.asList("Cayenne","Macan","Panamera","911","Boxster","Cayman","Taycan"));
        MARKALAR.put("Renault",        Arrays.asList("Clio","Megane","Laguna","Symbol","Fluence","Zoe","Kadjar","Captur","Arkana","Austral","Kangoo","Trafic"));
        MARKALAR.put("SEAT",           Arrays.asList("Ibiza","Leon","Arona","Ateca","Tarraco","Toledo"));
        MARKALAR.put("Skoda",          Arrays.asList("Fabia","Octavia","Superb","Karoq","Kodiaq","Kamiq","Scala","Enyaq"));
        MARKALAR.put("Suzuki",         Arrays.asList("Swift","Baleno","Vitara","S-Cross","Jimny","SX4","Across"));
        MARKALAR.put("Tesla",          Arrays.asList("Model 3","Model S","Model X","Model Y","Cybertruck"));
        MARKALAR.put("Tofaş",         Arrays.asList("Doğan","Şahin","Kartal","Serçe","Kadet","Bora"));
        MARKALAR.put("Toyota",         Arrays.asList("Yaris","Yaris Cross","Corolla","Corolla Cross","Auris","Avensis","Camry","C-HR","RAV4","Land Cruiser","Hilux","bZ4X"));
        MARKALAR.put("Volkswagen",     Arrays.asList("Polo","Golf","Passat","Arteon","T-Cross","T-Roc","Tiguan","Touareg","ID.3","ID.4","Transporter","Caddy"));
        MARKALAR.put("Volvo",          Arrays.asList("V40","V60","V90","S60","S90","XC40","XC60","XC90","C40"));
        MARKALAR.put("Alfa Romeo",     Arrays.asList("Giulia","Stelvio","Tonale","Giulietta","147","156","159"));
        MARKALAR.put("Chevrolet",      Arrays.asList("Spark","Cruze","Aveo","Captiva","Camaro","Trax"));
        MARKALAR.put("Jeep",           Arrays.asList("Renegade","Compass","Cherokee","Grand Cherokee","Wrangler","Gladiator"));
    }

    public static List<String> getMarkalar()               { return new ArrayList<>(MARKALAR.keySet()); }
    public static List<String> getModeller(String marka)   { return MARKALAR.getOrDefault(marka, new ArrayList<>()); }

    public static List<String> getYillar() {
        List<String> liste = new ArrayList<>();
        for (int y = 2026; y >= 1990; y--) liste.add(String.valueOf(y));
        return liste;
    }

    public static List<String> getKmAraliklari() {
        return Arrays.asList(
            "Sıfır (0 km)", "1 - 10.000 km", "10.001 - 30.000 km",
            "30.001 - 50.000 km", "50.001 - 75.000 km", "75.001 - 100.000 km",
            "100.001 - 150.000 km", "150.001 - 200.000 km",
            "200.001 - 300.000 km", "300.001 km+"
        );
    }

    public static List<String> getTramerAraliklari() {
        return Arrays.asList("Yok", "1 - 5.000 ₺", "5.001 - 20.000 ₺", "20.001 - 50.000 ₺", "50.001 ₺ +");
    }

    public static List<String> getDegisenParca() {
        return Arrays.asList("Hiç değişen yok", "1 parça", "2 parça", "3 parça", "4 parça", "5 parça", "5 parçadan fazla");
    }

    public static List<String> getKasaTipleri() {
        return Arrays.asList("Sedan", "Hatchback", "SUV", "Crossover", "Station Wagon", "Pickup", "Cabrio / Roadster", "Van / Minivan", "Coupe");
    }

    public static List<String> getMotorHacmi() {
        return Arrays.asList("0.9", "1.0", "1.2", "1.3", "1.4", "1.5", "1.6", "1.8", "2.0", "2.5", "3.0", "3.0+");
    }

    public static List<String> getCekisSecenekleri() {
        return Arrays.asList("Önden Çekiş (FWD)", "Arkadan İtiş (RWD)", "4x4 / AWD");
    }

    public static List<String> getRenkler() {
        return Arrays.asList("Beyaz", "Siyah", "Gri", "Gümüş / Metalik", "Kırmızı", "Mavi",
            "Lacivert", "Yeşil", "Kahverengi / Bej", "Sarı / Altın", "Turuncu", "Bordo", "Mor");
    }

    // --- Dönüştürücüler ---

    public static int kmDeger(String aralik) {
        return switch (aralik) {
            case "Sıfır (0 km)"         ->      0;
            case "1 - 10.000 km"        ->   5_000;
            case "10.001 - 30.000 km"   ->  20_000;
            case "30.001 - 50.000 km"   ->  40_000;
            case "50.001 - 75.000 km"   ->  62_500;
            case "75.001 - 100.000 km"  ->  87_500;
            case "100.001 - 150.000 km" -> 125_000;
            case "150.001 - 200.000 km" -> 175_000;
            case "200.001 - 300.000 km" -> 250_000;
            default                     -> 350_000;
        };
    }

    public static double tramerDeger(String aralik) {
        return switch (aralik) {
            case "Yok"               ->      0;
            case "1 - 5.000 ₺"      ->  2_500;
            case "5.001 - 20.000 ₺" -> 12_500;
            case "20.001 - 50.000 ₺"-> 35_000;
            default                  -> 75_000;
        };
    }

    public static int parcaDeger(String secim) {
        return switch (secim) {
            case "Hiç değişen yok"  -> 0;
            case "1 parça"          -> 1;
            case "2 parça"          -> 2;
            case "3 parça"          -> 3;
            case "4 parça"          -> 4;
            case "5 parça"          -> 5;
            default                 -> 6;
        };
    }
}
