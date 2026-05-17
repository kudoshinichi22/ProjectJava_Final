package com.routing;

import javafx.geometry.Point3D;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Cylinder;

public class CurvedBeam {
    private Group group = new Group();
    private Cylinder[] segments;
    private int NUM_SEGMENTS = 25; // Chia làm 25 đoạn nhỏ để uốn cong mượt mà

    public CurvedBeam() {
        segments = new Cylinder[NUM_SEGMENTS];
        PhongMaterial mat = new PhongMaterial(Color.rgb(0, 255, 150, 0.9)); // Tia sáng xanh ngọc
        for (int i = 0; i < NUM_SEGMENTS; i++) {
            segments[i] = new Cylinder(0.15, 1);
            segments[i].setMaterial(mat);
            group.getChildren().add(segments[i]);
        }
    }

    public Group getGroup() { return group; }

    // Hàm bẻ cong tia sáng dựa vào bán kính Trái Đất
    public void update(Point3D p0, Point3D p2, Point3D center, double earthRadius, boolean visible) {
        group.setVisible(visible);
        if (!visible || p0 == null || p2 == null) return;

        Point3D mid = p0.midpoint(p2);
        Point3D cm = mid.subtract(center);
        if (cm.magnitude() < 0.1) cm = new Point3D(0, 1, 0);
        Point3D p1;
        double distFromCenter = cm.magnitude();

        if (distFromCenter < earthRadius + 5) {
            p1 = center.add(cm.normalize().multiply(earthRadius * 2.0)); 
        } else {
            p1 = center.add(cm.normalize().multiply(distFromCenter * 1.1));
        }

        Point3D prev = p0;
        for (int i = 1; i <= NUM_SEGMENTS; i++) {
            double t = (double) i / NUM_SEGMENTS;
            Point3D current = calculateBezier(t, p0, p1, p2);
            alignCylinder(segments[i-1], prev, current);
            prev = current;
        }
    }

    // Công thức Bezier Curve 3D
    private Point3D calculateBezier(double t, Point3D p0, Point3D p1, Point3D p2) {
        double u = 1 - t;
        double x = u*u*p0.getX() + 2*u*t*p1.getX() + t*t*p2.getX();
        double y = u*u*p0.getY() + 2*u*t*p1.getY() + t*t*p2.getY();
        double z = u*u*p0.getZ() + 2*u*t*p1.getZ() + t*t*p2.getZ();
        return new Point3D(x, y, z);
    }

    // Xoay các Cylinder khớp nối với nhau
    private void alignCylinder(Cylinder cyl, Point3D pStart, Point3D pEnd) {
        Point3D diff = pEnd.subtract(pStart);
        cyl.setHeight(diff.magnitude());
        Point3D mid = pStart.midpoint(pEnd);
        cyl.setTranslateX(mid.getX()); 
        cyl.setTranslateY(mid.getY()); 
        cyl.setTranslateZ(mid.getZ());
        
        Point3D yAxis = new Point3D(0, 1, 0);
        Point3D rotAxis = diff.crossProduct(yAxis);
        if (rotAxis.magnitude() != 0) {
            double angle = Math.toDegrees(Math.acos(diff.normalize().dotProduct(yAxis)));
            cyl.setRotationAxis(rotAxis);
            cyl.setRotate(-angle);
        }
    }
}