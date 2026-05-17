package UI;

import Models.Planet;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import java.util.List;
import java.util.function.Consumer;

public class SidebarUI extends VBox {

    public SidebarUI(List<Planet> planetsData, Consumer<Planet> onPlanetSelected) {
        
        this.setSpacing(20);
        this.setPadding(new Insets(20));
        this.setPrefWidth(250);
        this.setStyle("-fx-background-color: #1e272e;");
        this.setAlignment(Pos.TOP_CENTER);

        Label titleLabel = new Label("Chương trình\nQuan sát Hệ Mặt Trời");
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-text-alignment: center;");
        titleLabel.setWrapText(true);

        // Dropdown (ComboBox)
        ComboBox<String> planetComboBox = new ComboBox<>();
        planetComboBox.setPromptText("-- Chọn hành tinh --");
        planetComboBox.setPrefWidth(200);

        // Nạp dữ liệu vào Dropdown
        for (Planet p : planetsData) {
            planetComboBox.getItems().add(p.getName());
        }

        // Nút bấm
        Button btnViewDetail = new Button("Xem chi tiết");
        btnViewDetail.setStyle("-fx-background-color: #0984e3; -fx-text-fill: white; -fx-font-weight: bold;");
        btnViewDetail.setPrefWidth(200);

        // Xử lý sự kiện bấm nút
        btnViewDetail.setOnAction(e -> {
            String selectedName = planetComboBox.getValue();
            if (selectedName != null) {
                for (Planet p : planetsData) {
                    if (p.getName().equals(selectedName)) {
                        // GỌI NGƯỢC LẠI HÀM ĐƯỢC TRUYỀN VÀO TỪ HOMESOLAR
                        onPlanetSelected.accept(p);
                        break;
                    }
                }
            }
        });

        // Thêm tất cả vào giao diện của Sidebar này
        this.getChildren().addAll(titleLabel, planetComboBox, btnViewDetail);
    }
}
