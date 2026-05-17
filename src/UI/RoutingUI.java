package UI;

import Models.ArtificialSatellite;
import Models.Planet;
import Services.RoutingService;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.List;

public class RoutingUI {

    public static void display(Planet planet, List<ArtificialSatellite> satellites) {
        Stage window = new Stage();
        window.setTitle("Định tuyến Laser ISL - " + planet.getName());

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10); grid.setVgap(10);

        // Điểm A: Vĩ độ
        grid.add(new Label("Điểm A (Vĩ độ):"), 0, 0);
        TextField txtLatA = new TextField("0"); txtLatA.setPrefWidth(80);
        ComboBox<String> cbLatA = new ComboBox<>(); cbLatA.getItems().addAll("N (Bắc)", "S (Nam)"); cbLatA.getSelectionModel().selectFirst();
        grid.add(new HBox(5, txtLatA, cbLatA), 1, 0);

        // Điểm A: Kinh độ
        grid.add(new Label("Điểm A (Kinh độ):"), 0, 1);
        TextField txtLonA = new TextField("90"); txtLonA.setPrefWidth(80);
        ComboBox<String> cbLonA = new ComboBox<>(); cbLonA.getItems().addAll("E (Đông)", "W (Tây)"); cbLonA.getSelectionModel().select(1); // Chọn sẵn Tây (W)
        grid.add(new HBox(5, txtLonA, cbLonA), 1, 1);

        // Điểm B: Vĩ độ
        grid.add(new Label("Điểm B (Vĩ độ):"), 0, 2);
        TextField txtLatB = new TextField("0"); txtLatB.setPrefWidth(80);
        ComboBox<String> cbLatB = new ComboBox<>(); cbLatB.getItems().addAll("N (Bắc)", "S (Nam)"); cbLatB.getSelectionModel().selectFirst();
        grid.add(new HBox(5, txtLatB, cbLatB), 1, 2);

        // Điểm B: Kinh độ
        grid.add(new Label("Điểm B (Kinh độ):"), 0, 3);
        TextField txtLonB = new TextField("90"); txtLonB.setPrefWidth(80);
        ComboBox<String> cbLonB = new ComboBox<>(); cbLonB.getItems().addAll("E (Đông)", "W (Tây)"); cbLonB.getSelectionModel().selectFirst(); // Chọn sẵn Đông (E)
        grid.add(new HBox(5, txtLonB, cbLonB), 1, 3);

        grid.add(new Label("Bán kính phủ sóng:"), 0, 4);
        TextField txtCoverage = new TextField("80"); grid.add(txtCoverage, 1, 4);

        Button btnCalc = new Button("Tìm đường ISL");
        btnCalc.setStyle("-fx-background-color: #f1c40f; -fx-font-weight: bold;");
        grid.add(btnCalc, 1, 5);
        
        // Khai báo một Label để hiện đồng hồ chạy
        Label lblClock = new Label("Thời gian: 0.0s");
        lblClock.setStyle("-fx-text-fill: #e67e22; -fx-font-weight: bold; -fx-font-size: 14px;");
        grid.add(lblClock, 1, 6);

        // Biến lưu trữ Timer để có thể dừng lại
        final AnimationTimer[] activeTimer = new AnimationTimer[1];

        TextArea txtResult = new TextArea();
        txtResult.setEditable(false);
        txtResult.setPrefRowCount(8);	

        btnCalc.setOnAction(e -> {
            try {
            	if (satellites.size() < 1) throw new Exception("Không có vệ tinh nào để định tuyến!");
            	
            	// 1. LẤY SỐ LIỆU VÀ KẾT HỢP VỚI HƯỚNG DROPDOWN
            	double tempLatA = Double.parseDouble(txtLatA.getText());
            	if (cbLatA.getValue().equals("S (Nam)")) tempLatA = -tempLatA;

            	double tempLonA = Double.parseDouble(txtLonA.getText());
            	if (cbLonA.getValue().equals("W (Tây)")) tempLonA = -tempLonA;

            	double tempLatB = Double.parseDouble(txtLatB.getText());
            	if (cbLatB.getValue().equals("S (Nam)")) tempLatB = -tempLatB;

            	double tempLonB = Double.parseDouble(txtLonB.getText());
            	if (cbLonB.getValue().equals("W (Tây)")) tempLonB = -tempLonB;

            	final double latA = tempLatA;
            	final double lonA = tempLonA;
            	final double latB = tempLatB;
            	final double lonB = tempLonB;

                double cov = Double.parseDouble(txtCoverage.getText());

                txtResult.setText("BẮT ĐẦU ĐỊNH TUYẾN THỜI GIAN THỰC...\n========================\n");
                btnCalc.setDisable(true);
                
                if (activeTimer[0] != null) activeTimer[0].stop();

                RoutingService service = new RoutingService();
                
                // 2. KHỞI TẠO ĐỒNG HỒ THỰC TẾ
                activeTimer[0] = new AnimationTimer() {
                    long startTime = 0;

                    @Override
                    public void handle(long now) {
                        if (startTime == 0) startTime = now;
                        
                        // Thời gian trôi qua thực tế trên màn hình (đơn vị: Giây)
                        double elapsedSeconds = (now - startTime) / 1_000_000_000.0;
                        
                        // Cập nhật đồng hồ UI
                        lblClock.setText(String.format("Thời gian: %.1fs", elapsedSeconds));
                        
                        // KIỂM TRA TIME OUT 
                        if (elapsedSeconds > 20.0) {
                            txtResult.appendText("\n❌ THẤT BẠI: Hết thời gian chờ (Time out)!\n");
                            txtResult.appendText("=====================================\n");
                            txtResult.appendText("⚠️ Sau 20s vẫn không thể thiết lập mạng lưới ISL.\n");
                            txtResult.appendText("Gợi ý: Hãy phóng thêm vệ tinh hoặc tăng bán kính phủ sóng.");
                            
                            txtResult.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;"); // Chữ đỏ báo lỗi
                            
                            this.stop();
                            btnCalc.setDisable(false);
                            return; 
                        }

                        // Hỏi Service xem tình hình thế nào rồi
                        RoutingService.LiveStatus status = service.checkRealtimeRouting(planet, satellites, latA, lonA, latB, lonB, cov, elapsedSeconds);

                        // Nếu vừa upload thành công (mới xảy ra)
                        if (status.statusCode == 1) {
                            txtResult.appendText("🕒 [" + String.format("%.1f", elapsedSeconds) + "s] 📡 Trạm A đã đẩy dữ liệu lên: " + status.satA + "\n");
                            txtResult.appendText("    -> Đang chờ mạng Laser ISL đến trạm B...\n");
                        } 
                        // Nếu hoàn thành kết nối tới B
                        else if (status.statusCode == 3) {
                            txtResult.appendText("\n✅ KẾT NỐI THÀNH CÔNG TẠI B!\n");
                            txtResult.appendText("🕒 [" + String.format("%.1f", elapsedSeconds) + "s] 📥 Tải xuống bởi: " + status.satB + "\n");
                            txtResult.appendText("🛰️ Đường truyền Laser: " + String.join(" ➔ ", status.path) + "\n");
                            
                            this.stop();
                            btnCalc.setDisable(false); 
                        }
                        
                    }
                };
                activeTimer[0].start(); // Bấm đồng hồ chạy
                
            } catch (Exception ex) {
            	txtResult.setText("Lỗi: " + ex.getMessage());
                txtResult.setStyle("-fx-text-fill: red;");
            }
        });
        
        window.setOnCloseRequest(e -> {
            if (activeTimer[0] != null) activeTimer[0].stop();
        });

        VBox layout = new VBox(10);
        layout.setPadding(new Insets(10));
        layout.getChildren().addAll(grid, txtResult);

        window.setScene(new Scene(layout, 400, 450));
        window.show();
    }
}