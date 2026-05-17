package com.example.valuwise.service;

import com.example.valuwise.model.Listing;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import org.bson.Document;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class ListingService {

    private static ListingService instance;

    private MongoClient mongoClient;
    private MongoCollection<Document> collection;
    private boolean mongoAvailable = false;

    // Fallback in-memory store when MongoDB is unreachable
    private final List<Listing> fallbackList = new ArrayList<>();

    private ListingService() {
        try {
            mongoClient = MongoClients.create(DbConfig.MONGO_URI);
            MongoDatabase db = mongoClient.getDatabase("valuwise");
            collection = db.getCollection("ilanlar");
            // Ping to verify connectivity
            db.runCommand(new Document("ping", 1));
            mongoAvailable = true;
        } catch (Exception e) {
            System.err.println("[ListingService] MongoDB bağlantısı kurulamadı, bellekte çalışılıyor: " + e.getMessage());
            mongoAvailable = false;
        }
    }

    public static ListingService getInstance() {
        if (instance == null) {
            instance = new ListingService();
        }
        return instance;
    }

    public boolean isMongoAvailable() {
        return mongoAvailable;
    }

    // ── Write ──────────────────────────────────────────────────────────────────

    public void ilanEkle(Listing ilan) {
        if (mongoAvailable) {
            try {
                collection.insertOne(toDocument(ilan));
                return;
            } catch (Exception e) {
                System.err.println("[ListingService] insertOne hatası: " + e.getMessage());
            }
        }
        fallbackList.add(0, ilan);
    }

    public void ilanSil(String id) {
        if (mongoAvailable) {
            try {
                collection.deleteOne(Filters.eq("_id", id));
                return;
            } catch (Exception e) {
                System.err.println("[ListingService] deleteOne hatası: " + e.getMessage());
            }
        }
        fallbackList.removeIf(i -> i.getId().equals(id));
    }

    // ── Read ───────────────────────────────────────────────────────────────────

    public List<Listing> getIlanlar() {
        if (mongoAvailable) {
            try {
                List<Listing> result = new ArrayList<>();
                for (Document doc : collection.find().sort(Sorts.descending("olusturmaTarihi"))) {
                    result.add(fromDocument(doc));
                }
                return result;
            } catch (Exception e) {
                System.err.println("[ListingService] find hatası: " + e.getMessage());
            }
        }
        return new ArrayList<>(fallbackList);
    }

    public List<Listing> getIlanlarByKategori(String kategori) {
        if (kategori == null || kategori.equals("Tümü")) return getIlanlar();
        if (mongoAvailable) {
            try {
                List<Listing> result = new ArrayList<>();
                for (Document doc : collection.find(Filters.eq("kategori", kategori))
                        .sort(Sorts.descending("olusturmaTarihi"))) {
                    result.add(fromDocument(doc));
                }
                return result;
            } catch (Exception e) {
                System.err.println("[ListingService] find(kategori) hatası: " + e.getMessage());
            }
        }
        List<Listing> sonuc = new ArrayList<>();
        for (Listing ilan : fallbackList) {
            if (ilan.getKategori().equals(kategori)) sonuc.add(ilan);
        }
        return sonuc;
    }

    // ── Conversion ─────────────────────────────────────────────────────────────

    private Document toDocument(Listing ilan) {
        Document doc = new Document("_id", ilan.getId())
                .append("kategori", ilan.getKategori())
                .append("baslik", ilan.getBaslik())
                .append("aciklama", ilan.getAciklama())
                .append("fiyat", ilan.getFiyat())
                .append("iletisim", ilan.getIletisim())
                .append("tahminiDeger", ilan.getTahminiDeger())
                .append("fotografYollari", ilan.getFotografYollari())
                .append("olusturmaTarihi", localDateTimeToDate(ilan.getOlusturmaTarihi()))
                .append("detaylar", new Document(ilan.getDetaylar()));
        return doc;
    }

    private Listing fromDocument(Document doc) {
        String id           = doc.getString("_id");
        String kategori     = doc.getString("kategori");
        String baslik       = doc.getString("baslik");
        String aciklama     = doc.getString("aciklama");
        double fiyat        = doc.getDouble("fiyat");
        String iletisim     = doc.getString("iletisim");
        double tahminiDeger = doc.getDouble("tahminiDeger");
        LocalDateTime tarih = dateToLocalDateTime(doc.getDate("olusturmaTarihi"));

        Listing ilan = new Listing(id, kategori, baslik, aciklama, fiyat, iletisim, tahminiDeger, tarih);

        List<?> fotograflar = doc.getList("fotografYollari", String.class);
        if (fotograflar != null) fotograflar.forEach(f -> ilan.fotografEkle((String) f));

        Document detaylarDoc = doc.get("detaylar", Document.class);
        if (detaylarDoc != null) {
            for (Map.Entry<String, Object> entry : detaylarDoc.entrySet()) {
                ilan.detayEkle(entry.getKey(), String.valueOf(entry.getValue()));
            }
        }

        return ilan;
    }

    private Date localDateTimeToDate(LocalDateTime ldt) {
        return Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
    }

    private LocalDateTime dateToLocalDateTime(Date date) {
        if (date == null) return LocalDateTime.now();
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
}
