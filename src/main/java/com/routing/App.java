package com.routing;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Sphere;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class App extends Application {
    private SolarManager manager = new SolarManager();
    private Group world3D = new Group();
    private Group cameraPivot = new Group();
    private PerspectiveCamera camera = new PerspectiveCamera(true);
    private Rotate rotateX = new Rotate(20, Rotate.X_AXIS);
    private Rotate rotateY = new Rotate(0, Rotate.Y_AXIS);
    private double anchorX, anchorY, anchorAngleX, anchorAngleY;

    // ═══════════════════════════════════════════════════════════
    // THÊM MỚI: Khai báo 3 module hiệu ứng (không thay đổi code cũ)
    // ═══════════════════════════════════════════════════════════
    private StarField starField;
    private SunEffect sunEffect;
    private OrbitTrailFX trailFX;

    @Override
    public void start(Stage stage) {
        // Khởi tạo các hành tinh (Tốc độ thực tế)
        manager.planets.add(new PlanetObject("Mercury", 7, 80, 0.008, 0.20, "/mercury_texture.jpg", false));
        manager.planets.add(new PlanetObject("Venus", 18, 140, -0.002, 0.08, "/venus_texture.jpg", false));
        manager.planets.add(new PlanetObject("Earth", 20, 200, 0.5, 0.05, "/8k_earth_daymap.jpg", false));
        manager.planets.add(new PlanetObject("Mars", 10, 280, 0.48, 0.026, "/mars_texture.jpg", false));
        manager.planets.add(new PlanetObject("Jupiter", 60, 450, 1.2, 0.004, "/jupiter_texture.jpg", false));
        manager.planets.add(new PlanetObject("Saturn", 50, 650, 1.1, 0.0015, "/saturn_texture.jpg", true));
        manager.planets.add(new PlanetObject("Uranus", 30, 850, -0.7, 0.0006, "/uranus_texture.jpg", true));
        manager.planets.add(new PlanetObject("Neptune", 28, 1050, 0.75, 0.0003, "/neptune_texture.jpg", false));

        // Mặt trời tỏa nhiệt
        Sphere sun = new Sphere(90);
        PhongMaterial sunMat = new PhongMaterial();
        try {
            sunMat.setDiffuseMap(new Image(getClass().getResource("/sun_texture.jpg").toExternalForm()));
        } catch (Exception e) {
        }
        sunMat.setSelfIlluminationMap(sunMat.getDiffuseMap());
        sun.setMaterial(sunMat);
        sun.setEffect(new DropShadow(120, Color.ORANGE));
        starField = new StarField(manager);
        world3D.getChildren().addAll(starField.getAllNodes());

        world3D.getChildren().add(sun);

        // ═══════════════════════════════════════════════════════
        // THÊM MỚI ②: Khởi tạo SunEffect (corona + pulse + flare)
        // Add ngay sau sun để nằm trên sun
        // ═══════════════════════════════════════════════════════
        sunEffect = new SunEffect(sun);
        world3D.getChildren().addAll(sunEffect.getNodes());

        // ═══════════════════════════════════════════════════════
        // THÊM MỚI ③: Khởi tạo OrbitTrailFX (đường quỹ đạo mờ dần)
        // Add trước các planet để trail nằm dưới
        // ═══════════════════════════════════════════════════════
        trailFX = new OrbitTrailFX(manager);
        world3D.getChildren().add(trailFX.getTrailGroup());

        // Khởi tạo Moon riêng biệt
        manager.initMoon();

        // Add các hành tinh vào world3D
        for (PlanetObject p : manager.planets) {
            world3D.getChildren().addAll(p.group, p.orbitTrail);
        }

        // Add Moon vào world3D (riêng)
        if (manager.moon != null) {
            world3D.getChildren().addAll(manager.moon.group, manager.moon.orbitTrail);
        }

        camera.setFarClip(20000);
        cameraPivot.getChildren().add(camera);
        cameraPivot.getTransforms().addAll(rotateX, rotateY);
        world3D.getChildren().addAll(cameraPivot, new AmbientLight(Color.rgb(60, 60, 60)), new PointLight(Color.WHITE));

        SubScene subScene = new SubScene(world3D, 1200, 800, true, SceneAntialiasing.BALANCED);
        subScene.setCamera(camera);
        subScene.setFill(Color.BLACK);

        StackPane root = new StackPane(subScene);
        root.setStyle("-fx-background-color: black;");
        subScene.widthProperty().bind(root.widthProperty());
        subScene.heightProperty().bind(root.heightProperty());

        // Menu 3 gạch
        VBox menu = new VBox(10);
        menu.setVisible(false);
        menu.setStyle("-fx-background-color: rgba(20,20,20,0.85); -fx-padding: 20; -fx-background-radius: 10;");
        menu.setMaxWidth(220);
        StackPane.setAlignment(menu, Pos.TOP_RIGHT);
        StackPane.setMargin(menu, new Insets(60, 20, 0, 0));

        Button btnHamburger = new Button("≡");
        btnHamburger.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 32;");
        btnHamburger.setOnAction(e -> menu.setVisible(!menu.isVisible()));
        StackPane.setAlignment(btnHamburger, Pos.TOP_RIGHT);

        String[] targets = { "All", "Sun", "Mercury", "Venus", "Earth", "Moon", "Mars", "Jupiter", "Saturn", "Uranus",
                "Neptune" };
        for (String t : targets) {
            Button b = new Button(t);
            b.setPrefWidth(180);
            b.setOnAction(e -> {
                manager.showDetail(t, sun);
                rotateX.setAngle(20);
                rotateY.setAngle(0);
            });
            menu.getChildren().add(b);
        }

        // Điều khiển Time Scale (Slider)
        Label lblTime = new Label("Real Rate Scale:");
        lblTime.setTextFill(Color.WHITE);
        Slider timeSlider = new Slider(0, 0.2, 0.05);
        timeSlider.valueProperty().addListener((obs, oldV, newV) -> manager.timeScale = newV.doubleValue());
        menu.getChildren().addAll(new Separator(), lblTime, timeSlider);

        root.getChildren().addAll(menu, btnHamburger);

        subScene.setOnMousePressed(e -> {
            anchorX = e.getSceneX();
            anchorY = e.getSceneY();
            anchorAngleX = rotateX.getAngle();
            anchorAngleY = rotateY.getAngle();
        });
        subScene.setOnMouseDragged(e -> {
            rotateX.setAngle(anchorAngleX - (anchorY - e.getSceneY()) * 0.2);
            rotateY.setAngle(anchorAngleY + (anchorX - e.getSceneX()) * 0.2);
        });

        new javafx.animation.AnimationTimer() {
            @Override
            public void handle(long now) {
                manager.update(cameraPivot, camera, sun);
                starField.update();
                sunEffect.update(manager.currentTarget.equals("Sun"));
                // Chỉ hiển thị quỹ đạo khi ở chế độ "All", không hiển thị khi xem chi tiết
                if (!manager.isDetailView) {
                    trailFX.update();
                } else {
                    // Khi ở chế độ chi tiết, clear trail
                    trailFX.clear();
                }
            }
        }.start();

        stage.setScene(new Scene(root, 1200, 800));
        stage.setTitle("NASA Eyes Simulation - Space Routing 3D");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}