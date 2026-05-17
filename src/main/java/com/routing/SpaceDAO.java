package com.routing;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SpaceDAO {

    public static List<PlanetObject> loadPlanetsFromDB() {
        List<PlanetObject> list = new ArrayList<>();
        String sql = "SELECT * FROM HanhTinh";
        try (Connection conn = DataBaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String name = rs.getString("TenHanhTinh");
                double realRadius = rs.getDouble("BanKinh");
                double mass = rs.getDouble("KhoiLuong");
                String imgPath = "/" + rs.getString("FileAnh");
                double r3D = Math.pow(realRadius, 0.5) * 0.25;
                double orbitR = 200; 
                double orbitSpeed = 0.05;
                switch(name) {
                    case "Sun": orbitR = 0; orbitSpeed = 0; break;
                    case "Sao Thủy": orbitR = 115; orbitSpeed = 0.20; break;
                    case "Sao Kim": orbitR = 140; orbitSpeed = 0.08; break;
                    case "Trái Đất": orbitR = 200; orbitSpeed = 0.05; break;
                    case "Sao Hỏa": orbitR = 280; orbitSpeed = 0.026; break;
                    case "Sao Mộc": orbitR = 450; orbitSpeed = 0.004; break;
                    case "Sao Thổ": orbitR = 650; orbitSpeed = 0.0015; break;
                    case "Sao Thiên Vương": orbitR = 850; orbitSpeed = 0.0006; break;
                    case "Sao Hải Vương": orbitR = 1050; orbitSpeed = 0.0003; break;
                }

                boolean hasRings = name.equals("Sao Thổ") || name.equals("Sao Thiên Vương");
                
                double tocDoQuayThucTe = rs.getDouble("TocDoQuay");
                double selfRot3D = (tocDoQuayThucTe / 1670.0) * 0.005;
                PlanetObject p = new PlanetObject(name, r3D, orbitR, selfRot3D, orbitSpeed, imgPath, hasRings, realRadius, mass);
                
                p.temperature = rs.getString("NhietDo") != null ? rs.getString("NhietDo") : "Chưa xác định";
                p.latitude = rs.getDouble("ViDo");
                p.longitude = rs.getDouble("KinhDo");
                p.rotationSpeed = tocDoQuayThucTe; 
                list.add(p);
            }
        } catch (Exception e) { 
            e.printStackTrace(); 
        }
        return list;
    }

    public static List<SatelliteObject> loadSatellitesFromDB() {
        List<SatelliteObject> list = new ArrayList<>();
        String sql = "SELECT * FROM VeTinh"; 
        
        try (Connection conn = DataBaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            int i = 0;
            while (rs.next()) {
                // Đảm bảo quỹ đạo giãn cách nhau để không bị đè mô hình 3D
                double orbitR = 30 + (i * 10);
                String name = rs.getString("TenVeTinh");
        
                String mass = rs.getString("KhoiLuong") != null ? rs.getString("KhoiLuong") : "Đang cập nhật";
                String type = rs.getString("LoaiVeTinh") != null ? rs.getString("LoaiVeTinh") : "Chưa phân loại";
                String date = rs.getString("NgayPhong") != null ? rs.getString("NgayPhong") : "Đang cập nhật";
                String status = rs.getString("TrangThai") != null ? rs.getString("TrangThai") : "Không rõ";

                // Đưa toàn bộ vào đối tượng vệ tinh
                list.add(new SatelliteObject(
                    name, 
                    orbitR, 
                    rs.getDouble("VanToc") * 0.1, 
                    rs.getDouble("ViDo"), 
                    rs.getDouble("KinhDo"),
                    mass, 
                    type, 
                    date, 
                    status
                ));
                i++;
            }
        } catch (Exception e) { 
            e.printStackTrace(); 
        }
        return list;
    }  
}