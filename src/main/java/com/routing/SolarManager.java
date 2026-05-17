package com.routing;

import javafx.geometry.Point3D;
import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.shape.Sphere;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;

public class SolarManager {
    public List<PlanetObject> planets = new ArrayList<>();
    public PlanetObject moon;
    public List<SatelliteObject> satellites = new ArrayList<>();

    public String currentTarget = "All";
    public boolean isDetailView = false;
    public double timeScale = 0.05;

    public SignalBeam beam1 = new SignalBeam(); // Mặt đất -> Sat 1
    public CurvedBeam beam2 = new CurvedBeam(); // Sat 1 -> Relay (hoặc Sat 1 -> Sat 2)
    public CurvedBeam beam4 = new CurvedBeam(); // Relay -> Sat 2
    public SignalBeam beam3 = new SignalBeam();

    public boolean isRoutingActive = false;
    public Point3D stationA, stationB;

    private SatelliteObject activeSat1;
    private SatelliteObject activeSat2;
    private SatelliteObject activeRelay;
    private Sphere sun;

    public void initSatellites() { satellites = SpaceDAO.loadSatellitesFromDB(); }
    public void setSun(Sphere sun) { this.sun = sun; }
    

    public void showDetail(String name, Sphere sun) {
        this.currentTarget = name;
        this.isDetailView = !name.equals("All");
        boolean isSatellite = satellites.stream().anyMatch(s -> s.name.equals(name));
        boolean isRoutingTarget = name.equals("Trái Đất") || name.equals("Sao Hỏa") || name.equals("Moon");

        for (PlanetObject p : planets) {
            if (isRoutingTarget) p.group.setVisible(true);
            else if (isSatellite) p.group.setVisible(p.name.equals("Trái Đất") || p.name.equals(name));
            else p.group.setVisible(name.equals("All") || p.name.equals(name));
            if (p.orbitLine != null) p.orbitLine.setVisible(name.equals("All"));
        }

        for (SatelliteObject sat : satellites) {
            sat.tiltGroup.setVisible(name.equals("All") || isRoutingTarget || name.equals(sat.name));
            if (sat.orbitLine != null) sat.orbitLine.setVisible(name.equals("All"));
        }
        
        if (sun != null) sun.setVisible(name.equals("All") || name.equals("Sun"));
        if (!isRoutingTarget && !isSatellite) isRoutingActive = false;
    }

    public void update(Group cameraPivot, PerspectiveCamera camera, Sphere sun) {
        Group focusedGroup = null; double focusedRadius = 0; PlanetObject earth = null;
        boolean isSatelliteFocus = false; double targetX = 0, targetY = 0, targetZ = 0;

        for (PlanetObject p : planets) {
            boolean isFocused = currentTarget.equals(p.name);
            p.updatePosition(timeScale, isDetailView && isFocused);
            if (p.name.equals("Trái Đất")) earth = p;

            if (isFocused) {
                focusedGroup = p.group; focusedRadius = p.sphere.getRadius();
                targetX = p.group.getTranslateX() - (focusedRadius * 1.5); targetZ = p.group.getTranslateZ();
            }
        }

        if (earth != null) {
            double ex = earth.group.getTranslateX(); 
            double ey = earth.group.getTranslateY(); 
            double ez = earth.group.getTranslateZ();

            for (SatelliteObject sat : satellites) {
                boolean isFocusedSat = currentTarget.equals(sat.name);
                sat.updateLocalPosition(timeScale);
                sat.tiltGroup.setTranslateX(ex); sat.tiltGroup.setTranslateY(ey); sat.tiltGroup.setTranslateZ(ez);

                if (isFocusedSat) {
                    focusedGroup = sat.group; focusedRadius = 1.0; isSatelliteFocus = true;
                    Point3D absPos = sat.group.localToScene(Point3D.ZERO);
                    targetX = absPos.getX(); targetY = absPos.getY(); targetZ = absPos.getZ();
                }
            }
            if (isRoutingActive && stationA != null && stationB != null && activeSat1 != null && activeSat2 != null) {
                Point3D centerEarth = new Point3D(ex, ey, ez);
                Point3D posA = new Point3D(ex + stationA.getX(), ey + stationA.getY(), ez + stationA.getZ());
                Point3D posB = new Point3D(ex + stationB.getX(), ey + stationB.getY(), ez + stationB.getZ());

                // Lấy tọa độ Tuyệt đối của các vệ tinh
                Point3D pSat1 = new Point3D(
                    ex + activeSat1.group.getTranslateX(), 
                    ey + activeSat1.group.getTranslateY(), 
                    ez + activeSat1.group.getTranslateZ()
                );

                Point3D pSat2 = new Point3D(
                    ex + activeSat2.group.getTranslateX(), 
                    ey + activeSat2.group.getTranslateY(), 
                    ez + activeSat2.group.getTranslateZ()
                );

                // 1. Tia thẳng Trạm A lên Sat 1
                beam1.update(posA, pSat1, true); 
                beam1.animateTransmission(true);
                
                // 2. Logic kiểm tra để vẽ 2 vệ tinh hay 3 vệ tinh
                Point3D pRelay = new Point3D(0,0,0);
                if (activeRelay != null) {
                    // QUA 3 VỆ TINH: Dùng beam2 và beam4
                    pRelay = new Point3D(
                        ex + activeRelay.group.getTranslateX(), 
                        ey + activeRelay.group.getTranslateY(), 
                        ez + activeRelay.group.getTranslateZ()
                    );
                    beam2.update(pSat1, pRelay, centerEarth, 20.0, true);
                    beam4.update(pRelay, pSat2, centerEarth, 20.0, true);
                } else {
                    // QUA 2 VỆ TINH: Dùng beam2 nối thẳng, tắt beam4
                    beam2.update(pSat1, pSat2, centerEarth, 20.0, true);
                    beam4.update(null, null, null, 0, false); 
                }
                
                // 3. Tia thẳng Sat 2 xuống Trạm B
                beam3.update(pSat2, posB, true); 
                beam3.animateTransmission(true);

            } else {
                beam1.update(null, null, false);
                beam2.update(null, null, null, 0, false);
                beam4.update(null, null, null, 0, false);
                beam3.update(null, null, false);
            }
        }

        if (isDetailView && focusedGroup != null) {
            cameraPivot.setTranslateX(targetX); cameraPivot.setTranslateY(targetY); cameraPivot.setTranslateZ(targetZ);
            camera.setTranslateZ(isSatelliteFocus ? -18 : -focusedRadius * 7);
        } else {
            cameraPivot.setTranslateX(0); cameraPivot.setTranslateY(0); cameraPivot.setTranslateZ(0);
            camera.setTranslateZ(currentTarget.equals("Sun") ? -600 : -1500);
        }
    }

    private SatelliteObject findNearestSatellite(Point3D targetPos, SatelliteObject ignoreSat1, SatelliteObject ignoreSat2) {
        SatelliteObject nearest = null;
        double minDist = Double.MAX_VALUE;
        for (SatelliteObject sat : satellites) {
            // Loại bỏ cả Sat1 và Sat2 khỏi danh sách tìm kiếm trạm trung gian
            if (sat == ignoreSat1 || sat == ignoreSat2) continue;
            Point3D satPos = sat.group.localToScene(Point3D.ZERO);
            double dist = targetPos.distance(satPos);
            if (dist < minDist) { minDist = dist; nearest = sat; }
        }
        return nearest;
    }

    private Point3D getStationCoords(String name) {
        double lat = 0, lon = 0;
        if (name.contains("Đà Nẵng")) { lat = 16.0544; lon = 108.2022; }
        else if (name.contains("New York")) { lat = 40.7128; lon = -74.0060; }
        else if (name.contains("London")) { lat = 51.5074; lon = -0.1278; }
        else if (name.contains("Tokyo")) { lat = 35.6762; lon = 139.6503; }
        else if (name.contains("Sydney")) { lat = -33.8688; lon = 151.2093; }
        else if (name.contains("Rio")) { lat = -22.9068; lon = -43.1729; }

        double radLat = Math.toRadians(lat); double radLon = Math.toRadians(lon); double r = 20.0;
        return new Point3D(r * Math.cos(radLat) * Math.cos(radLon), -r * Math.sin(radLat), r * Math.cos(radLat) * Math.sin(radLon));
    }

    public String executeRouting(String startName, String endName, String content) {
        if (satellites.size() < 3) return "Lỗi: Không đủ vệ tinh";
        this.isRoutingActive = true; long startTimeMs = System.currentTimeMillis();

        this.stationA = getStationCoords(startName);
        this.stationB = getStationCoords(endName);

        PlanetObject earth = planets.stream().filter(p -> p.name.equals("Trái Đất")).findFirst().orElse(null);
        double ex = earth != null ? earth.group.getTranslateX() : 0;
        double ey = earth != null ? earth.group.getTranslateY() : 0;
        double ez = earth != null ? earth.group.getTranslateZ() : 0;

        Point3D absA = new Point3D(ex + stationA.getX(), ey + stationA.getY(), ez + stationA.getZ());
        Point3D absB = new Point3D(ex + stationB.getX(), ey + stationB.getY(), ez + stationB.getZ());

        this.activeSat1 = findNearestSatellite(absA, null, null);
        this.activeSat2 = findNearestSatellite(absB, activeSat1, null);
        
        Point3D pSat1 = activeSat1.group.localToScene(Point3D.ZERO);
        Point3D pSat2 = activeSat2.group.localToScene(Point3D.ZERO);
        
        int soBuocNhay = 2;
        String pathStr = startName + " -> " + activeSat1.name + " -> " + activeSat2.name + " -> " + endName;
        
        // CHUẨN LOGIC TÌM ĐƯỜNG
        if (checkSphereIntersect(pSat1, pSat2, new Point3D(ex, ey, ez), 20.0)) {
            soBuocNhay = 3;
            this.activeRelay = findNearestSatellite(pSat1.midpoint(pSat2), activeSat1, activeSat2);
            pathStr = startName + " -> " + activeSat1.name + " -> " + activeRelay.name + " -> " + activeSat2.name + " -> " + endName;
        } else {
            this.activeRelay = null; // Cực kỳ quan trọng để lát nữa update đồ họa biết đường mà vẽ
        }

        String timeStr = java.time.LocalTime.now().withNano(0).toString();
        String logEntry = String.format("[%s] Nguồn: %s | Đích: %s | Nội dung: %s", timeStr, startName, endName, content);

        activeSat1.messageLogs.add(logEntry); activeSat2.messageLogs.add(logEntry);
        if (soBuocNhay == 3 && activeRelay != null) activeRelay.messageLogs.add(logEntry);

        long timeTaken = System.currentTimeMillis() - startTimeMs;
        final String finalPath = pathStr;
        final int finalSoBuocNhay = soBuocNhay; 

        new Thread(() -> {
            saveRoutingToDB(startName, endName, finalSoBuocNhay, timeTaken, finalPath, content); 
        }).start();

        return "LỘ TRÌNH:\n" + pathStr;
    }

    private void saveRoutingToDB(String start, String end, int hops, long time, String path, String msg) {
        String sql = "INSERT INTO KetQuaKhaoSat (ThoiGianTest, SoLuongVeTinh, TramNguon, TramDich, TrangThai, SoBuocNhay, ThoiGianChayThuatToan, DuongDi) VALUES (GETDATE(), ?, ?, ?, N'Thành công', ?, ?, ?)";
        try (Connection conn = DataBaseHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, satellites.size());
            pstmt.setString(2, getStationId(start)); pstmt.setString(3, getStationId(end));
            pstmt.setInt(4, hops); pstmt.setDouble(5, (double)time);
            pstmt.setString(6, path + " | Msg: " + msg);
            pstmt.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private String getStationId(String name) {
        if (name.contains("Đà Nẵng")) return "T1"; if (name.contains("New York")) return "T2";
        if (name.contains("London")) return "T3"; if (name.contains("Tokyo")) return "T4";
        if (name.contains("Sydney")) return "T5"; if (name.contains("Rio")) return "T6";
        return "T1";
    }

    private boolean checkSphereIntersect(Point3D p1, Point3D p2, Point3D center, double radius) {
        Point3D d = p2.subtract(p1); Point3D f = p1.subtract(center);
        double a = d.dotProduct(d); double b = 2 * f.dotProduct(d); double c = f.dotProduct(f) - radius * radius;
        return (b * b - 4 * a * c) >= 0;
    }

    public void initMoon() { moon = new PlanetObject("Moon", 5, 45, 1.2, 0.4, "/moon_texture.jpg", false, 1737, 7.3E22); }
}