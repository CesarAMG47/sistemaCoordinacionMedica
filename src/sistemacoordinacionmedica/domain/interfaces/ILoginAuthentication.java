/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package sistemacoordinacionmedica.domain.interfaces;

import sistemacoordinacionmedica.domain.pojo.User;

/**
 *
 * @author zerol
 */
public interface ILoginAuthentication {
    
    public int verificarCredenciales(String noPersonal, String contrasena) throws RuntimeException;
    // Criterio: Si no existe, regresará 0, si existe, regresará un idColaborador mayor a 0
    
    public ColaboradorEstatus verificarEstatusColaborador(int idColaborador) throws RuntimeException;
    
    public User ObtainUserInfo(int idColaborador) throws RuntimeException;
    
}
