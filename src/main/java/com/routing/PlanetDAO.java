package com.routing;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class PlanetDAO {

    private static final String UPDATE_POSITION_SQL = 
        "UPDATE ViTriHanhTinh SET ToaDoX = ?, ToaDoY = ?, ToaDoZ = ? WHERE MaHanhTinh = ?";

    public void updateBatchPositions(List<PlanetObject> planets) {
        try {
            // Lấy kết nối dùng chung
            Connection conn = DataBaseHelper.getConnection();
            if (conn == null) return; // Nếu mất mạng/mất DB thì bỏ qua vòng này

            try (PreparedStatement pstmt = conn.prepareStatement(UPDATE_POSITION_SQL)) {
                
                conn.setAutoCommit(false); 

                for (PlanetObject p : planets) {
                    pstmt.setDouble(1, p.group.getTranslateX());
                    pstmt.setDouble(2, p.group.getTranslateY());
                    pstmt.setDouble(3, p.group.getTranslateZ());
                    pstmt.setString(4, p.name); 
                    
                    pstmt.addBatch();
                }
                
                pstmt.executeBatch();
                conn.commit();
            }
            
        } catch (SQLException e) {
            System.err.println("Lỗi cập nhật CSDL: " + e.getMessage());
        }
    }
}