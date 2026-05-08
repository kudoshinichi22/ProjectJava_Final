package com.routing;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataBaseHelper {
    private static final String DB_URL = "jdbc:sqlserver://localhost:1433;databaseName=SpaceRouting;integratedSecurity=true;encrypt=true;trustServerCertificate=true;";    
    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            conn = DriverManager.getConnection(DB_URL);

            System.out.println("✅ KẾT NỐI CƠ SỞ DỮ LIỆU THÀNH CÔNG BẰNG WINDOWS AUTHENTICATION!");
        } catch (ClassNotFoundException e) {
            System.out.println("❌ Lỗi: Không tìm thấy thư viện JDBC!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("❌ Lỗi Kết Nối CSDL! Kiểm tra xem SQL Server đã bật chưa nhé.");
            e.printStackTrace();
        }
        return conn;
    }
}