package com.routing;

import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Sphere;
import java.util.Random;

public class StarField {
    private final Group allNodes = new Group();
    private final SolarManager manager;

    public StarField(SolarManager manager) {
        this.manager = manager;
        buildGalaxyBackground();
        buildStarField();
    }

    private void buildGalaxyBackground() {
        Sphere galaxy = new Sphere(8000);
        PhongMaterial mat = new PhongMaterial();
        try {
            Image img = new Image(getClass().getResource("/milky_way.jpg").toExternalForm());
            mat.setDiffuseMap(img);
            mat.setSelfIlluminationMap(img);
        } catch (Exception e) {
            mat.setDiffuseColor(Color.rgb(5, 5, 15));
        }
        galaxy.setMaterial(mat);
        galaxy.setCullFace(javafx.scene.shape.CullFace.NONE);
        allNodes.getChildren().add(galaxy);
    }

    private void buildStarField() {
        Random rnd = new Random(12345);
        int starCount = 800;
        double radius = 7000;
        for (int i = 0; i < starCount; i++) {
            double u = rnd.nextDouble() * 2 - 1;
            double v = rnd.nextDouble() * 2 - 1;
            double s = u * u + v * v;
            if (s >= 1.0) { i--; continue; }
            double factor = 2 * Math.sqrt(1 - s);
            Sphere star = new Sphere(rnd.nextDouble() < 0.92 ? rnd.nextDouble() * 3 + 1 : rnd.nextDouble() * 6 + 4);
            star.setTranslateX(u * factor * radius);
            star.setTranslateY(v * factor * radius);
            star.setTranslateZ((1 - 2 * s) * radius);

            PhongMaterial mat = new PhongMaterial();
            Color c = (rnd.nextInt(3) == 0) ? Color.WHITE : (rnd.nextInt(2) == 0 ? Color.rgb(180, 210, 255) : Color.rgb(255, 240, 180));
            mat.setSelfIlluminationMap(createSolidColorImage(c));
            star.setMaterial(mat);
            allNodes.getChildren().add(star);
        }
    }

    public void update() {
        // Đã xóa logic update Moon ở đây để tránh trùng lặp với SolarManager
    }

    public javafx.scene.Node[] getAllNodes() {
        return new javafx.scene.Node[]{ allNodes };
    }

    private javafx.scene.image.WritableImage createSolidColorImage(Color color) {
        javafx.scene.image.WritableImage img = new javafx.scene.image.WritableImage(1, 1);
        img.getPixelWriter().setColor(0, 0, color);
        return img;
    }
}