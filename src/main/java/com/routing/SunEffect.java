package com.routing;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Group;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.Bloom;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.paint.CycleMethod;
import javafx.scene.shape.Sphere;
import javafx.util.Duration;

/**
 * SunEffect — Hiệu ứng tỏa nhiệt mặt trời gồm:
 *   1. Corona Layer   — Sphere lớn hơn mặt trời, bán trong suốt, màu cam-vàng
 *   2. Pulse Layer    — Sphere nhấp nháy scale to/nhỏ (hiệu ứng hơi thở)
 *   3. Flare Layer    — Sphere cực mỏng, màu trắng-cam, Bloom effect
 *
 * CÁCH TÍCH HỢP VÀO App.java (chỉ thêm 2 dòng):
 *   SunEffect sunFX = new SunEffect(sun);           // <-- thêm dòng này (sau khi tạo sun)
 *   world3D.getChildren().addAll(sunFX.getNodes()); // <-- thêm dòng này (sau sun)
 *
 * Để bật/tắt glow khi detail view:
 *   sunFX.setDetailMode(true/false);               // <-- gọi trong AnimationTimer
 */
public class SunEffect {

    private final Sphere sunRef;       // tham chiếu đến Sphere mặt trời gốc
    private final Group effectGroup = new Group();

    // === Layer 1: Vầng hào quang corona (luôn hiện nhẹ) ===
    private final Sphere coronaLayer;
    // === Layer 2: Sphere nhấp nháy (pulse) ===
    private final Sphere pulseLayer;
    // === Layer 3: Outer flare khi detail view ===
    private final Sphere flareLayer;

    private Timeline pulseTimeline;
    private boolean detailMode = false;

    public SunEffect(Sphere sun) {
        this.sunRef = sun;

        double r = sun.getRadius(); // = 90

        // ── LAYER 1: Corona (luôn hiện) ──────────────────────
        coronaLayer = new Sphere(r * 1.35);
        PhongMaterial coronaMat = new PhongMaterial();
        coronaMat.setDiffuseColor(Color.rgb(255, 140, 0, 0.0));       // diffuse transparent
        coronaMat.setSelfIlluminationMap(
            createGradientImage(255, 120, 0, 0.45)                     // cam đậm
        );
        coronaLayer.setMaterial(coronaMat);
        coronaLayer.setOpacity(0.55);
        coronaLayer.setCullFace(javafx.scene.shape.CullFace.NONE);

        // ── LAYER 2: Pulse (nhấp nháy, luôn chạy) ────────────
        pulseLayer = new Sphere(r * 1.15);
        PhongMaterial pulseMat = new PhongMaterial();
        pulseMat.setDiffuseColor(Color.TRANSPARENT);
        pulseMat.setSelfIlluminationMap(
            createGradientImage(255, 200, 50, 0.35)                    // vàng nhạt
        );
        pulseLayer.setMaterial(pulseMat);
        pulseLayer.setOpacity(0.4);
        pulseLayer.setCullFace(javafx.scene.shape.CullFace.NONE);

        // ── LAYER 3: Outer Flare (chỉ hiện khi detail view) ──
        flareLayer = new Sphere(r * 1.85);
        PhongMaterial flareMat = new PhongMaterial();
        flareMat.setDiffuseColor(Color.TRANSPARENT);
        flareMat.setSelfIlluminationMap(
            createGradientImage(255, 80, 0, 0.6)                       // đỏ-cam đậm
        );
        flareLayer.setMaterial(flareMat);
        flareLayer.setOpacity(0.0);  // ẩn ban đầu
        flareLayer.setCullFace(javafx.scene.shape.CullFace.NONE);

        effectGroup.getChildren().addAll(flareLayer, coronaLayer, pulseLayer);

        // ── Áp dụng Bloom lên toàn bộ group ──────────────────
        Bloom bloom = new Bloom(0.25);
        effectGroup.setEffect(bloom);

        // ── Bắt đầu animation nhấp nháy ──────────────────────
        startPulseAnimation();
    }

    // =========================================================================
    // PULSE ANIMATION — Scale to/nhỏ liên tục
    // =========================================================================
    private void startPulseAnimation() {
        pulseTimeline = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(pulseLayer.scaleXProperty(), 1.0),
                new KeyValue(pulseLayer.scaleYProperty(), 1.0),
                new KeyValue(pulseLayer.scaleZProperty(), 1.0),
                new KeyValue(pulseLayer.opacityProperty(), 0.40)
            ),
            new KeyFrame(Duration.seconds(1.8),
                new KeyValue(pulseLayer.scaleXProperty(), 1.12),
                new KeyValue(pulseLayer.scaleYProperty(), 1.12),
                new KeyValue(pulseLayer.scaleZProperty(), 1.12),
                new KeyValue(pulseLayer.opacityProperty(), 0.20)
            ),
            new KeyFrame(Duration.seconds(3.6),
                new KeyValue(pulseLayer.scaleXProperty(), 1.0),
                new KeyValue(pulseLayer.scaleYProperty(), 1.0),
                new KeyValue(pulseLayer.scaleZProperty(), 1.0),
                new KeyValue(pulseLayer.opacityProperty(), 0.40)
            )
        );
        pulseTimeline.setCycleCount(Timeline.INDEFINITE);
        pulseTimeline.play();
    }

    // =========================================================================
    // DETAIL MODE — Bật/tắt hiệu ứng mạnh khi zoom vào mặt trời
    // =========================================================================
    public void setDetailMode(boolean detail) {
        if (this.detailMode == detail) return; // không đổi thì bỏ qua
        this.detailMode = detail;

        // Fade flare in/out
        Timeline fadeFlare = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(flareLayer.opacityProperty(), flareLayer.getOpacity())
            ),
            new KeyFrame(Duration.seconds(0.8),
                new KeyValue(flareLayer.opacityProperty(), detail ? 0.50 : 0.0)
            )
        );
        fadeFlare.play();

        // Corona to hơn khi detail
        Timeline fadeCorona = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(coronaLayer.opacityProperty(), coronaLayer.getOpacity()),
                new KeyValue(coronaLayer.scaleXProperty(), coronaLayer.getScaleX()),
                new KeyValue(coronaLayer.scaleYProperty(), coronaLayer.getScaleY()),
                new KeyValue(coronaLayer.scaleZProperty(), coronaLayer.getScaleZ())
            ),
            new KeyFrame(Duration.seconds(0.8),
                new KeyValue(coronaLayer.opacityProperty(), detail ? 0.80 : 0.55),
                new KeyValue(coronaLayer.scaleXProperty(), detail ? 1.15 : 1.0),
                new KeyValue(coronaLayer.scaleYProperty(), detail ? 1.15 : 1.0),
                new KeyValue(coronaLayer.scaleZProperty(), detail ? 1.15 : 1.0)
            )
        );
        fadeCorona.play();

        // Pulse nhanh hơn khi detail
        if (detail) {
            pulseTimeline.setRate(2.5);
        } else {
            pulseTimeline.setRate(1.0);
        }
    }

    // =========================================================================
    // UPDATE — Gọi mỗi frame để đồng bộ vị trí với sun
    // =========================================================================
    public void update(boolean isSunDetail) {
        // Đồng bộ vị trí với Sphere mặt trời gốc
        effectGroup.setTranslateX(sunRef.getTranslateX());
        effectGroup.setTranslateY(sunRef.getTranslateY());
        effectGroup.setTranslateZ(sunRef.getTranslateZ());

        // Tự động bật/tắt detail mode
        setDetailMode(isSunDetail);
    }

    /** Trả về các Node để thêm vào world3D */
    public javafx.scene.Node[] getNodes() {
        return new javafx.scene.Node[]{ effectGroup };
    }

    // =========================================================================
    // HELPER — Tạo gradient image (trung tâm sáng → viền trong suốt)
    //          dùng cho SelfIlluminationMap
    // =========================================================================
    private javafx.scene.image.WritableImage createGradientImage(
            int r, int g, int b, double centerAlpha) {

        int size = 64;
        javafx.scene.image.WritableImage img = new javafx.scene.image.WritableImage(size, size);
        javafx.scene.image.PixelWriter pw = img.getPixelWriter();
        double center = size / 2.0;

        for (int px = 0; px < size; px++) {
            for (int py = 0; py < size; py++) {
                double dist = Math.sqrt(Math.pow(px - center, 2) + Math.pow(py - center, 2));
                double norm = dist / center; // 0 ở tâm, 1 ở rìa
                double alpha = Math.max(0, centerAlpha * (1.0 - norm * norm));
                pw.setColor(px, py, Color.rgb(r, g, b, Math.min(alpha, 1.0)));
            }
        }
        return img;
    }
}