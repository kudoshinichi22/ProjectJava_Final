package com.routing;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Point3D;
import javafx.geometry.Pos;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Sphere;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class App extends Application {
    private SolarManager manager = new SolarManager();
    private Group world3D = new Group();
    private Group cameraPivot = new Group();
    private PerspectiveCamera camera = new PerspectiveCamera(true);
    private Rotate rotateX = new Rotate(20, Rotate.X_AXIS);
    private Rotate rotateY = new Rotate(0, Rotate.Y_AXIS);
    private double anchorX, anchorY, anchorAngleX, anchorAngleY;

    private StarField starField;
    private SunEffect sunEffect;
    private AmbientLight ambientLight;

    private VBox leftPanel;
    private VBox infoContent; 
    private TabPane tabPane;
    private Tab tabRouting;

    private Label lblName, lblRadius, lblTemp, lblRouting;
    private Label lblType, lblSpeed, lblLat, lblLon, lblMass, lblLaunchDate, lblStatus;

    private Slider rotSlider, orbSlider;
    private Button btnHistory;
    private TextArea txtSatHistory = new TextArea();

    @Override
    public void start(Stage stage) {
        manager.planets = SpaceDAO.loadPlanetsFromDB();
        manager.initSatellites();
        manager.initMoon();

        PlanetObject dbMoon = manager.planets.stream().filter(p -> p.name.equalsIgnoreCase("Moon")).findFirst()
                .orElse(null);
        if (dbMoon != null && manager.moon != null) {
            manager.moon.realRadius = dbMoon.realRadius;
            manager.moon.mass = dbMoon.mass;
            manager.moon.temperature = dbMoon.temperature;
            manager.moon.rotationSpeed = dbMoon.rotationSpeed;
            manager.moon.latitude = dbMoon.latitude;
            manager.moon.longitude = dbMoon.longitude;
            manager.planets.remove(dbMoon); 
        }
        Sphere sun = new Sphere(90);
        manager.setSun(sun);
        PhongMaterial sunMat = new PhongMaterial();
        try {
            sunMat.setDiffuseMap(new Image(getClass().getResource("/sun_texture.jpg").toExternalForm()));
        } catch (Exception e) {
        }
        sunMat.setSelfIlluminationMap(sunMat.getDiffuseMap());
        sun.setMaterial(sunMat);

        starField = new StarField(manager);
        world3D.getChildren().addAll(starField.getAllNodes());
        world3D.getChildren().add(sun);

        sunEffect = new SunEffect(sun);
        world3D.getChildren().addAll(sunEffect.getNodes());

        for (SatelliteObject sat : manager.satellites)
            world3D.getChildren().add(sat.tiltGroup);
            

        world3D.getChildren().addAll(manager.beam1.getGroup(), manager.beam2.getGroup(), manager.beam3.getGroup(), manager.beam4.getGroup());

        for (PlanetObject p : manager.planets) {
            String pName = p.name.trim();
            if (!pName.equalsIgnoreCase("Sun") && !pName.equalsIgnoreCase("Moon")) {
                world3D.getChildren().addAll(p.group, p.orbitLine);
            }
        }
        if (manager.moon != null)
            world3D.getChildren().addAll(manager.moon.group, manager.moon.orbitLine);

        camera.setFarClip(25000);
        cameraPivot.getChildren().add(camera);
        cameraPivot.getTransforms().addAll(rotateX, rotateY);

        ambientLight = new AmbientLight(Color.rgb(60, 60, 60));
        world3D.getChildren().addAll(cameraPivot, ambientLight, new PointLight(Color.WHITE));

        SubScene subScene = new SubScene(world3D, 1200, 800, true, SceneAntialiasing.BALANCED);
        subScene.setCamera(camera);
        subScene.setFill(Color.BLACK);

        leftPanel = new VBox(10);
        leftPanel.setPrefWidth(280);
        leftPanel.setMaxWidth(280);
        leftPanel.setVisible(false);
        leftPanel.setStyle(
                "-fx-background-color: #181818; -fx-padding: 20; -fx-border-color: #444; -fx-border-width: 0 1 0 0;");
        leftPanel.setCache(true);
        leftPanel.setCacheHint(CacheHint.SPEED);

        tabPane = new TabPane();
        Tab tabInfo = new Tab("Thông tin");
        tabInfo.setClosable(false);
        infoContent = new VBox(12);

        lblName = new Label();
        lblName.setStyle("-fx-text-fill: #00ffcc; -fx-font-size: 20; -fx-font-weight: bold;");
        lblRadius = new Label();
        lblTemp = new Label();
        lblRouting = new Label();
        lblType = new Label();
        lblSpeed = new Label();
        lblLat = new Label();
        lblLon = new Label();
        lblMass = new Label();
        lblLaunchDate = new Label();
        lblStatus = new Label();

        Stream.of(lblRadius, lblTemp, lblType, lblSpeed, lblLat, lblLon, lblMass, lblLaunchDate, lblStatus)
                .forEach(l -> l.setTextFill(Color.WHITE));

        lblRouting.setStyle("-fx-text-fill: #32CD32; -fx-font-size: 13; -fx-font-style: italic;");

        txtSatHistory.setPrefHeight(150);
        txtSatHistory.setEditable(false);
        txtSatHistory.setWrapText(true);
        txtSatHistory
                .setStyle("-fx-control-inner-background: #000; -fx-text-fill: #00FF00; -fx-font-family: 'Consolas';");
        txtSatHistory.setVisible(false);
        txtSatHistory.setManaged(false);

        btnHistory = new Button("Xem Lịch Sử Truyền Tin");
        btnHistory.setStyle("-fx-background-color: #444; -fx-text-fill: white; -fx-font-weight: bold;");
        btnHistory.setOnAction(e -> {
            leftPanel.setCache(false);
            boolean isShowing = !txtSatHistory.isVisible();
            txtSatHistory.setVisible(isShowing);
            txtSatHistory.setManaged(isShowing);
            if (isShowing)
                updateHistoryText(manager.currentTarget);

            javafx.application.Platform.runLater(() -> {
                leftPanel.setCache(true);
                leftPanel.setCacheHint(CacheHint.SPEED);
            });
        });

        tabInfo.setContent(infoContent);

        Tab tabControl = new Tab("Điều khiển");
        tabControl.setClosable(false);
        VBox controlContent = new VBox(15);
        rotSlider = new Slider(-5, 5, 0);
        orbSlider = new Slider(-0.5, 0.5, 0);
        Label lblRotSpeed = new Label("Tốc độ quay:");
        lblRotSpeed.setTextFill(Color.WHITE);
        lblRotSpeed.setStyle("-fx-font-weight: bold;");

        Label lblOrbSpeed = new Label("Tốc độ quỹ đạo:");
        lblOrbSpeed.setTextFill(Color.WHITE);
        lblOrbSpeed.setStyle("-fx-font-weight: bold;");

        controlContent.getChildren().addAll(lblRotSpeed, rotSlider, lblOrbSpeed, orbSlider);
        tabControl.setContent(controlContent);

        tabRouting = new Tab("Định Tuyến");
        tabRouting.setClosable(false);
        VBox routingContent = new VBox(15);
        ComboBox<String> cbStart = new ComboBox<>();
        cbStart.getItems().addAll("Trạm Đà Nẵng", "Trạm New York", "Trạm London", "Trạm Tokyo", "Trạm Sydney",
                "Trạm Rio de Janeiro");
        cbStart.setValue("Trạm London");

        ComboBox<String> cbEnd = new ComboBox<>();
        cbEnd.getItems().addAll("Trạm Đà Nẵng", "Trạm New York", "Trạm London", "Trạm Tokyo", "Trạm Sydney",
                "Trạm Rio de Janeiro");
        cbEnd.setValue("Trạm Sydney");

        TextField txtContent = new TextField();
        txtContent.setPromptText("Nhập nội dung...");
        Button btnStartRoute = new Button("Bắt đầu truyền");
        btnStartRoute.setStyle("-fx-background-color: #32CD32; -fx-text-fill: white; -fx-font-weight: bold;");

        Label lblLastRoute = new Label("Lộ trình gần nhất: Chưa thực hiện.");
        lblLastRoute.setStyle("-fx-text-fill: white; -fx-wrap-text: true;");
        lblLastRoute.setPrefWidth(260);

        btnStartRoute.setOnAction(e -> {
            leftPanel.setCache(false);
            lblLastRoute.setText("Đang dò tìm vệ tinh... Vui lòng chờ...");
            btnStartRoute.setDisable(true); 

            String startNode = cbStart.getValue();
            String endNode = cbEnd.getValue();
            String msg = txtContent.getText().trim().isEmpty() ? "Gói tin bảo mật" : txtContent.getText();

            new Thread(() -> {
                String generatedRoute = manager.executeRouting(startNode, endNode, msg);

                javafx.application.Platform.runLater(() -> {
                    lblLastRoute.setText(generatedRoute);
                    if (txtSatHistory.isVisible()) {
                        updateHistoryText(manager.currentTarget);
                    }
                    btnStartRoute.setDisable(false); 
                    leftPanel.setCache(true);
                    leftPanel.setCacheHint(CacheHint.SPEED);
                });
            }).start();
        });

        routingContent.getChildren().addAll(new Label("Điểm phát (A):"), cbStart, new Label("Điểm thu (B):"), cbEnd,
                txtContent, btnStartRoute, lblLastRoute);
        tabRouting.setContent(routingContent);

        tabPane.getTabs().addAll(tabInfo, tabControl);
        leftPanel.getChildren().add(tabPane);

        StackPane root = new StackPane();
        subScene.widthProperty().bind(root.widthProperty());
        subScene.heightProperty().bind(root.heightProperty());

        VBox menu = new VBox(10);
        menu.setVisible(false);
        menu.setStyle("-fx-background-color: #181818; -fx-padding: 20;");
        menu.setMaxWidth(220);
        menu.setCache(true);
        menu.setCacheHint(CacheHint.SPEED);

        Button btnHamburger = new Button("≡");
        btnHamburger.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 30;");
        btnHamburger.setOnAction(e -> menu.setVisible(!menu.isVisible()));

        Label lblPlanets = new Label("HỆ MẶT TRỜI");
        lblPlanets.setPrefWidth(180);
        lblPlanets.setAlignment(Pos.CENTER);
        lblPlanets.setStyle(
                "-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6; -fx-background-radius: 3;");

        Label lblSatellites = new Label("CÁC VỆ TINH");
        lblSatellites.setPrefWidth(180);
        lblSatellites.setAlignment(Pos.CENTER);
        lblSatellites.setStyle(
                "-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6; -fx-background-radius: 3;");

        menu.getChildren().add(lblPlanets);

        List<String> planetTargets = new ArrayList<>();
        planetTargets.add("All");
        planetTargets.add("Sun");
        planetTargets.add("Moon");
        for (PlanetObject p : manager.planets) {
            String pName = p.name.trim();
            if (!pName.equalsIgnoreCase("Sun")) {
                planetTargets.add(p.name);
            }
        }

        for (String t : planetTargets) {
            Button b = new Button(t);
            b.setPrefWidth(180);
            b.setOnAction(e -> {
                manager.showDetail(t, sun);
                menu.setVisible(false);

                boolean showAll = t.equals("All");
                for (PlanetObject p : manager.planets) {
                    if (!p.name.equalsIgnoreCase("Sun")) {
                        boolean isTarget = p.name.equals(t);
                        p.group.setVisible(showAll || isTarget);
                        p.orbitLine.setVisible(showAll || isTarget);
                    }
                }
                if (manager.moon != null) {
                    boolean isMoonTarget = t.equals("Moon");
                    boolean isEarthTarget = t.equals("Trái Đất");
                    manager.moon.group.setVisible(showAll || isMoonTarget || isEarthTarget);
                    manager.moon.orbitLine.setVisible(showAll || isMoonTarget || isEarthTarget);
                }

                if (!t.equals("All")) {
                    leftPanel.setVisible(true);
                    updateUIForTarget(t);
                    ambientLight.setColor(Color.rgb(230, 230, 230));
                } else {
                    leftPanel.setVisible(false);
                    ambientLight.setColor(Color.rgb(60, 60, 60));
                }

                if (t.equals("Sun")) {
                    rotateX.setAngle(0);
                    rotateY.setAngle(0);
                    camera.setTranslateZ(-400);
                    camera.setTranslateX(-30);
                } else if (t.equals("All")) {
                    rotateX.setAngle(20);
                    rotateY.setAngle(0);
                    camera.setTranslateZ(-1500);
                    camera.setTranslateX(0);
                } else {
                    PlanetObject pObj = manager.planets.stream().filter(p -> p.name.equals(t)).findFirst().orElse(null);

                    if (pObj == null && t.equals("Moon")) {
                        pObj = manager.moon;
                    }

                    if (pObj != null) {
                        rotateX.setAngle(0); 
                        rotateY.setAngle(0);

                        double radius = pObj.sphere.getRadius();
                        double targetZ;

                        if (t.equals("Moon")) {
                            targetZ = radius * -2.5;
                        } else {
                            targetZ = radius * -7;
                        }

                        camera.setTranslateZ(targetZ);
                        camera.setTranslateX(targetZ * -0.1);
                    }
                }
            });
            menu.getChildren().add(b);
        }

        menu.getChildren().add(lblSatellites);
        for (SatelliteObject s : manager.satellites) {
            Button b = new Button(s.name);
            b.setPrefWidth(180);
            b.setOnAction(e -> {
                manager.showDetail(s.name, sun); 
                menu.setVisible(false);

                for (PlanetObject p : manager.planets) {
                    boolean isEarth = p.name.equalsIgnoreCase("Trái Đất");
                    p.group.setVisible(isEarth);
                    p.orbitLine.setVisible(isEarth);
                }
                if (manager.moon != null) {
                    manager.moon.group.setVisible(false);
                    manager.moon.orbitLine.setVisible(false);
                }

                leftPanel.setVisible(true);
                updateUIForTarget(s.name);

                camera.setTranslateZ(-35);
                camera.setTranslateX(0);
                rotateX.setAngle(10); 
            });
            menu.getChildren().add(b);
        }

        root.getChildren().addAll(subScene, leftPanel, menu, btnHamburger);
        StackPane.setAlignment(leftPanel, Pos.CENTER_LEFT);
        StackPane.setAlignment(btnHamburger, Pos.TOP_RIGHT);
        StackPane.setAlignment(menu, Pos.TOP_RIGHT);
        StackPane.setMargin(menu, new Insets(60, 20, 0, 0));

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
                sunEffect.update(manager.currentTarget.equals("Sun") || manager.currentTarget.equals("All"));
                
                if (manager.currentTarget.equals("Sun")) {
                    cameraPivot.setTranslateY(0);
                    cameraPivot.setTranslateZ(0);
                    cameraPivot.setTranslateX(-40);
                    camera.setTranslateZ(-400);
                } else if (manager.currentTarget.equals("Moon")) {
                    camera.setTranslateZ(-12);
                    camera.setTranslateX(1.5);
                }
                else {
                    SatelliteObject trackingSat = manager.satellites.stream()
                            .filter(sat -> sat.name.equals(manager.currentTarget))
                            .findFirst().orElse(null);

                    if (trackingSat != null) {
                        PlanetObject earth = manager.planets.stream()
                                .filter(p -> p.name.equalsIgnoreCase("Trái Đất"))
                                .findFirst().orElse(null);

                        if (earth != null) {
                            double earthX = earth.group.getTranslateX();
                            double earthY = earth.group.getTranslateY();
                            double earthZ = earth.group.getTranslateZ();

                            double satLocalX = trackingSat.group.getTranslateX();
                            double satLocalY = trackingSat.group.getTranslateY();
                            double satLocalZ = trackingSat.group.getTranslateZ();

                            double finalX = earthX + satLocalX;
                            double finalY = earthY + satLocalY;
                            double finalZ = earthZ + satLocalZ;

                            cameraPivot.setTranslateX(finalX);
                            cameraPivot.setTranslateY(finalY);
                            cameraPivot.setTranslateZ(finalZ);

                            camera.setTranslateZ(-35); 
                            camera.setTranslateX(-10); 
                        }
                    }
                }
            }
        }.start();

        stage.setScene(new Scene(root, 1200, 800));
        stage.show();
    }

    private void updateUIForTarget(String targetName) {
        lblName.setText("Mục tiêu: " + targetName);
        infoContent.getChildren().clear();
        infoContent.getChildren().add(lblName);

        PlanetObject pObj = manager.planets.stream().filter(p -> p.name.equals(targetName)).findFirst().orElse(null);

        if (pObj == null && targetName.equals("Moon")) {
            pObj = manager.moon;
        }

        SatelliteObject sObj = manager.satellites.stream().filter(s -> s.name.equals(targetName)).findFirst()
                .orElse(null);
        boolean isRoutingPlanet = targetName.equals("Trái Đất");

        if (pObj != null) {
            lblRadius.setText("Bán kính: " + String.format("%,.0f", pObj.realRadius) + " km");
            lblMass.setText("Khối lượng: " + pObj.mass + " kg");

            lblTemp.setText("Nhiệt độ: " + pObj.temperature);
            lblSpeed.setText(String.format("Tốc độ quay: %,.2f km/h", pObj.rotationSpeed));
            lblLat.setText(String.format("Vĩ độ: %.4f", pObj.latitude));
            lblLon.setText(String.format("Kinh độ: %.4f", pObj.longitude));

            infoContent.getChildren().addAll(lblRadius, lblMass, lblTemp, lblSpeed, lblLat, lblLon);

            txtSatHistory.setVisible(false);
            txtSatHistory.setManaged(false);

            if (isRoutingPlanet) {
                if (!tabPane.getTabs().contains(tabRouting))
                    tabPane.getTabs().add(tabRouting);
            } else {
                tabPane.getTabs().remove(tabRouting);
            }

        } else if (sObj != null) {
            lblType.setText("Loại: " + sObj.type);
            lblSpeed.setText(String.format("Vận tốc: %,.2f km/s", sObj.orbitSpeed * 100)); 
            lblLat.setText(String.format("Vĩ độ: %.4f", sObj.latitude));
            lblLon.setText(String.format("Kinh độ: %.4f", sObj.longitude));
            lblMass.setText("Khối lượng: " + sObj.mass);
            lblLaunchDate.setText("Ngày bay lên: " + sObj.launchDate);
            lblStatus.setText("Trạng thái: " + sObj.status);
            lblStatus.setTextFill(sObj.status.contains("hoạt động") ? Color.LIME : Color.YELLOW);

            lblRouting.setText("Đang theo dõi mục tiêu...");

            infoContent.getChildren().addAll(
                    lblType, lblSpeed, lblLat, lblLon, lblMass, lblLaunchDate, lblStatus, lblRouting, btnHistory,
                    txtSatHistory);

            txtSatHistory.setVisible(false);
            txtSatHistory.setManaged(false);
            tabPane.getTabs().remove(tabRouting);
        } else {
            txtSatHistory.setVisible(false);
            txtSatHistory.setManaged(false);
            tabPane.getTabs().remove(tabRouting);
        }
    }

    private void updateHistoryText(String satName) {
        for (SatelliteObject sat : manager.satellites) {
            if (sat.name.equals(satName)) {
                String logs = String.join("\n---\n", sat.messageLogs);
                txtSatHistory.setText(logs.isEmpty() ? "Vệ tinh chưa nhận được dữ liệu nào." : logs);
                txtSatHistory.setScrollTop(Double.MAX_VALUE);
                break;
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}