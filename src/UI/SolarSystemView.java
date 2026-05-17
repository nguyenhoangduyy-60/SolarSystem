package UI;

import Models.Planet;
import javafx.animation.AnimationTimer;
import javafx.scene.Group;
import javafx.scene.AmbientLight;
import javafx.scene.PerspectiveCamera;
import javafx.scene.PointLight;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.image.Image;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Circle;
import javafx.scene.shape.CullFace;
import javafx.scene.shape.Sphere;
import javafx.scene.transform.Rotate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;


public class SolarSystemView extends SubScene {
	
	private Map<Planet, Group> planetNodes = new HashMap<>();
    private Map<Planet, Rotate> planetSpins = new HashMap<>();
    
    private double mouseOldX, mouseOldY, mousePosX, mousePosY;
    
    public SolarSystemView(List<Planet> planetsData, Planet sunModel, Consumer<Planet> onPlanetClicked) {
    	super(new Group(), 1000, 700, true, SceneAntialiasing.BALANCED);
    	this.setFill(Color.WHITE);
    	
    	Group world = (Group) this.getRoot();

        // Tạo các hành tinh từ dữ liệu Model
        for (Planet data : planetsData) {
            // Tạo Group bọc hành tinh
            Group planetGroup = new Group();
            
            //  Tạo khối cầu (Luôn để nó ở tâm 0,0,0 của Group)
            Sphere sphere = new Sphere(data.getRadius());
            
            PhongMaterial material = new PhongMaterial();
            try {
                material.setDiffuseMap(new Image(data.getTexturePath().trim(), true));
            } catch (Exception e) {
                material.setDiffuseColor(Color.GRAY);
            }
            
            if (data.getName().equals("Sun")) {
                material.setSelfIlluminationMap(new Image(data.getTexturePath().trim()));
            }
            
            sphere.setMaterial(material);
            planetGroup.getChildren().add(sphere);
            
            sphere.setOnMouseClicked(e ->{
            	onPlanetClicked.accept(data);
            });
            
            
            // Cấu hình góc nghiêng và tự quay (Áp dụng cho Group)
            Rotate tilt = new Rotate(data.getAxialTilt(), Rotate.Z_AXIS);
            Rotate spin = new Rotate(0, Rotate.Y_AXIS);
            planetGroup.getTransforms().addAll(tilt, spin);

            planetSpins.put(data, spin);
            planetNodes.put(data, planetGroup); // LƯU Ý: Phải là planetGroup

            // VỊ TRÍ BAN ĐẦU 
            double distance = data.getDistanceToSun();
            if (distance > 0) {
                planetGroup.setTranslateX(distance * Math.cos(data.getCurrentAngle()));
                planetGroup.setTranslateZ(distance * Math.sin(data.getCurrentAngle()));
            }

            world.getChildren().add(planetGroup);
            
            // Vẽ quỹ đạo 2D
            if (data.getDistanceToSun() > 0) {
                Circle orbit = new Circle(data.getDistanceToSun());
                orbit.setFill(Color.TRANSPARENT);
                orbit.setStroke(Color.rgb(100, 100, 100, 0.5)); 
                orbit.setStrokeWidth(1.0); // Bạn có thể tăng lên 1.5 và thêm DropShadow để bớt răng cưa
                orbit.setRotationAxis(Rotate.X_AXIS);
                orbit.setRotate(90);
                world.getChildren().add(orbit);
            }
        }
        
        AnimationTimer orbitTimer = new AnimationTimer() {
        	private long lastUpdate = 0;
            @Override
            public void handle(long now) {
            	// Nếu là khung hình đầu tiên, khởi tạo thời gian rồi bỏ qua
                if (lastUpdate == 0) {
                    lastUpdate = now;
                    return;
                }
                // TÍNH DELTA TIME (Đổi từ Nano-giây sang Giây)
                // Đây là khoảng thời gian thực tế tính từ khung hình trước đến khung hình này
                double deltaTime = (now - lastUpdate) / 1_000_000_000.0;
                lastUpdate = now;
                
                // Duyệt qua từng hành tinh trong danh sách
                for (Map.Entry<Planet, Group> entry : planetNodes.entrySet()) {
                    Planet data = entry.getKey();
                    Group planetGroup = entry.getValue();
                    Rotate spin = planetSpins.get(data);

                    double r = data.getDistanceToSun();
                    
                    if (r > 0) { 
                        // Tính toán vận tốc góc (giữ nguyên hằng số của bạn)
                        double angularVelocity = Math.sqrt(sunModel.getGravity() / Math.pow(r, 3));
                        
                        // NHÂN VỚI deltaTime ĐỂ ĐẢM BẢO MƯỢT MÀ
                        // Con số 1.0 ở đây bạn có thể tăng lên 2.0, 5.0 nếu muốn nhanh hơn nữa
                        double step = angularVelocity * deltaTime * 5.0; 
                        
                        // CẬP NHẬT GÓC
                        double newAngle = data.getCurrentAngle() + step;
                        data.setCurrentAngle(newAngle);
                        
                        // Đặt tọa độ dựa trên góc mới
                        planetGroup.setTranslateX(r * Math.cos(newAngle));
                        planetGroup.setTranslateZ(r * Math.sin(newAngle));
                    }
                    
                    // Tự quay quanh trục cũng phải nhân với deltaTime
                    double rotationStep = data.getRotationSpeed() * deltaTime * 20.0;
                    spin.setAngle(spin.getAngle() + rotationStep);
                	}
                }
        	};
        orbitTimer.start();

        // Ánh sáng
        // Ánh sáng tại tâm Mặt trời 
        PointLight sunLight = new PointLight(Color.WHITE);
        sunLight.setTranslateX(0);
        sunLight.setTranslateY(0);
        sunLight.setTranslateZ(0);
        world.getChildren().add(sunLight);

        // Ánh sáng môi trường 
        AmbientLight ambient = new AmbientLight(Color.rgb(120, 120, 120)); 
        world.getChildren().add(ambient);

        //đèn phụ phía xa 
        PointLight fillLight = new PointLight(Color.rgb(90, 90, 90));
        fillLight.setTranslateY(-500);
        fillLight.setTranslateZ(-500);
        world.getChildren().add(fillLight);

        // Thiết lập Camera
        PerspectiveCamera camera = new PerspectiveCamera(true);
        camera.setNearClip(0.1);
        camera.setFarClip(15000.0);
        camera.setTranslateZ(-3500); 
        camera.setTranslateY(-200); 
        this.setCamera(camera);
        
        Sphere skybox = new Sphere(5000);

        PhongMaterial skyMaterial = new PhongMaterial();
        skyMaterial.setDiffuseMap(new Image("https://www.solarsystemscope.com/textures/download/2k_stars_milky_way.jpg"));

        skybox.setMaterial(skyMaterial);

        skybox.setCullFace(CullFace.NONE); 

        // Cho vào thế giới 3D
        world.getChildren().add(skybox);
    	
        // THIET LAP SK CHO HE MAT TROI
        // Tạo 2 phép xoay gắn vào 'world' (Hệ mặt trời)
        Rotate rotateX = new Rotate(0, Rotate.X_AXIS);
        Rotate rotateY = new Rotate(0, Rotate.Y_AXIS);
        world.getTransforms().addAll(rotateX, rotateY);
        

        this.setOnMousePressed(event -> {
            if (event.getButton() == MouseButton.SECONDARY) { 
                mouseOldX = event.getSceneX();
                mouseOldY = event.getSceneY();
            }
        });

        this.setOnMouseDragged(event -> {
            if (event.getButton() == MouseButton.SECONDARY) { 
                mousePosX = event.getSceneX();
                mousePosY = event.getSceneY();
                
                // Tính toán độ lệch di chuyển của chuột
                double deltaX = mousePosX - mouseOldX;
                double deltaY = mousePosY - mouseOldY;
                
                // Thay đổi góc xoay dựa trên độ lệch (số 0.3 là độ nhạy)
                rotateY.setAngle(rotateY.getAngle() + deltaX * 0.3);
                rotateX.setAngle(rotateX.getAngle() - deltaY * 0.3);
                
                mouseOldX = mousePosX;
                mouseOldY = mousePosY;
            }
        });
        
        this.setOnScroll(event -> {
	        	// Lấy giá trị cuộn (thường là 40 hoặc -40 mỗi nấc)
	            double delta = event.getDeltaY();
	            
	            // Tốc độ zoom (bạn có thể chỉnh số này để zoom nhanh hay chậm)
	            double zoomSpeed = 2.0; 
	            
	            // Tính toán vị trí Z mới
	            double newZ = camera.getTranslateZ() + delta * zoomSpeed;
	            // GIỚI HẠN ZOOM 
	            if (newZ < -200 && newZ > -5000) {
	                camera.setTranslateZ(newZ);
	            }
            
        });
    }
}
