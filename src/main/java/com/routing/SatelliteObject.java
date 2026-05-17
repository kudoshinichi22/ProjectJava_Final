package com.routing;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Cylinder;
import javafx.scene.text.Text;
import javafx.scene.transform.Rotate;
import java.util.ArrayList;
import java.util.List;

public class SatelliteObject {
    public String name;
    public double orbitRadius;
    public double orbitSpeed;
    public double currentAngle;
    
    // CÁC THUỘC TÍNH MỚI ĐỂ HIỂN THỊ LÊN UI
    public double latitude;
    public double longitude;
    public String mass;
    public String type;
    public String launchDate;
    public String status;

    public List<String> messageLogs = new ArrayList<>();
    public Group group = new Group();
    public Group tiltGroup = new Group();
    public Node orbitLine;

    // HÀM KHỞI TẠO ĐÃ ĐƯỢC CẬP NHẬT ĐỂ NHẬN 9 THAM SỐ TỪ DATABASE
    public SatelliteObject(String name, double orbitRadius, double orbitSpeed, double latitude, double longitude, String mass, String type, String launchDate, String status) {
        this.name = name;
        this.orbitRadius = orbitRadius;
        this.orbitSpeed = orbitSpeed;
        this.latitude = latitude;
        this.longitude = longitude;
        this.mass = mass;
        this.type = type;
        this.launchDate = launchDate;
        this.status = status;
        this.currentAngle = Math.random() * 360;

        // THÂN VỆ TINH
        Cylinder body = new Cylinder(0.15, 0.6);
        PhongMaterial bodyMat = new PhongMaterial(Color.SILVER);
        
        // TẤM PIN NĂNG LƯỢNG MẶT TRỜI
        Box leftPanel = new Box(1.0, 0.02, 0.4);
        Box rightPanel = new Box(1.0, 0.02, 0.4);
        PhongMaterial panelMat = new PhongMaterial(Color.rgb(20, 20, 50));

        // TÙY CHỈNH HÌNH DÁNG VÀ ÉP CHẶT TẤM PIN VÀO THÂN
        if (name.contains("Starlink")) {
            leftPanel = new Box(1.5, 0.02, 0.5);
            rightPanel = new Box(0, 0, 0); 
            bodyMat.setDiffuseColor(Color.DARKGRAY);
            body = new Cylinder(0.1, 0.4);
            leftPanel.setTranslateX(-0.8); 
        } else if (name.equals("ISS")) {
            leftPanel = new Box(0.8, 0.02, 0.5);
            rightPanel = new Box(0.8, 0.02, 0.5);
            body = new Cylinder(0.1, 0.6);
            bodyMat.setDiffuseColor(Color.WHITE);
            leftPanel.setTranslateX(-0.45); 
            rightPanel.setTranslateX(0.45); 
        } else if (name.equals("Hubble")) {
            leftPanel = new Box(0.6, 0.02, 0.8);
            rightPanel = new Box(0.6, 0.02, 0.8);
            body = new Cylinder(0.2, 1.0);
            leftPanel.setTranslateX(-0.5);
            rightPanel.setTranslateX(0.5);
        } else {
            leftPanel.setTranslateX(-0.6);
            rightPanel.setTranslateX(0.6);
        }

        body.setMaterial(bodyMat);
        body.setRotationAxis(Rotate.X_AXIS); body.setRotate(90);
        
        leftPanel.setMaterial(panelMat);
        rightPanel.setMaterial(panelMat);

        Text label = new Text(name);
        label.setFill(Color.WHITE);
        label.setTranslateY(-1.5);
        label.setScaleX(0.05); label.setScaleY(0.05);

        group.getChildren().addAll(body, leftPanel, rightPanel, label);

        // VẼ QUỸ ĐẠO
        Circle orbit = new Circle(orbitRadius);
        orbit.setFill(Color.TRANSPARENT);
        orbit.setStroke(Color.rgb(255, 255, 255, 0.2));
        orbit.setRotationAxis(Rotate.X_AXIS);
        orbit.setRotate(90);
        this.orbitLine = orbit;

        // XOAY THEO VĨ ĐỘ
        tiltGroup.setRotationAxis(Rotate.Z_AXIS);
        tiltGroup.setRotate(latitude);
        tiltGroup.getChildren().add(group);
    }

    public void updateLocalPosition(double timeScale) {
        currentAngle += orbitSpeed * timeScale;
        if (currentAngle >= 360) currentAngle -= 360;
        double rad = Math.toRadians(currentAngle);
        group.setTranslateX(orbitRadius * Math.cos(rad));
        group.setTranslateZ(orbitRadius * Math.sin(rad));
    }
    
    public void addLog(String msg) {
        messageLogs.add(msg);
        if (messageLogs.size() > 50) messageLogs.remove(0);
    }
}