/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain.pojo;

/**
 *
 * @author zerol
 */
public class MethodResult {
    
    private boolean error;
    private String message;

    public MethodResult() {
    }

    public MethodResult(boolean error, String mensaje) {
        this.error = error;
        this.message = mensaje;
    }

    public boolean isError() {
        return error;
    }

    public void setError(boolean error) {
        this.error = error;
    }

    public String getMensaje() {
        return message;
    }

    public void setMensaje(String mensaje) {
        this.message = mensaje;
    }
    
}
