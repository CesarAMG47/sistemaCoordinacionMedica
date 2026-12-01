/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMain.java to edit this template
 */
package sistemacoordinacionmedica;

import java.io.IOException;
import javafx.application.Application;
import static javafx.application.Application.launch;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 *
 * @author zerol
 */
public class SistemaCoordinacionMedica extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        try {
            Parent view = FXMLLoader.load(getClass().getResource("ui/FXMLLogin.fxml"));
            Scene scene = new Scene(view);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Iniciar sesión");
            primaryStage.show();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
    
}
