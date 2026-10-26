package knowledgelms;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import knowledgelms.util.DBConnection;

/**
 * JavaFX entry point for KnowledgeLMS_2.0 Desktop Application.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        try {
            DBConnection.getConnection();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database Error");
            alert.setHeaderText("Cannot connect to database");
            alert.setContentText(e.getMessage() + "\n\nCheck DBConnection.java — update USER / PASSWORD / URL.");
            alert.showAndWait();
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/knowledgelms/view/LoginView.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 480, 520);
        scene.getStylesheets().add(getClass().getResource("/knowledgelms/view/style.css").toExternalForm());

        primaryStage.setTitle("KnowledgeLMS 2.0 — Library Management System");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    @Override
    public void stop() throws Exception {
        DBConnection.closeConnection();
        super.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
