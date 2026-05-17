package com.routing;

import javafx.geometry.Point3D;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Cylinder;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;

public class SignalBeam {
    private Cylinder beam;
    private Group group = new Group();
    private boolean isTransmitting = false;
    private int tick = 0;

    public SignalBeam() {
        beam = new Cylinder(0.05, 1.0); // Tia cực mảnh
        beam.setMaterial(new PhongMaterial(Color.WHITE));
        group.getChildren().add(beam);
        group.setVisible(false);
    }

    // Hiệu ứng nhấp nháy Trắng <-> Xanh dương khi truyền
    public void animateTransmission(boolean active) {
        this.isTransmitting = active;
        if (!active) {
            ((PhongMaterial)beam.getMaterial()).setDiffuseColor(Color.WHITE);
            return;
        }
        tick++;
        if (tick % 20 == 0) ((PhongMaterial)beam.getMaterial()).setDiffuseColor(Color.CYAN);
        else if (tick % 40 == 0) ((PhongMaterial)beam.getMaterial()).setDiffuseColor(Color.WHITE);
    }

    public void update(Point3D start, Point3D end, boolean show) {
        group.setVisible(show);
        if (!show || start == null || end == null) return;

        Point3D diff = end.subtract(start);
        beam.setHeight(diff.magnitude());
        Point3D mid = start.midpoint(end);
        
        group.getTransforms().clear();
        group.getTransforms().add(new Translate(mid.getX(), mid.getY(), mid.getZ()));
        
        Point3D axis = diff.crossProduct(Rotate.Y_AXIS);
        double angle = Math.acos(diff.normalize().dotProduct(Rotate.Y_AXIS));
        if (axis.magnitude() > 0.001) {
            group.getTransforms().add(new Rotate(-Math.toDegrees(angle), axis));
        }
    }

    public Group getGroup() { return group; }
}