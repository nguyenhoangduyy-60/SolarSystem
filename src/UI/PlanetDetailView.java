package UI;

import Models.ArtificialSatellite;
import Models.Moon;
import Models.Planet;
import javafx.animation.AnimationTimer;
import javafx.scene.AmbientLight;
import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.PointLight;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.image.Image;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Cylinder;
import javafx.scene.shape.Sphere;
import javafx.scene.transform.Rotate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public class PlanetDetailView extends SubScene {

    private final double detailRadius = 150;
    private AnimationTimer timer;
    private Group sceneRoot;
    
    private Group worldContainer; 

    private boolean isPaused = false;
    private boolean isDragging = false; 
    
    // Quản lý Animation
    private List<ArtificialSatellite> artSatellites;
//    private Map<ArtificialSatellite, Group> artNodes = new HashMap<>();
    private Map<Moon, Group> moonNodes = new HashMap<>();
    private Map<Moon, Rotate> moonSpins = new HashMap<>();
    private Rotate planetSpin;

    // BiConsumer để gửi Vĩ độ, Kinh độ ra ngoài
    private BiConsumer<Double, Double> onCoordinatesHover;
    private Runnable onMouseExited;
    
    private double mouseOldX, mouseOldY;
    private Rotate viewRotateX = new Rotate(0, Rotate.X_AXIS);
    private Rotate viewRotateY = new Rotate(0, Rotate.Y_AXIS);
    
    private Map<ArtificialSatellite, Rotate> artOrbitSpins = new HashMap<>();

    public PlanetDetailView(Planet planet, List<Moon> moons, List<ArtificialSatellite> satellites) {
        super(new Group(), 600, 600, true, SceneAntialiasing.BALANCED);
        this.setFill(Color.BLACK);
        this.artSatellites = satellites;
        
        sceneRoot = (Group) this.getRoot();
        worldContainer = new Group();
        sceneRoot.getChildren().add(worldContainer);
        
        worldContainer.getTransforms().addAll(viewRotateY, viewRotateX);

        // TẠO HÀNH TINH CHÍNH
        Group detailGroup = new Group();
        Sphere detailPlanet = new Sphere(detailRadius);
        PhongMaterial material = new PhongMaterial();
        Image planetTex = new Image(planet.getTexturePath().trim(), true);
        material.setDiffuseMap(planetTex);
        if (planet.getName().equals("Sun")) material.setSelfIlluminationMap(planetTex);
        detailPlanet.setMaterial(material);
        detailGroup.getChildren().add(detailPlanet);

        // Vành đai
        if (planet.getName().equals("Saturn")) {
            Cylinder ring = new Cylinder(detailRadius * 2.2, 1);
            PhongMaterial ringMat = new PhongMaterial(Color.rgb(200, 180, 150, 0.6));
            ring.setMaterial(ringMat);
            ring.setRotationAxis(Rotate.X_AXIS); ring.setRotate(90);
            detailGroup.getChildren().add(ring);
        }

        planetSpin = new Rotate(0, Rotate.Y_AXIS);
        Rotate tilt = new Rotate(planet.getAxialTilt(), Rotate.Z_AXIS);
        detailPlanet.getTransforms().addAll(tilt, planetSpin);
        worldContainer.getChildren().add(detailPlanet);

        // TẠO Các vệ tinh tự nhiên (MOONS)
        for (Moon moon : moons) {
            Group mGroup = new Group();
            Sphere mSphere = new Sphere(moon.getRadius());
            PhongMaterial mMat = new PhongMaterial();
            mMat.setDiffuseMap(new Image(moon.getTexturePath().trim(), true));
            mSphere.setMaterial(mMat);
            mGroup.getChildren().add(mSphere);

            Rotate mTilt = new Rotate(moon.getAxialTilt(), Rotate.Z_AXIS);
            Rotate mSpin = new Rotate(0, Rotate.Y_AXIS);
            mGroup.getTransforms().addAll(mTilt, mSpin);
            
            moonSpins.put(moon, mSpin);
            moonNodes.put(moon, mGroup);
            worldContainer.getChildren().add(mGroup);

            Circle orbit = new Circle(moon.getDistanceToPlanet());
            orbit.setFill(Color.TRANSPARENT);
            orbit.setStroke(Color.rgb(255, 255, 255, 0.4));
            orbit.setStrokeWidth(1.5);
            orbit.setRotationAxis(Rotate.X_AXIS); orbit.setRotate(90);
            worldContainer.getChildren().add(orbit);
        }

        // TẠO VỆ TINH NHÂN TẠO CÓ SẴN
        for (ArtificialSatellite sat : artSatellites) {
            createSatellite3D(sat);
        }

        // CAMERA VÀ ÁNH SÁNG
        PerspectiveCamera camera = new PerspectiveCamera(true);
        camera.setTranslateZ(-800);
        camera.setNearClip(0.1); camera.setFarClip(5000.0);
        this.setCamera(camera);

        sceneRoot.getChildren().addAll(
            new PointLight(Color.WHITE) {{ setTranslateZ(-1000); }},
            new AmbientLight(Color.rgb(100, 100, 100))
        );
        
        this.setOnMousePressed(e -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                mouseOldX = e.getSceneX(); mouseOldY = e.getSceneY();
                isDragging = true; // Bắt đầu xoay hướng nhìn
            }
        });
        
        this.setOnMouseReleased(e -> isDragging = false);

        this.setOnMouseDragged(e -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                double deltaX = e.getSceneX() - mouseOldX;
                double deltaY = e.getSceneY() - mouseOldY;
                viewRotateY.setAngle(viewRotateY.getAngle() + deltaX * 0.3);
                viewRotateX.setAngle(viewRotateX.getAngle() - deltaY * 0.3);
                mouseOldX = e.getSceneX(); mouseOldY = e.getSceneY();
            }
        });

        // SỰ KIỆN CHUỘT
        this.setOnScroll(event -> {
            double newZ = camera.getTranslateZ() + event.getDeltaY() * 2.0;
            if (newZ < -250 && newZ > -3000) camera.setTranslateZ(newZ);
        });

        detailPlanet.setOnMouseMoved(event -> {
            if (onCoordinatesHover != null && event.getPickResult().getIntersectedNode() == detailPlanet) {
                javafx.geometry.Point2D texCoord = event.getPickResult().getIntersectedTexCoord();
                if (texCoord != null) {
                    double lat = 90.0 - (texCoord.getY() * 180.0);
                    double lon = (texCoord.getX() * 360.0) - 180.0;
                    onCoordinatesHover.accept(lat, lon);
                }
            }
        });

        detailPlanet.setOnMouseExited(e -> {
            if (onMouseExited != null) onMouseExited.run();
        });

        // ANIMATION TIMER
        timer = new AnimationTimer() {
            long lastUpdate = 0;
            @Override
            public void handle(long now) {
                if (lastUpdate == 0) { lastUpdate = now; return; }
                double deltaTime = (now - lastUpdate) / 1_000_000_000.0;
                lastUpdate = now;
                
                if (isPaused || isDragging) return;

                planetSpin.setAngle(planetSpin.getAngle() + planet.getRotationSpeed() * deltaTime * 50);

                // Di chuyển Moons
                for (Moon moon : moons) {
                    Group mGroup = moonNodes.get(moon);
                    Rotate mSpin = moonSpins.get(moon);
                    double r = moon.getDistanceToPlanet();
                    double step = Math.sqrt(planet.getGravity() / Math.pow(r, 3)) * deltaTime * 10.0;
                    moon.setCurrentAngle(moon.getCurrentAngle() + step);
                    mGroup.setTranslateX(r * Math.cos(moon.getCurrentAngle()));
                    mGroup.setTranslateZ(r * Math.sin(moon.getCurrentAngle()));
                    mSpin.setAngle(mSpin.getAngle() + moon.getRotationSpeed() * deltaTime * 50);
                }

                // Di chuyển Vệ tinh nhân tạo
                for (ArtificialSatellite sat : artSatellites) {
                    Rotate orbitSpin = artOrbitSpins.get(sat);
                    if (orbitSpin != null) {
                        double r = detailRadius + sat.getAltitude();
                        // Tính vận tốc góc (Radian/s)
                        double angularVelocity = Math.sqrt(planet.getGravity() / Math.pow(r, 3));
                        
                        // Đổi sang độ (Degrees) vì Rotate.setAngle dùng đơn vị độ
                        double degreesPerSecond = angularVelocity * (180.0 / Math.PI);
                        
                        // Tăng góc dựa trên thời gian thực (Delta Time)
                        double step = degreesPerSecond * deltaTime * 15.0; // 15.0 là hệ số tốc độ mô phỏng
                        orbitSpin.setAngle(orbitSpin.getAngle() + step);
                    }
                }
            }
        };
        timer.start();
    }
    
    public void togglePause() { this.isPaused = !this.isPaused; }


    // Hàm gọi khi có vệ tinh mới được phóng lên
    public void addArtificialSatellite(ArtificialSatellite newSat) {
        artSatellites.add(newSat);
        createSatellite3D(newSat);
    }

    // Hàm tạo 3D cho 1 vệ tinh 
    private void createSatellite3D(ArtificialSatellite sat) {

        double r = detailRadius + sat.getAltitude();

        Sphere redDot = new Sphere(3);
        redDot.setMaterial(new PhongMaterial(Color.RED) {{
            setSelfIlluminationMap(new Image("https://upload.wikimedia.org/wikipedia/commons/thumb/4/4e/Red_dot.svg/1024px-Red_dot.svg.png"));
        }});

        redDot.setTranslateX(r); 

        // NHÓM XOAY QUỸ ĐẠO (Orbit Spin)
        // Kinh độ ban đầu của vệ tinh chính là góc xoay xuất phát
        Rotate orbitSpin = new Rotate(sat.getLongitude(), Rotate.Y_AXIS);
        Group spinGroup = new Group(redDot);
        spinGroup.getTransforms().add(orbitSpin);
        artOrbitSpins.put(sat, orbitSpin); // Lưu lại để Timer tăng góc quay

        // NHÓM NGHIÊNG THEO VĨ ĐỘ (Inclination)
        // Vĩ độ chính là góc nghiêng của cả cái đĩa quỹ đạo so với xích đạo
        Rotate inclination = new Rotate(sat.getLatitude(), Rotate.Z_AXIS);
        Group tiltGroup = new Group(spinGroup);
        tiltGroup.getTransforms().add(inclination);

        // THÊM VÀO THẾ GIỚI
        worldContainer.getChildren().add(tiltGroup);

        //  VẼ ĐƯỜNG TRÒN QUỸ ĐẠO (Dán vào nhóm nghiêng để nó nghiêng theo)
//        Circle orbitLine = new Circle(r);
//        orbitLine.setFill(Color.TRANSPARENT);
//        orbitLine.setStroke(Color.rgb(255, 0, 0, 0.2)); // Đỏ mờ
//        orbitLine.setStrokeWidth(0.5);
//        orbitLine.setRotationAxis(Rotate.X_AXIS);
//        orbitLine.setRotate(90);
//        orbitLine.getTransforms().add(inclination); // Nghiêng đường quỹ đạo đi
//        worldContainer.getChildren().add(orbitLine);
    }

    public void stopAnimation() {
        if (timer != null) timer.stop();
    }

    // Thiết lập hàm Callback để báo tọa độ ra ngoài Sidebar
    public void setOnCoordinatesChanged(BiConsumer<Double, Double> onHover, Runnable onExit) {
        this.onCoordinatesHover = onHover;
        this.onMouseExited = onExit;
    }
}