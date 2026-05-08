package com.routing;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Sphere;

import java.util.*;

/**
 * OrbitTrailFX — Đường di chuyển quỹ đạo MỜ DẦN và MẤT DẦN cho TẤT CẢ hành
 * tinh.
 *
 * Khác với trailNodes trong PlanetObject (chỉ vẽ khi isDetailView),
 * class này vẽ trail CHO TẤT CẢ hành tinh ngay cả trong chế độ "All".
 *
 * Đặc điểm:
 * - Mỗi hành tinh có màu trail riêng biệt
 * - Các chấm phía sau mờ dần đến 0 (mất hẳn)
 * - Số chấm trail có thể cấu hình (mặc định 60 chấm)
 * - Kích thước chấm giảm dần từ lớn → nhỏ
 *
 * CÁCH TÍCH HỢP VÀO App.java (chỉ thêm 2 dòng):
 * OrbitTrailFX trailFX = new OrbitTrailFX(manager); // <-- thêm dòng này
 * world3D.getChildren().add(trailFX.getTrailGroup()); // <-- thêm dòng này
 * (đặt TRƯỚC dòng add các planet để trail nằm dưới planet)
 *
 * Trong AnimationTimer, thêm:
 * trailFX.update(); // <-- thêm dòng này
 */
public class OrbitTrailFX {

    private final SolarManager manager;
    private final Group trailGroup = new Group();

    // Map: planet name → danh sách chấm trail (deque để pop đầu cuối)
    private final Map<String, Deque<TrailDot>> trailMap = new LinkedHashMap<>();

    // Màu trail cho từng hành tinh (theo thứ tự Mercury→Neptune)
    private static final Color[] TRAIL_COLORS = {
            Color.rgb(180, 130, 80), // Mercury — nâu xám
            Color.rgb(220, 180, 80), // Venus — vàng cam
            Color.rgb(50, 150, 255), // Earth — xanh dương
            Color.rgb(200, 80, 40), // Mars — đỏ cam
            Color.rgb(200, 150, 100), // Jupiter — cam nâu
            Color.rgb(210, 190, 130), // Saturn — vàng nhạt
            Color.rgb(100, 220, 220), // Uranus — xanh cyan
            Color.rgb(80, 100, 220), // Neptune — xanh đậm
    };

    // Số chấm tối đa mỗi trail
    private static final int MAX_TRAIL_DOTS = 60;
    // Khoảng cách tối thiểu giữa 2 chấm (tránh chấm chồng lên nhau)
    private static final double MIN_DOT_SPACING = 1.5;

    public OrbitTrailFX(SolarManager manager) {
        this.manager = manager;

        // Khởi tạo Deque cho mỗi planet
        for (PlanetObject p : manager.planets) {
            trailMap.put(p.name, new ArrayDeque<>());
        }
    }

    // =========================================================================
    // UPDATE — Gọi mỗi frame trong AnimationTimer
    // =========================================================================
    public void update() {
        int colorIndex = 0;
        for (PlanetObject p : manager.planets) {
            Color trailColor = TRAIL_COLORS[Math.min(colorIndex, TRAIL_COLORS.length - 1)];
            colorIndex++;

            Deque<TrailDot> dots = trailMap.get(p.name);
            if (dots == null)
                continue;

            double px = p.group.getTranslateX();
            double py = p.group.getTranslateY();
            double pz = p.group.getTranslateZ();

            // Chỉ thêm chấm mới nếu planet đã di chuyển đủ xa
            boolean shouldAdd = true;
            if (!dots.isEmpty()) {
                TrailDot last = dots.peekFirst();
                double dx = px - last.x;
                double dz = pz - last.z;
                if (Math.sqrt(dx * dx + dz * dz) < MIN_DOT_SPACING) {
                    shouldAdd = false;
                }
            }

            if (shouldAdd) {
                // Tạo chấm mới ở vị trí hiện tại
                double dotRadius = p.sphere.getRadius() * 0.12; // kích thước tỷ lệ với planet
                dotRadius = Math.max(0.8, Math.min(dotRadius, 3.5)); // giới hạn min/max

                Sphere dot = new Sphere(dotRadius);
                dot.setTranslateX(px);
                dot.setTranslateY(py);
                dot.setTranslateZ(pz);

                PhongMaterial mat = new PhongMaterial();
                mat.setDiffuseColor(trailColor);
                // Tự phát sáng để trail luôn thấy được
                javafx.scene.image.WritableImage selfIllum = new javafx.scene.image.WritableImage(1, 1);
                selfIllum.getPixelWriter().setColor(0, 0, trailColor);
                mat.setSelfIlluminationMap(selfIllum);
                dot.setMaterial(mat);
                dot.setOpacity(0.9);

                trailGroup.getChildren().add(dot);
                dots.addFirst(new TrailDot(dot, px, py, pz));

                // Xóa chấm cũ nhất nếu vượt giới hạn
                if (dots.size() > MAX_TRAIL_DOTS) {
                    TrailDot removed = dots.removeLast();
                    trailGroup.getChildren().remove(removed.sphere);
                }
            }

            // Cập nhật độ mờ: chấm đầu (mới nhất) = sáng, chấm cuối = 0
            int totalDots = dots.size();
            int i = 0;
            for (TrailDot td : dots) {
                double ratio = 1.0 - ((double) i / Math.max(totalDots - 1, 1));
                // Dùng hàm bậc 2 để mờ nhanh hơn ở đuôi
                double opacity = ratio * ratio * 0.85;
                td.sphere.setOpacity(Math.max(0, opacity));

                // Kích thước cũng nhỏ dần về cuối
                double scale = 0.4 + ratio * 0.6;
                td.sphere.setScaleX(scale);
                td.sphere.setScaleY(scale);
                td.sphere.setScaleZ(scale);

                i++;
            }

            // Ẩn trail nếu planet đang ở detail view và là planet khác
            if (manager.isDetailView && !manager.currentTarget.equals(p.name)) {
                clearTrailFor(p.name);
            }
        }
    }

    // =========================================================================
    // XÓA TRAIL cho 1 planet cụ thể
    // =========================================================================
    public void clearTrailFor(String planetName) {
        Deque<TrailDot> dots = trailMap.get(planetName);
        if (dots == null)
            return;
        for (TrailDot td : dots) {
            trailGroup.getChildren().remove(td.sphere);
        }
        dots.clear();
    }

    // =========================================================================
    // XÓA TẤT CẢ trail
    // =========================================================================
    public void clearAll() {
        for (String name : trailMap.keySet()) {
            clearTrailFor(name);
        }
    }

    // =========================================================================
    // XÓA TẤT CẢ trail và vô hiệu hóa hiển thị (dùng khi chuyển sang detail view)
    // =========================================================================
    public void clear() {
        clearAll();
    }

    /** Trả về Group để add vào world3D */
    public Group getTrailGroup() {
        return trailGroup;
    }

    // =========================================================================
    // INNER CLASS — Lưu thông tin 1 chấm trail
    // =========================================================================
    private static class TrailDot {
        final Sphere sphere;
        final double x, y, z;

        TrailDot(Sphere sphere, double x, double y, double z) {
            this.sphere = sphere;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }
}