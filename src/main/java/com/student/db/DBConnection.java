package com.student.db;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection connect() {
        try {
            Dotenv dotenv = Dotenv.configure()
                    .directory(".")   // looks for .env in the project root
                    .ignoreIfMissing()
                    .load();

            String host     = dotenv.get("DB_HOST");
            String port     = dotenv.get("DB_PORT");
            String name     = dotenv.get("DB_NAME");
            String user     = dotenv.get("DB_USER");
            String password = dotenv.get("DB_PASSWORD");

            String url = "jdbc:postgresql://" + host + ":" + port + "/" + name + "?sslmode=require";

            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("Connected successfully!");
            return conn;

        } catch (Exception e) {
            System.err.println("Connection failed: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}