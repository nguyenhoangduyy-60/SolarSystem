package UI;

import DAO.PlanetDAO; 
import javafx.application.Application;
import javafx.scene.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import java.util.List;
import Models.Moon;
import Models.*; // Giữ nguyên import Models của bạn

public class HomeSolar extends Application {


	    @Override
	    public void start(Stage stage) {
	        
	        // LẤY DỮ LIỆU TỪ CƠ SỞ DỮ LIỆU
	        PlanetDAO dao = new PlanetDAO();
	        List<Planet> planetsData = dao.getAllPlanets();
	        
	        Planet sunModel = planetsData.stream()
	            .filter(p -> p.getName().equals("Sun"))
	            .findFirst().orElse(null);

	        if (sunModel == null) {
	            System.out.println("Lỗi: Không tìm thấy Mặt Trời trong CSDL!");
	            return;
	        }

	        // KHỞI TẠO CÁC COMPONENT GIAO DIỆN TỪ CÁC FILE ĐÃ TÁCH
	        
	        // Khởi tạo vùng 3D (Truyền lệnh this::showPlanetDetail để xử lý khi click vào hành tinh)
	        SolarSystemView solarSystem3D = new SolarSystemView(planetsData, sunModel, this::showPlanetDetail);
	        
	        // Khởi tạo thanh Sidebar bên phải
	        SidebarUI sidebar = new SidebarUI(planetsData, this::showPlanetDetail);

	        // RÁP VÀO BỐ CỤC CHÍNH (BorderPane)
	        BorderPane mainLayout = new BorderPane();
	        mainLayout.setCenter(solarSystem3D);
	        mainLayout.setRight(sidebar);

	        // HIỂN THỊ CỬA SỔ
	        Scene scene = new Scene(mainLayout, 1250, 700);
	        stage.setTitle("Mô phỏng Hệ Mặt Trời 3D");
	        stage.setScene(scene);
	        stage.show();
	    }
    
	    private void showPlanetDetail(Planet data) {
	        Stage detailStage = new Stage();
	        detailStage.setTitle("Chi tiết hành tinh: " + data.getName());

	        PlanetDAO dao = new PlanetDAO();
	        List<Moon> moons = dao.getMoonsByPlanet(data.getName());
	        List<ArtificialSatellite> satellites = dao.getArtificialSatellites(data.getName());

	        // Khởi tạo Khung cảnh 3D
	        PlanetDetailView detailView3D = new PlanetDetailView(data, moons, satellites);

	        // Khởi tạo Sidebar 2D
	        DetailSidebarUI detailSidebar = new DetailSidebarUI(data, newSat -> {
	            detailView3D.addArtificialSatellite(newSat);
	        });

	        // Liên kết sự kiện Di chuột: Từ 3D đẩy dữ liệu tọa độ sang Sidebar
	        detailView3D.setOnCoordinatesChanged(
	            (lat, lon) -> detailSidebar.updateCoordinates(lat, lon), // Khi chuột ở trong
	            () -> detailSidebar.clearCoordinates()                  // Khi chuột ra ngoài
	        );
	        
	        InfoSidebarUI infoSidebar = new InfoSidebarUI(data);

	        // Ráp sideBar info, 3D và 2D vào Layout chính 
	        BorderPane detailLayout = new BorderPane();
	        detailLayout.setStyle("-fx-background-color: black;");
	        
	        detailLayout.setCenter(detailView3D);   // Không gian 3D ở giữa
	        detailLayout.setRight(detailSidebar);    // Thanh điều khiển ở phải
	        detailLayout.setLeft(infoSidebar);      // Thanh thông tin ở trái (MỚI)

	        // Tạo Scene duy nhất
	        Scene detailScene = new Scene(detailLayout, 1150, 650);

	        // Gán sự kiện phím bấm S vào SCENE
	        detailScene.setOnKeyPressed(event -> {
	            if (event.getCode() == javafx.scene.input.KeyCode.S) {
	                detailView3D.togglePause();
	            }
	        });

	        // Thiết lập focus để SubScene sẵn sàng nhận lệnh
	        detailView3D.setFocusTraversable(true);
	        
	        // Hiển thị cửa sổ
	        detailStage.setScene(detailScene);
	        
	        // Tắt Timer khi đóng cửa sổ để tránh tốn tài nguyên
	        detailStage.setOnCloseRequest(e -> detailView3D.stopAnimation());
	        
	        detailStage.show();
	    }
	
	    public static void main(String[] args) {
	        launch(args);
	    }
}