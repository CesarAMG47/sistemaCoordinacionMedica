/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemacoordinacionmedica.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.util.Duration;
import sistemacoordinacionmedica.SistemaCoordinacionMedica;
import sistemacoordinacionmedica.domain.LoginAuthentication;
import sistemacoordinacionmedica.domain.pojo.Authentication;
import sistemacoordinacionmedica.domain.pojo.User;
import sistemacoordinacionmedica.model.dao.AuthenticationDAO;
import sistemacoordinacionmedica.utils.Utils;

/**
 * FXML Controller class
 *
 * @author zerol
 */
public class FXMLLoginController implements Initializable {

    private final int STUDENT_ROLE_ID = 1;
    private final int STAFF_ROLE_ID = 2;
    private final int DOCTOR_ROLE_ID = 3;
    
    
    @FXML
    private ImageView imgLoop1;
    @FXML
    private ImageView imgLoop2;
    @FXML
    private TextField txtUserCode;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private Label lblUserCodeError;
    @FXML
    private Label lblPasswordError;
    @FXML
    private Button btnLogin;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        imgLoop1.setOpacity(0.0);
        imgLoop2.setOpacity(1.0);
        
        Duration durationTransitionImage = Duration.seconds(10);
        Duration durationPauseTime = Duration.seconds(3);
        
        FadeTransition imageOneAppear = new FadeTransition(
                durationTransitionImage, imgLoop1);
        imageOneAppear.setFromValue(0.0);
        imageOneAppear.setToValue(1.0);
        
        FadeTransition hideImageTwo = new FadeTransition(
                durationTransitionImage, imgLoop2);
        hideImageTwo.setFromValue(1.0);
        hideImageTwo.setToValue(0.0);
        
        FadeTransition hideImageOne = new FadeTransition(
                durationTransitionImage, imgLoop1);
        hideImageOne.setFromValue(1.0);
        hideImageOne.setToValue(0.0);
        
        FadeTransition imageTwoAppear = new FadeTransition(
                durationTransitionImage, imgLoop2);
        imageTwoAppear.setFromValue(0.0);
        imageTwoAppear.setToValue(1.0);
        
        PauseTransition pauseImage1ToVisible = new PauseTransition(durationPauseTime);
        PauseTransition pauseImage2ToVisible = new PauseTransition(durationPauseTime);
        
        SequentialTransition infiniteLoop = new SequentialTransition(
            pauseImage2ToVisible,
            
            new javafx.animation.ParallelTransition(imageOneAppear, hideImageTwo), pauseImage1ToVisible,
            
            new javafx.animation.ParallelTransition(hideImageOne, imageTwoAppear)
        );
        
        infiniteLoop.setCycleCount(Animation.INDEFINITE);
        infiniteLoop.play();
        
    }    

    @FXML
    private void handleBtnLogin(ActionEvent event) {
        String userCode = txtUserCode.getText();
        String password = txtPassword.getText();
        if(areFieldsValid()){
            validateCredentials(userCode, password);
        }
    }
    
    private void validateCredentials(String userCode, String password){
        LoginAuthentication loginAuthentication = 
                new LoginAuthentication(new AuthenticationDAO());
        try{
            Authentication response = 
                loginAuthentication.verifyCredentials(userCode, password);
            if(response.isIsCredentialsValid() && response.isIsActive() && !response.isPasswordExpired()){
                Utils.showSimpleAlert("Credenciales correctas", 
                        response.getMessage(), Alert.AlertType.INFORMATION);
                if(response.getUserToVerify().getRoleId() == STUDENT_ROLE_ID){
                    goToMainMenuStudent(response.getUserToVerify());
                }
                if(response.getUserToVerify().getRoleId() == STAFF_ROLE_ID){
                    goToMainMenuAdministrativeStaff(response.getUserToVerify());
                }
            }else{
                Utils.showSimpleAlert("Lo sentimos.", 
                        response.getMessage(), Alert.AlertType.WARNING);
                // TODO: Si el flujo lleva a cambiar contraseña, ir a la ventana cambiar contraseña
                /*
                if(response.isPasswordExpired()){
                    
                }
                */
            }
        }catch(RuntimeException ex){
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.ERROR);
        }
        
    }
    
    private boolean areFieldsValid(){
        boolean esValido = true;
        lblUserCodeError.setText("");
        lblPasswordError.setText("");
        if(txtUserCode.getText().isEmpty()){
            lblUserCodeError.setText("El número de personal es obligatorio");
            esValido = false;
        }
        if(txtPassword.getText().isEmpty()){
            lblPasswordError.setText("La contrasena es obligatoria");
            esValido = false;
        }
        return esValido;
    }
    
    private void goToMainMenuAdministrativeStaff(User user){
        try {
            Stage stage = (Stage) txtUserCode.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.getResource("ui/FXMLMainMenu.fxml"));
            Parent view = loader.load();
            FXMLMainMenuController controller = loader.getController();
            controller.initializeInfo(user);
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Coordinacion Medica - " + user.getRole());
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
        
    }
    
    private void goToMainMenuStudent(User user){
        try {
            Stage stage = (Stage) txtUserCode.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SistemaCoordinacionMedica.class.getResource("ui/FXMLMainStudent.fxml"));
            Parent view = loader.load();
            FXMLMainStudentController controller = loader.getController();
            //controller.initializeInfo(user);
            
            Scene escena = new Scene(view);
            stage.setScene(escena);
            stage.setTitle("Coordinacion Medica - " + user.getRole());
            stage.show();
        } catch (IOException ex) {
            Utils.showSimpleAlert("Error", 
                    ex.getMessage(), Alert.AlertType.WARNING);
        }
        
    }
    
    
}
