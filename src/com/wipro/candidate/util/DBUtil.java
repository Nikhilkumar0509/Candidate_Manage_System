package com.wipro.candidate.util;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBUtil {
    public static Connection getDBConn() {
        Connection conn = null;
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Database connection details - UPDATE THESE FOR YOUR SYSTEM
            String url = "jdbc:mysql://localhost:3306/candidatemanagementsystem";
            String username = "root";  // Change to your MySQL username
            String password = "nani@3011";   // Change to your MySQL password
            
            conn = DriverManager.getConnection(url, username, password);
            System.out.println("Database connected successfully!");
            
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found. Please add mysql-connector-java.jar to your classpath.");
        } catch (Exception e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }
        return conn;
    }
}