package com.example.valuwise.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

class DbConfig {
    static final String MONGO_URI;

    static {
        Properties props = new Properties();
        try (InputStream in = DbConfig.class.getResourceAsStream("/com/example/valuwise/db.properties")) {
            if (in != null) props.load(in);
        } catch (IOException ignored) {}
        MONGO_URI = props.getProperty("mongo.uri", "mongodb://localhost:27017");
    }
}
