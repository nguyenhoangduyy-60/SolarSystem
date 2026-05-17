package UI;

import Models.Planet;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class InfoSidebarUI extends VBox {

    public InfoSidebarUI(Planet planet) {
        // Cấu hình thanh Sidebar
        this.setSpacing(15);
        this.setPadding(new Insets(30, 20, 30, 20));
        this.setPrefWidth(280);
        this.setStyle("-fx-background-color: #0b132b; -fx-border-color: #1c2541; -fx-border-width: 0 1 0 0;");

        Label lblName = new Label(planet.getName().toUpperCase());
        lblName.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        lblName.setTextFill(Color.web("#f1c40f"));

        Separator sep = new Separator();
        sep.setPadding(new Insets(0, 0, 10, 0));

        // Hiển thị thông số
        VBox infoContainer = new VBox(12);
        infoContainer.getChildren().addAll(
            createRow("Bán kính:", String.format("%.0f km", planet.getRadius() * 100)),
            createRow("Trọng lực:", String.format("%.2f m/s²", planet.getGravity() / 10000.0)),
            createRow("Quỹ đạo:", String.format("%.2f AU", planet.getDistanceToSun() / 300.0)),
            createRow("Tự quay:", String.format("%.1f h", planet.getRotationSpeed() * 10)),
            createRow("Độ nghiêng:", String.format("%.2f°", planet.getAxialTilt()))
        );

        this.getChildren().addAll(lblName, sep, infoContainer);
    }

    // Hàm phụ để tạo mỗi dòng thông tin (Icon/Tên : Giá trị)
    private VBox createRow(String title, String value) {
        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 13px;");
        
        Label lblValue = new Label(value);
        lblValue.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        
        VBox row = new VBox(2);
        row.getChildren().addAll(lblTitle, lblValue);
        return row;
    }
}