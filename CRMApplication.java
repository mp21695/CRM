package com.crm;

import com.crm.util.HibernateUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class CRMApplication extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        try {
            // Load the main FXML file
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            Parent root = loader.load();
            
            // Create scene
            Scene scene = new Scene(root, 1200, 800);
            
            // Add CSS stylesheet
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            
            // Configure stage
            primaryStage.setTitle("Mini CRM System");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(700);
            primaryStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error loading application: " + e.getMessage());
        }
    }
    
    @Override
    public void stop() {
        // Cleanup resources when application closes
        HibernateUtil.shutdown();
        System.out.println("Application closed successfully");
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}