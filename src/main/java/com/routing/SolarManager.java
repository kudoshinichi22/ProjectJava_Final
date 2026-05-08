package com.routing;

import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.shape.Sphere; // Bổ sung import Sphere
import java.util.ArrayList;
import java.util.List;

public class SolarManager {
    public List<PlanetObject> planets = new ArrayList<>();
    public PlanetObject moon; // Moon riêng biệt, không ở trong planets list
    public String currentTarget = "All";
    public boolean isDetailView = false;
    public double timeScale = 0.05;

    // SỬA Ở ĐÂY: Đổi Group sun thành Sphere sun
    public void update(Group cameraPivot, PerspectiveCamera camera, Sphere sun) {
        PlanetObject focused = null;
        PlanetObject earth = null;

        // Cập nhật vị trí tất cả hành tinh
        for (PlanetObject p : planets) {
            boolean isFocused = currentTarget.equals(p.name);
            p.updatePosition(timeScale, isDetailView && isFocused);
            if (isFocused)
                focused = p;
            if (p.name.equals("Earth"))
                earth = p;
        }

        // Xử lý Moon riêng biệt (quay quanh Earth)
        if (moon != null && earth != null) {
            if (currentTarget.equals("Moon"))
                focused = moon;

            double earthX = earth.group.getTranslateX();
            double earthY = earth.group.getTranslateY();
            double earthZ = earth.group.getTranslateZ();

            double rad = Math.toRadians(moon.currentAngle);
            double moonOffsetX = moon.orbitRadius * Math.cos(rad);
            double moonOffsetZ = moon.orbitRadius * Math.sin(rad);

            moon.group.setTranslateX(earthX + moonOffsetX);
            moon.group.setTranslateY(earthY);
            moon.group.setTranslateZ(earthZ + moonOffsetZ);
            moon.sphere.setRotate(moon.sphere.getRotate() + (moon.rotationSpeed * timeScale));
            moon.currentAngle += moon.orbitSpeed * timeScale;
        }

        if (isDetailView && focused != null) {
            cameraPivot.setTranslateX(focused.group.getTranslateX());
            cameraPivot.setTranslateZ(focused.group.getTranslateZ());
            camera.setTranslateZ(-focused.sphere.getRadius() * 6);
        } else if (currentTarget.equals("Sun")) {
            cameraPivot.setTranslateX(0);
            cameraPivot.setTranslateZ(0);
            camera.setTranslateZ(-350);
        } else {
            cameraPivot.setTranslateX(0);
            cameraPivot.setTranslateZ(0);
            camera.setTranslateZ(-1500);
        }
    }

    // SỬA Ở ĐÂY: Đổi Group sun thành Sphere sun
    public void showDetail(String name, Sphere sun) {
        this.currentTarget = name;
        this.isDetailView = !name.equals("All");

        for (PlanetObject p : planets) {
            if (name.equals("All")) {
                // Khi xem tất cả: Hiện mọi thứ, reset tỷ lệ về 1
                p.group.setVisible(true);
                p.group.setScaleX(1.0);
                p.group.setScaleY(1.0);
                p.group.setScaleZ(1.0);
            } else {
                // Khi xem chi tiết: Chỉ hiện hành tinh được chọn
                boolean match = p.name.equals(name);
                p.group.setVisible(match);
            }
            p.orbitTrail.setVisible(false);
            p.clearTrail();
        }

        // Xử lý Moon
        if (moon != null) {
            if (name.equals("All") || name.equals("Earth") || name.equals("Moon")) {
                moon.group.setVisible(true);
            } else {
                moon.group.setVisible(false);
            }
        }
        
        sun.setVisible(name.equals("All") || name.equals("Sun"));
    }

    public void initMoon() {
        moon = new PlanetObject("Moon", 5, 30, 13.2, 0.366, "/moon_texture.jpg", false);
    }
}