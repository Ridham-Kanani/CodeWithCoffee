package com.codewithcoffee.helper;

import io.github.cdimascio.dotenv.Dotenv;

public class DotEnvLoader {
    public static void loadEnv() {
        Dotenv dotenv = Dotenv.load();

        setIfPresent(dotenv, "SERVER_PORT");
        setIfPresent(dotenv, "DB_USER");
        setIfPresent(dotenv, "DB_PASSWORD");
        setIfPresent(dotenv, "CLOUDINARY_CLOUD_NAME");
        setIfPresent(dotenv, "CLOUDINARY_KEY");
        setIfPresent(dotenv, "CLOUDINARY_SECRET");
        setIfPresent(dotenv, "JWT_SECRET");
        setIfPresent(dotenv, "ELASTIC_UNAME");
        setIfPresent(dotenv, "ELASTIC_PASSWORD");
        setIfPresent(dotenv, "REDIS_HOST");
    }

    private static void setIfPresent(Dotenv dotenv, String key) {
        String value = dotenv.get(key);
        if (value != null) {
            System.setProperty(key, value);
        }
    }
}