module com.example.farmbot {
    // We need these JavaFX modules to build the UI
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics; // Required for the launcher

    // We need this for database connections
    requires java.sql;

    // This is the updated crucial line:
    // It "opens" our package to all the necessary JavaFX modules.
    // - javafx.base is for the TableView's data properties.
    // - javafx.graphics is for the main application launcher.
    // - javafx.fxml is good practice for future UI files.
    opens com.example.farmbot to javafx.base, javafx.graphics, javafx.fxml;
}

