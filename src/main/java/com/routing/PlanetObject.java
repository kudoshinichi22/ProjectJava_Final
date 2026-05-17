package com.routing;

import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Cylinder;
import javafx.scene.shape.Sphere;
import javafx.scene.transform.Rotate;

public class PlanetObject {
    public String name;
    public Group group = new Group();
    public Circle orbitLine;
    public Sphere sphere;

    public double orbitRadius, orbitSpeed;
    public double currentAngle = Math.random() * 360;
    public double selfRotationSpeed; 

    public double realRadius;
    public double mass;
    public String temperature = "Đang cập nhật";
    public double latitude = 0.0;
    public double longitude = 0.0;
    public double rotationSpeed = 0.0; 

    // Đổi tham số thứ 4 thành selfRotationSpeed
    public PlanetObject(String name, double radius, double orbitRadius, double selfRotationSpeed, double orbitSpeed,
            String imgPath, boolean hasRings, double realRadius, double mass) {
        this.name = name;
        this.orbitRadius = orbitRadius;
        this.orbitSpeed = orbitSpeed;
        
        // Gán tốc độ 3D (0.05) vào đúng biến của nó
        this.selfRotationSpeed = selfRotationSpeed; 
        
        this.realRadius = realRadius;
        this.mass = mass;
        
        this.sphere = new Sphere(radius);
        PhongMaterial material = new PhongMaterial();
        try {
            material.setDiffuseMap(new Image(getClass().getResource(imgPath).toExternalForm()));
        } catch (Exception e) {
            material.setDiffuseColor(Color.GRAY);
        }
        this.sphere.setMaterial(material);
        this.sphere.setRotationAxis(Rotate.Y_AXIS);
        this.group.getChildren().add(this.sphere);

        if (hasRings)
            createRings(name, radius);

        // TẠO ĐƯỜNG QUỸ ĐẠO MÀU SẮC
        orbitLine = new Circle(orbitRadius);
        orbitLine.setFill(Color.TRANSPARENT);

        Color strokeColor = Color.WHITE;
        switch (name) {
            case "Sao Thủy": strokeColor = Color.GRAY; break;
            case "Sao Kim": strokeColor = Color.ORANGE; break;
            case "Trái Đất": strokeColor = Color.DEEPSKYBLUE; break;
            case "Sao Hỏa": strokeColor = Color.RED; break;
            case "Sao Mộc": strokeColor = Color.BURLYWOOD; break;
            case "Sao Thổ": strokeColor = Color.GOLDENROD; break;
            case "Sao Thiên Vương": strokeColor = Color.LIGHTCYAN; break;
            case "Sao Hải Vương": strokeColor = Color.BLUE; break;
            case "Moon": strokeColor = Color.LIGHTGRAY; break;
        }

        orbitLine.setStroke(strokeColor);
        orbitLine.setStrokeWidth(0.5); 
        orbitLine.setRotationAxis(Rotate.X_AXIS);
        orbitLine.setRotate(90);
    }

    private void createRings(String planetName, double planetRadius) {
        Cylinder ring = new Cylinder(planetRadius * 2.3, 0.001);
        PhongMaterial ringMat = new PhongMaterial();
        try {
            Image ringImg = new Image(getClass().getResource("/saturn_ring_alpha.png").toExternalForm());
            ringMat.setDiffuseMap(ringImg);
        } catch (Exception e) {
            ringMat.setDiffuseColor(Color.rgb(200, 200, 200, 0.5));
        }
        ring.setMaterial(ringMat);
        ring.setRotationAxis(Rotate.X_AXIS);
        ring.setRotate(15);
        this.group.getChildren().add(ring);
    }

    public void updatePosition(double timeScale, boolean isFocused) {
        currentAngle += orbitSpeed * timeScale;
        double rad = Math.toRadians(currentAngle);
        group.setTranslateX(orbitRadius * Math.cos(rad));
        group.setTranslateZ(orbitRadius * Math.sin(rad));
        
        // SỬA TẠI ĐÂY: Sử dụng biến selfRotationSpeed (0.05) thay vì rotationSpeed (1670)
        sphere.setRotate(sphere.getRotate() + (selfRotationSpeed * timeScale));
    }
}