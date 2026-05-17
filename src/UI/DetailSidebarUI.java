package UI;

import DAO.PlanetDAO;
import Models.ArtificialSatellite;
import Models.Planet;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;
import java.util.function.Consumer;

public class DetailSidebarUI extends VBox {
	private Label lblCoords;

    // Consumer này dùng để gửi vệ tinh mới vừa tạo về cho màn hình 3D vẽ ra
	public DetailSidebarUI(Planet currentPlanet, Consumer<ArtificialSatellite> onSatelliteAdded) {
        this.setSpacing(20);
        this.setPadding(new Insets(20));
        this.setPrefWidth(250);
        this.setStyle("-fx-background-color: #2f3640;"); // Màu xám đen
        this.setAlignment(Pos.TOP_CENTER);

        Label lblTitle = new Label("Thông tin: " + currentPlanet.getName());
        lblTitle.setStyle("-fx-text-fill: #f5f6fa; -fx-font-size: 20px; -fx-font-weight: bold;");

        // Tạo nút Phóng vệ tinh
        Button btnAddSat = new Button("+ Phóng vệ tinh mới");
        btnAddSat.setStyle("-fx-background-color: #e84118; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAddSat.setPrefWidth(200);
        btnAddSat.setOnAction(e -> openAddSatelliteForm(currentPlanet, onSatelliteAdded));
        
        // Tạo nút Định tuyến
        Button btnRoute = new Button("Định tuyến Vệ Tinh (ISL)");
        btnRoute.setStyle("-fx-background-color: #9c88ff; -fx-text-fill: white; -fx-font-weight: bold;");
        btnRoute.setPrefWidth(200);
        btnRoute.setOnAction(e -> {
            DAO.PlanetDAO dao = new DAO.PlanetDAO();
            List<ArtificialSatellite> currentSats = dao.getArtificialSatellites(currentPlanet.getName());
            RoutingUI.display(currentPlanet, currentSats);
        });

        // Tạo khoảng trống đẩy nội dung xuống đáy (Spacer)
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Tạo Box hiển thị kinh do, vi do
        VBox coordBox = new VBox(5);
        coordBox.setStyle("-fx-background-color: #1e272e; -fx-padding: 10; -fx-background-radius: 5; -fx-border-color: #7f8fa6; -fx-border-radius: 5;");
        coordBox.setAlignment(Pos.CENTER_LEFT);

        Label lblCoordTitle = new Label("Tọa độ trỏ chuột:");
        lblCoordTitle.setStyle("-fx-text-fill: #7f8fa6; -fx-font-size: 12px;");
        
        lblCoords = new Label("Vĩ độ: --\nKinh độ: --");
        lblCoords.setStyle("-fx-text-fill: #4cd137; -fx-font-size: 14px; -fx-font-weight: bold;");

        coordBox.getChildren().addAll(lblCoordTitle, lblCoords);

        this.getChildren().addAll(lblTitle, btnAddSat, btnRoute, spacer, coordBox);
    }
    
    public void updateCoordinates(double lat, double lon) {
        String latStr = String.format("%.2f° %s", Math.abs(lat), lat >= 0 ? "N" : "S");
        String lonStr = String.format("%.2f° %s", Math.abs(lon), lon >= 0 ? "E" : "W");
        lblCoords.setText("Vĩ độ: " + latStr + "\nKinh độ: " + lonStr);
    }

    public void clearCoordinates() {
        lblCoords.setText("Vĩ độ: --\nKinh độ: --");
    }
    
    

    private void openAddSatelliteForm(Planet planet, Consumer<ArtificialSatellite> callback) {
        Stage formStage = new Stage();
        formStage.setTitle("Phóng vệ tinh nhân tạo lên " + planet.getName());

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(15);
        grid.setHgap(10);
        grid.setStyle("-fx-background-color: #f5f6fa;");

        // 1. Tên vệ tinh
        TextField txtName = new TextField();
        txtName.setPromptText("VD: ISS, Hubble...");
        grid.add(new Label("Tên vệ tinh:"), 0, 0);
        grid.add(txtName, 1, 0);

        // 2. Độ cao
        TextField txtAltitude = new TextField();
        txtAltitude.setPromptText("Đơn vị km (VD: 20)");
        grid.add(new Label("Độ cao:"), 0, 1);
        grid.add(txtAltitude, 1, 1);

        // 3. Vĩ độ (Cùng Dropdown N/S)
        TextField txtLatitude = new TextField("0");
        txtLatitude.setPrefWidth(80);
        ComboBox<String> cbLat = new ComboBox<>();
        cbLat.getItems().addAll("N (Bắc)", "S (Nam)");
        cbLat.getSelectionModel().selectFirst();
        javafx.scene.layout.HBox hbLat = new javafx.scene.layout.HBox(5, txtLatitude, cbLat);
        grid.add(new Label("Vĩ độ (0-90):"), 0, 2);
        grid.add(hbLat, 1, 2);

        // 4. Kinh độ (Cùng Dropdown E/W)
        TextField txtLongitude = new TextField("0");
        txtLongitude.setPrefWidth(80);
        ComboBox<String> cbLon = new ComboBox<>();
        cbLon.getItems().addAll("E (Đông)", "W (Tây)");
        cbLon.getSelectionModel().selectFirst();
        javafx.scene.layout.HBox hbLon = new javafx.scene.layout.HBox(5, txtLongitude, cbLon);
        grid.add(new Label("Kinh độ (0-180):"), 0, 3);
        grid.add(hbLon, 1, 3);

        // Nút bấm
        Button btnSubmit = new Button("Xác nhận phóng!");
        btnSubmit.setStyle("-fx-background-color: #4cd137; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        grid.add(btnSubmit, 1, 4);

        btnSubmit.setOnAction(e -> {
            try {
                String name = txtName.getText().trim();
                if (name.isEmpty()) throw new Exception("Tên vệ tinh không được để trống!");

                double alt = Double.parseDouble(txtAltitude.getText());
                if (alt <= 0) throw new Exception("Độ cao phải lớn hơn 0!");

                // Xử lý Vĩ độ âm/dương
                double lat = Double.parseDouble(txtLatitude.getText());
                if (lat < 0 || lat > 90) throw new Exception("Vĩ độ nhập vào phải từ 0 đến 90!");
                if (cbLat.getValue().contains("S")) lat = -lat; // Nếu chọn Nam thì đổi sang âm

                // Xử lý Kinh độ âm/dương
                double lon = Double.parseDouble(txtLongitude.getText());
                if (lon < 0 || lon > 180) throw new Exception("Kinh độ nhập vào phải từ 0 đến 180!");
                if (cbLon.getValue().contains("W")) lon = -lon; // Nếu chọn Tây thì đổi sang âm

                // Tạo đối tượng và lưu
                ArtificialSatellite newSat = new ArtificialSatellite(name, lon, lat, alt, planet.getName());
                PlanetDAO dao = new PlanetDAO();
                
                if (dao.addArtificialSatellite(newSat)) {
                    callback.accept(newSat); // Vẽ lên 3D ngay lập tức
                    formStage.close();
                } else {
                    throw new Exception("Lỗi: Tên vệ tinh đã tồn tại trong hệ thống.");
                }

            } catch (NumberFormatException ex) {
                showAlert("Lỗi nhập liệu", "Vui lòng chỉ nhập chữ số vào các ô thông số!");
            } catch (Exception ex) {
                showAlert("Thông báo", ex.getMessage());
            }
        });

        formStage.setScene(new Scene(grid, 450, 300));
        formStage.show();
    }

    // Hàm hiển thị hộp thoại báo lỗi
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}