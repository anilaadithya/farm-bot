package com.example.farmbot;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Main Application Class
public class FarmBot extends Application {

    private TableView<Crop> cropTable = new TableView<>();
    private final ObservableList<Crop> cropData = FXCollections.observableArrayList();
    private final DatabaseManager dbManager = new DatabaseManager();

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("AI Farm Bot Dashboard");

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // --- Header ---
        VBox header = createHeader();
        root.setTop(header);

        // --- Crop Table ---
        setupCropTable();
        root.setCenter(cropTable);

        // --- Bottom Control Panel ---
        GridPane controlPanel = createControlPanel();
        root.setBottom(controlPanel);

        // Load data from DB
        loadCropData();

        Scene scene = new Scene(root, 800, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createHeader() {
        VBox headerBox = new VBox();
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setSpacing(10);
        headerBox.setPadding(new Insets(10));

        Text title = new Text("Farm Management System");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setFill(Color.DARKSLATEBLUE);

        Text subtitle = new Text("Monitor and manage your crops efficiently.");
        subtitle.setFont(Font.font("Arial", 14));

        headerBox.getChildren().addAll(title, subtitle);
        return headerBox;
    }

    private void setupCropTable() {
        TableColumn<Crop, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Crop, String> nameCol = new TableColumn<>("Crop Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(150);

        TableColumn<Crop, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);

        TableColumn<Crop, LocalDate> plantingDateCol = new TableColumn<>("Planting Date");
        plantingDateCol.setCellValueFactory(new PropertyValueFactory<>("plantingDate"));
        plantingDateCol.setPrefWidth(120);

        TableColumn<Crop, LocalDate> harvestDateCol = new TableColumn<>("Est. Harvest Date");
        harvestDateCol.setCellValueFactory(new PropertyValueFactory<>("expectedHarvestDate"));
        harvestDateCol.setPrefWidth(120);

        TableColumn<Crop, String> notesCol = new TableColumn<>("Notes");
        notesCol.setCellValueFactory(new PropertyValueFactory<>("notes"));
        notesCol.setPrefWidth(250);

        cropTable.getColumns().addAll(idCol, nameCol, statusCol, plantingDateCol, harvestDateCol, notesCol);
        cropTable.setItems(cropData);
    }

    private GridPane createControlPanel() {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(15, 10, 10, 10));
        grid.setVgap(10);
        grid.setHgap(10);

        // Form fields
        TextField nameField = new TextField();
        nameField.setPromptText("Crop Name");

        ComboBox<String> statusComboBox = new ComboBox<>();
        statusComboBox.getItems().addAll("Seeding", "Planted", "Growing", "Harvested", "Fallow");
        statusComboBox.setPromptText("Status");

        DatePicker plantingDatePicker = new DatePicker();
        plantingDatePicker.setPromptText("Planting Date");

        DatePicker harvestDatePicker = new DatePicker();
        harvestDatePicker.setPromptText("Harvest Date");

        TextField notesField = new TextField();
        notesField.setPromptText("Notes");

        // Buttons
        Button addButton = new Button("Add Crop");
        addButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");

        Button refreshButton = new Button("Refresh Data");
        refreshButton.setStyle("-fx-background-color: #008CBA; -fx-text-fill: white; -fx-font-weight: bold;");

        // Add crop action
        addButton.setOnAction(e -> {
            String name = nameField.getText();
            String status = statusComboBox.getValue();
            LocalDate plantingDate = plantingDatePicker.getValue();
            LocalDate harvestDate = harvestDatePicker.getValue();
            String notes = notesField.getText();

            if (name.isEmpty() || status == null) {
                showAlert("Validation Error", "Crop Name and Status are required.");
                return;
            }

            Crop newCrop = new Crop(0, name, status, plantingDate, harvestDate, notes);
            if (dbManager.addCrop(newCrop)) {
                loadCropData(); // Refresh table
                // Clear fields
                nameField.clear();
                statusComboBox.getSelectionModel().clearSelection();
                plantingDatePicker.setValue(null);
                harvestDatePicker.setValue(null);
                notesField.clear();
            } else {
                showAlert("Database Error", "Failed to add crop to the database.");
            }
        });

        // Refresh action
        refreshButton.setOnAction(e -> loadCropData());

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Status:"), 2, 0);
        grid.add(statusComboBox, 3, 0);
        grid.add(new Label("Notes:"), 4, 0);
        grid.add(notesField, 5, 0);

        grid.add(new Label("Planting Date:"), 0, 1);
        grid.add(plantingDatePicker, 1, 1);
        grid.add(new Label("Harvest Date:"), 2, 1);
        grid.add(harvestDatePicker, 3, 1);

        HBox buttonBox = new HBox(10, addButton, refreshButton);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        grid.add(buttonBox, 5, 1);
        GridPane.setColumnSpan(notesField, 1);
        GridPane.setHgrow(notesField, Priority.ALWAYS);

        return grid;
    }

    private void loadCropData() {
        List<Crop> crops = dbManager.getAllCrops();
        cropData.setAll(crops);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}


// --- DATABASE MANAGER CLASS ---
// Handles all communication with the MySQL database.
class DatabaseManager {
    // !!! IMPORTANT: Update these values with your MySQL credentials !!!
    private static final String DB_URL = "jdbc:mysql://localhost:3306/farm_bot_db";
    private static final String USER = "root"; // e.g., "root"
    private static final String PASS = "aviocl11"; // e.g., "password"

    public Connection getConnection() {
        try {
            return DriverManager.getConnection(DB_URL, USER, PASS);
        } catch (SQLException e) {
            System.err.println("Failed to connect to the database. Check credentials and server status.");
            e.printStackTrace();
            return null;
        }
    }

    public List<Crop> getAllCrops() {
        List<Crop> crops = new ArrayList<>();
        String sql = "SELECT * FROM crops ORDER BY planting_date DESC";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String status = rs.getString("status");
                Date plantingDateSQL = rs.getDate("planting_date");
                Date harvestDateSQL = rs.getDate("expected_harvest_date");
                String notes = rs.getString("notes");

                LocalDate plantingDate = (plantingDateSQL != null) ? plantingDateSQL.toLocalDate() : null;
                LocalDate harvestDate = (harvestDateSQL != null) ? harvestDateSQL.toLocalDate() : null;

                crops.add(new Crop(id, name, status, plantingDate, harvestDate, notes));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return crops;
    }

    public boolean addCrop(Crop crop) {
        String sql = "INSERT INTO crops(name, status, planting_date, expected_harvest_date, notes) VALUES(?, ?, ?, ?, ?)";
        try(Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, crop.getName());
            pstmt.setString(2, crop.getStatus());

            if (crop.getPlantingDate() != null) {
                pstmt.setDate(3, Date.valueOf(crop.getPlantingDate()));
            } else {
                pstmt.setNull(3, Types.DATE);
            }

            if (crop.getExpectedHarvestDate() != null) {
                pstmt.setDate(4, Date.valueOf(crop.getExpectedHarvestDate()));
            } else {
                pstmt.setNull(4, Types.DATE);
            }

            pstmt.setString(5, crop.getNotes());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}


// --- CROP DATA MODEL CLASS ---
// Represents a single crop record. This is a Plain Old Java Object (POJO).
class Crop {
    private int id;
    private String name;
    private String status;
    private LocalDate plantingDate;
    private LocalDate expectedHarvestDate;
    private String notes;

    public Crop(int id, String name, String status, LocalDate plantingDate, LocalDate expectedHarvestDate, String notes) {
        this.id = id;
        this.name = name;
        this.status = status;
        this.plantingDate = plantingDate;
        this.expectedHarvestDate = expectedHarvestDate;
        this.notes = notes;
    }

    // Getters and Setters (needed by JavaFX PropertyValueFactory)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getPlantingDate() { return plantingDate; }
    public void setPlantingDate(LocalDate plantingDate) { this.plantingDate = plantingDate; }

    public LocalDate getExpectedHarvestDate() { return expectedHarvestDate; }
    public void setExpectedHarvestDate(LocalDate expectedHarvestDate) { this.expectedHarvestDate = expectedHarvestDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
