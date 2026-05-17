package com.example.valuwise.service;

import com.example.valuwise.model.User;
import com.example.valuwise.util.PasswordUtils;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import org.bson.Document;

public class UserService {

    private static UserService instance;

    private MongoCollection<Document> collection;
    private boolean mongoAvailable = false;

    private UserService() {
        try {
            MongoClient client = MongoClients.create(DbConfig.MONGO_URI);
            MongoDatabase db = client.getDatabase("valuwise");
            collection = db.getCollection("kullanicilar");
            // Kullanıcı adı benzersiz olsun
            collection.createIndex(new Document("kullaniciAdi", 1), new IndexOptions().unique(true));
            mongoAvailable = true;
        } catch (Exception e) {
            System.err.println("[UserService] MongoDB bağlantısı kurulamadı: " + e.getMessage());
        }
    }

    public static UserService getInstance() {
        if (instance == null) instance = new UserService();
        return instance;
    }

    public boolean isMongoAvailable() { return mongoAvailable; }

    /**
     * Yeni kullanıcı oluşturur. Kullanıcı adı zaten varsa null döner.
     */
    public User kullaniciOlustur(String kullaniciAdi, String sifre) {
        if (!mongoAvailable) return null;
        try {
            String id   = "USR-" + System.currentTimeMillis();
            String hash = PasswordUtils.hash(sifre);
            Document doc = new Document("_id", id)
                    .append("kullaniciAdi", kullaniciAdi)
                    .append("sifreHash", hash);
            collection.insertOne(doc);
            return new User(id, kullaniciAdi, hash);
        } catch (Exception e) {
            // Duplicate key → kullanıcı adı alınmış
            return null;
        }
    }

    /**
     * Giriş yapar. Bilgiler yanlışsa null döner.
     */
    public User girisYap(String kullaniciAdi, String sifre) {
        if (!mongoAvailable) return null;
        try {
            Document doc = collection.find(Filters.eq("kullaniciAdi", kullaniciAdi)).first();
            if (doc == null) return null;
            if (!PasswordUtils.verify(sifre, doc.getString("sifreHash"))) return null;
            return new User(doc.getString("_id"), doc.getString("kullaniciAdi"), doc.getString("sifreHash"));
        } catch (Exception e) {
            System.err.println("[UserService] girisYap hatası: " + e.getMessage());
            return null;
        }
    }
}
