package com.example.valuwise.service.pricing;

import com.example.valuwise.model.Pc;

public class PcPricingEngine implements IPricingStrategy<Pc> {

    // 2026 Yılı İçin Referans Taban Fiyatlar
    private static final double KASA_TABAN = 8000.0;
    private static final double CPU_TABAN = 4000.0;
    private static final double GPU_TABAN = 6000.0;
    private static final double RAM_TABAN = 2000.0;     // 8GB baz fiyatı
    private static final double DEP_TABAN = 1000.0;     // 256GB baz fiyatı

    @Override
    public double tahminiDegerHesapla(Pc pc) {

        // ==========================================
        // 1. KASA VE MARKA MALİYETİ
        // ==========================================
        double kasaKatsayi = 1.0;
        String marka = pc.getMarka() != null ? pc.getMarka().toLowerCase() : "";
        String model = pc.getModelAilesi() != null ? pc.getModelAilesi().toLowerCase() : "";

        if (marka.contains("apple")) kasaKatsayi = 3.0;
        else if (model.contains("rog") || model.contains("legion") || model.contains("alienware") || model.contains("titan")) kasaKatsayi = 2.5;
        else if (model.contains("workstation") || model.contains("zbook") || model.contains("thinkpad") || model.contains("xps")) kasaKatsayi = 2.0;
        else if (model.contains("tuf") || model.contains("victus") || model.contains("nitro") || model.contains("loq")) kasaKatsayi = 1.5;

        double kasaFiyati = KASA_TABAN * kasaKatsayi;

        String cihazTipi = pc.getCihazTipi() != null ? pc.getCihazTipi().toLowerCase() : "";
        if (cihazTipi.contains("dizüstü")) {
            kasaFiyati *= 1.6;

            int batarya = pc.getBataryaSagligiYuzdesi();
            if (batarya <= 0) kasaFiyati *= 0.50;
            else if (batarya < 80) kasaFiyati *= 0.85;
        }

        // ==========================================
        // 2. İŞLEMCİ (CPU) MALİYETİ
        // ==========================================
        double cpuKatsayi = 1.0;
        String islemciAilesi = pc.getIslemciAilesi() != null ? pc.getIslemciAilesi().toLowerCase() : "";

        if (islemciAilesi.contains("i9") || islemciAilesi.contains("ryzen 9") || islemciAilesi.contains("ultra 9") || islemciAilesi.contains("max") || islemciAilesi.contains("threadripper")) cpuKatsayi = 10.0;
        else if (islemciAilesi.contains("i7") || islemciAilesi.contains("ryzen 7") || islemciAilesi.contains("ultra 7") || islemciAilesi.contains("pro")) cpuKatsayi = 5.0;
        else if (islemciAilesi.contains("i5") || islemciAilesi.contains("ryzen 5") || islemciAilesi.contains("ultra 5") || islemciAilesi.contains("m1") || islemciAilesi.contains("m2") || islemciAilesi.contains("m3")) cpuKatsayi = 2.5;

        double cpuFiyati = CPU_TABAN * cpuKatsayi;

        double nesilKatsayi = 1.0;
        int nesil = pc.getIslemciNesli();

        if (nesil == 0) {
            if (islemciAilesi.contains("m")) nesilKatsayi = 1.20;
            else nesilKatsayi = 0.60;
        } else if (nesil < 100) { // INTEL
            if (nesil >= 14) nesilKatsayi = 1.35;
            else if (nesil == 13) nesilKatsayi = 1.20;
            else if (nesil == 12) nesilKatsayi = 1.10;
            else if (nesil <= 9) nesilKatsayi = 0.70;
        } else { // AMD
            if (nesil >= 9000) nesilKatsayi = 1.35;
            else if (nesil >= 7000) nesilKatsayi = 1.20;
            else if (nesil >= 5000) nesilKatsayi = 1.05;
            else if (nesil <= 4000) nesilKatsayi = 0.70;
        }
        cpuFiyati *= nesilKatsayi;

        // ==========================================
        // 3. EKRAN KARTI (GPU) MALİYETİ
        // ==========================================
        double gpuKatsayi = 0.0;
        String gpu = pc.getEkranKartiModeli() != null ? pc.getEkranKartiModeli().toLowerCase() : "";

        if (gpu.contains("dahili")) gpuKatsayi = 0.5;
        else if (gpu.contains("4090") || gpu.contains("7900")) gpuKatsayi = 18.0;
        else if (gpu.contains("4080") || gpu.contains("4070 ti") || gpu.contains("7800") || gpu.contains("3090")) gpuKatsayi = 11.0;
        else if (gpu.contains("4070") || gpu.contains("3080") || gpu.contains("7700") || gpu.contains("6900")) gpuKatsayi = 6.5; // Yükseltildi
        else if (gpu.contains("4060") || gpu.contains("3070") || gpu.contains("6800") || gpu.contains("7600")) gpuKatsayi = 4.0; // Yükseltildi
        else if (gpu.contains("4050") || gpu.contains("3060") || gpu.contains("2080") || gpu.contains("6600") || gpu.contains("a770")) gpuKatsayi = 2.5; // Yükseltildi
        else if (gpu.contains("3050") || gpu.contains("2060") || gpu.contains("1660") || gpu.contains("a750")) gpuKatsayi = 1.2;
        else if (!gpu.contains("seçiniz") && !gpu.isEmpty()) gpuKatsayi = 0.5;

        double gpuFiyati = GPU_TABAN * gpuKatsayi;

        // ==========================================
        // 4. RAM MALİYETİ
        // ==========================================
        double ramKatsayi = (double) pc.getRamKapasitesiGB() / 8.0;
        double ramFiyati = RAM_TABAN * ramKatsayi;

        String ramTipi = pc.getRamTipi() != null ? pc.getRamTipi().toUpperCase() : "";

        // TEKNOLOJİ FARKI AÇILDI: DDR5 artık %45 daha değerli hesaplanıyor.
        if (ramTipi.contains("DDR5") || ramTipi.contains("LPDDR5")) ramFiyati *= 1.45;
        else if (ramTipi.contains("DDR3")) ramFiyati *= 0.50; // DDR3'ün değeri iyice kırıldı

        // ==========================================
        // 5. DEPOLAMA MALİYETİ
        // ==========================================
        double depKatsayi = (double) pc.getDepolamaKapasitesiGB() / 256.0;
        double depFiyati = DEP_TABAN * depKatsayi;

        String depolamaTipi = pc.getDepolamaTipi() != null ? pc.getDepolamaTipi().toLowerCase() : "";

        // TEKNOLOJİ FARKI AÇILDI: Gen4/Gen5 SSD artık %40 daha değerli hesaplanıyor.
        if (depolamaTipi.contains("gen4") || depolamaTipi.contains("gen5")) depFiyati *= 1.40;
        else if (depolamaTipi.contains("sata")) depFiyati *= 0.70;
        else if (depolamaTipi.contains("hdd")) depFiyati *= 0.40; // HDD'nin değeri iyice kırıldı

        // ==========================================
        // 6. FİYAT BİRLEŞTİRME VE AMORTİSMAN
        // ==========================================
        double hamDonanimFiyati = kasaFiyati + cpuFiyati + gpuFiyati + ramFiyati + depFiyati;

        int yas = pc.getCihazYasiYil();
        double amortismanKatsayisi = 1.0;

        if (yas == 1) amortismanKatsayisi = 0.85;
        else if (yas == 2) amortismanKatsayisi = 0.75;
        else if (yas == 3) amortismanKatsayisi = 0.65;
        else if (yas > 3) amortismanKatsayisi = 0.65 - ((yas - 3) * 0.08);

        if (amortismanKatsayisi < 0.30) amortismanKatsayisi = 0.30;

        double nihaiFiyat = hamDonanimFiyati * amortismanKatsayisi;

        // ==========================================
        // 7. KOZMETİK VE GARANTİ
        // ==========================================
        if (pc.isKozmetikHasarVarMi()) nihaiFiyat *= 0.85;
        if (pc.isGarantisiVarMi()) nihaiFiyat *= 1.05;

        if (nihaiFiyat < 4000) nihaiFiyat = 4000;

        pc.setTahminiDeger(nihaiFiyat);
        return nihaiFiyat;
    }
}