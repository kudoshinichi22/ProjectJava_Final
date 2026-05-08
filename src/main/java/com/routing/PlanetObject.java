package com.routing;

import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Cylinder;
import javafx.scene.shape.Sphere;
import javafx.scene.transform.Rotate;
import java.util.LinkedList;

public class PlanetObject {
    public String name;
    public Group group = new Group(); 
    public Group orbitTrail = new Group(); 
    public Sphere sphere;
    private LinkedList<Sphere> trailNodes = new LinkedList<>(); 
    public double orbitRadius, orbitSpeed, rotationSpeed, currentAngle = 0;

    public PlanetObject(String name, double radius, double orbitRadius, double rotationSpeed, double orbitSpeed, String imgPath, boolean hasRings) {
        this.name = name;
        this.orbitRadius = orbitRadius;
        this.orbitSpeed = orbitSpeed; 
        this.rotationSpeed = rotationSpeed;
        
        this.sphere = new Sphere(radius);
        PhongMaterial material = new PhongMaterial();
        try { 
            material.setDiffuseMap(new Image(getClass().getResource(imgPath).toExternalForm())); 
        } 
        catch (Exception e) { 
            material.setDiffuseColor(Color.GRAY); 
        }
        this.sphere.setMaterial(material);
        this.sphere.setRotationAxis(Rotate.Y_AXIS);
        this.group.getChildren().add(this.sphere);

        if (hasRings) {
            createRings(name, radius); // Gọi hàm tạo vành đai riêng biệt
        }
    }

    // =========================================================================
    // HÀM TẠO VÀNH ĐAI NÂNG CẤP VỚI TEXTURE HÌNH ẢNH
    // =========================================================================
    private void createRings(String planetName, double planetRadius) {
        // Tạo một Cylinder cực mỏng (0.001) để giả lập mặt phẳng vành đai
        Cylinder ring = new Cylinder(planetRadius * 2.3, 0.001); 
        PhongMaterial ringMat = new PhongMaterial();
        
        // Tên file ảnh khớp chính xác với bạn đã đặt: saturn_ring_alpha.png
        String ringImgPath = "/" + planetName.toLowerCase() + "_ring_alpha.png";
        
        try { 
            // Thử tải ảnh từ resources
            Image ringImg = new Image(getClass().getResource(ringImgPath).toExternalForm());
            ringMat.setDiffuseMap(ringImg);
            
            // Giúp vành đai tự phát sáng nhẹ để các chi tiết vân băng hiện rõ hơn
            ringMat.setSelfIlluminationMap(ringImg); 
            System.out.println("Đã tải thành công vành đai cho: " + planetName);
        } catch (Exception e) { 
            // Nếu chưa có ảnh (như Jupiter, Uranus, Neptune), nó sẽ hiện mờ ảo để tránh lỗi đen xì
            ringMat.setDiffuseColor(Color.rgb(200, 200, 200, 0.15)); 
        }
        
        ring.setMaterial(ringMat);
        ring.setRotationAxis(Rotate.X_AXIS);
        
        // Cấu hình góc nghiêng đặc trưng
        if (planetName.equalsIgnoreCase("Uranus")) {
            ring.setRotate(90); // Sao Thiên Vương nghiêng đứng
        } else {
            ring.setRotate(15); // Sao Thổ và các hành tinh khác nghiêng nhẹ 15 độ
        }
        
        this.group.getChildren().add(ring);
    }

    public void updatePosition(double timeScale, boolean drawTrail) {
        currentAngle += orbitSpeed * timeScale;
        double rad = Math.toRadians(currentAngle);
        double x = orbitRadius * Math.cos(rad);
        double z = orbitRadius * Math.sin(rad);
        
        group.setTranslateX(x);
        group.setTranslateZ(z);
        sphere.setRotate(sphere.getRotate() + (rotationSpeed * timeScale));

        if (drawTrail) {
            Sphere dot = new Sphere(0.1); 
            dot.setTranslateX(x); dot.setTranslateZ(z);
            dot.setMaterial(new PhongMaterial(Color.rgb(200, 200, 255, 0.8)));
            trailNodes.addFirst(dot);
            orbitTrail.getChildren().add(dot);
            if (trailNodes.size() > 80) orbitTrail.getChildren().remove(trailNodes.removeLast());
            
            double opacity = 0.8;
            for (Sphere s : trailNodes) {
                ((PhongMaterial)s.getMaterial()).setDiffuseColor(Color.rgb(200, 200, 255, Math.max(opacity, 0.0)));
                opacity -= (0.8 / 80.0); 
            }
        }
    }

    public void clearTrail() {
        orbitTrail.getChildren().clear();
        trailNodes.clear();
    }
}