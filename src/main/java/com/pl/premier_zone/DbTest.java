package com.pl.premier_zone;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DbTest {

    public static void main(String[] args) {

        String url = "jdbc:postgresql://localhost:5432/prem_stats";
        String username = "postgres";
        String password = "123456789";

        try {
            // Connects Java to PostgreSQL
            Connection con = DriverManager.getConnection(
                    url, username, password
            );

            System.out.println("Database connected successfully!");

            // Executes a simple SQL query
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT current_database()");

            while (rs.next()) {
                System.out.println("Database: " + rs.getString(1));
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}