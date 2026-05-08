package com.routing;

import javafx.geometry.Point3D;

public class SpaceMath {
    public static Point3D geoToCartesian(double lat, double lon, double radius) {
        double latRad = Math.toRadians(lat);
        double lonRad = Math.toRadians(lon);
        return new Point3D(
            radius * Math.cos(latRad) * Math.sin(lonRad),
            -radius * Math.sin(latRad),
            radius * Math.cos(latRad) * Math.cos(lonRad)
        );
    }
}