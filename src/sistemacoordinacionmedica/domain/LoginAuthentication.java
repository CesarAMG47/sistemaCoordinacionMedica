/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.domain;

import java.time.LocalDate;
import sistemacoordinacionmedica.domain.interfaces.ILoginAuthentication;
import sistemacoordinacionmedica.domain.pojo.Authentication;
import sistemacoordinacionmedica.domain.pojo.User;
import sistemacoordinacionmedica.domain.pojo.UserStatus;
import sistemacoordinacionmedica.utils.IAuditFacade;
import sistemacoordinacionmedica.utils.SystemAudit;
import sistemacoordinacionmedica.utils.Utils;

/**
 *
 * @author zerol
 */
public class LoginAuthentication {
    
    private static final int INVALID_USER_ID = 0;
    private static final int INCORRECT_CREDENTIALS = -1;
    private static final String STATUS_ACTIVE = "Activo";
    private static final String STATUS_SUSPENDED = "Suspendido";
    private static final String STATUS_DEACTIVATED = "Desactivado";
    private static final String ROLE_STUDENT = "Estudiante";
    private static final String ROLE_ADMIN_STAFF = "Personal Administrativo";
    private static final String ROLE_DOCTOR = "Medico";
    private static final int PASSWORD_EXPIRATION_DAYS = 30;

    private final ILoginAuthentication authenticationRepository;
    private final IAuditFacade audit;

    public LoginAuthentication(ILoginAuthentication authenticationRepository) {
        this.authenticationRepository = authenticationRepository;
        this.audit = SystemAudit.getInstance();
    } 

    public Authentication verifyCredentials(String userCode, String password) throws RuntimeException {
         Authentication authenticationResponse = new Authentication();

        // Medida de seguridad, por si se aceptan campos nulos
        if (userCode == null || password == null || userCode.isEmpty() || password.isEmpty()) {
            authenticationResponse.setIsCredentialsValid(false);
            authenticationResponse.setMessage("Los campos no están en el formato solicitado.");
            return authenticationResponse;
        }

        String normalizedCode = userCode.trim();
        String encodedPassword = Utils.encodeToSHA256(password);
        int authenticatedUserId = authenticationRepository.
                verifyCredentials(normalizedCode, encodedPassword);

        // Si el código del usuario o contraseña no coinciden después de verificar credenciales:
        if (authenticatedUserId == INVALID_USER_ID || authenticatedUserId == INCORRECT_CREDENTIALS) {
            authenticationResponse.setIsCredentialsValid(false);
            authenticationResponse.setMessage("Clave o contraseña incorrectas, "
                    + "verifique la información.");
            return authenticationResponse;
        }

    // Verificacion de estado del usuario
        UserStatus userStatus = authenticationRepository.verifyUserStatus(authenticatedUserId);
        if (userStatus == null || userStatus.getStatus() == null) {
            authenticationResponse.setIsCredentialsValid(false);
            authenticationResponse.setMessage("Fallo al momento de verificar su estado en el sistema.");
            return authenticationResponse;
        }
        
        String normalizedStatus = userStatus.getStatus().trim();

        if (STATUS_DEACTIVATED.equalsIgnoreCase(normalizedStatus)) {
            authenticationResponse.setIsCredentialsValid(false);
            authenticationResponse.setIsActive(false);
            authenticationResponse.setMessage("Clave o contraseña incorrectas, "
                    + "verifique la información.");
            return authenticationResponse;
        }

        if (STATUS_SUSPENDED.equalsIgnoreCase(normalizedStatus)) {
            audit.register(authenticatedUserId, EventLogDomain.EVENT_LOGIN_SUCCESS);
            authenticationResponse.setIsCredentialsValid(true);
            authenticationResponse.setIsActive(false);
            authenticationResponse.setMessage("Tu cuenta se encuentra suspendida. "
                    + "Consulta con administración para conocer el motivo.");
            return authenticationResponse;
        }

        // Auxiliar para si el estado regresado es cualquiera que no entre dentro de ninguno establecido
        if (!STATUS_ACTIVE.equalsIgnoreCase(normalizedStatus)) {
            authenticationResponse.setIsCredentialsValid(false);
            authenticationResponse.setIsActive(false);
            authenticationResponse.setMessage("La información obtenida es errónea. "
                    + "Consulte a un administrativo sobre su registro.");
            return authenticationResponse;
        }

    // Si pasó todas las verficaciones, se toma como un usuario válido
        User userInfo = authenticationRepository.obtainUserInfo(authenticatedUserId);
        
        if (userInfo == null) {
            authenticationResponse.setIsCredentialsValid(false);
            authenticationResponse.setMessage("Fallo al intentar identificar su información.");
            return authenticationResponse;
        }

    // Auxiliar para si el rol obtenido del usuario es cualquiera que no esté dentro de los establecidos
        if (!isRoleCodeValid(userInfo, normalizedCode)) {
            authenticationResponse.setIsCredentialsValid(false);
            authenticationResponse.setMessage("La información obtenida es errónea. "
                    + "Consulte a un administrativo sobre su registro.");
            return authenticationResponse;
        }

    // Si la contraseña ha tenido más de 30 días sin cambiar:
        boolean passwordExpired = isPasswordExpired(userStatus.getLastPasswordChange());
        
        audit.register(authenticatedUserId, EventLogDomain.EVENT_LOGIN_SUCCESS);
        authenticationResponse.setIsCredentialsValid(true);
        authenticationResponse.setIsActive(true);
        authenticationResponse.setPasswordExpired(passwordExpired);
        authenticationResponse.setUserToVerify(userInfo);

        if (passwordExpired) {
            authenticationResponse.setMessage("Su contraseña ha caducado (más de 30 días). Debe actualizarla para continuar.");
        } else {
            authenticationResponse.setMessage("Bienvenid@ " + userInfo.getFirstName() 
                    + " " + userInfo.getLastNameFirst() + 
                    " al sistema de coordinación médica.");
        }

        return authenticationResponse;
    }

    // Función para determinar si el rol rescatado del usuario es consistente a los establecidos 
    private boolean isRoleCodeValid(User userInfo, String providedCode) {
        if (userInfo.getRole() == null) {
            return false;
        }

        String normalizedRole = userInfo.getRole().trim();

        if (ROLE_STUDENT.equalsIgnoreCase(normalizedRole)) {
            return validateStudent(userInfo.getUserId(), providedCode);
        }
        if (ROLE_ADMIN_STAFF.equalsIgnoreCase(normalizedRole)) {
            return validateAdministrativeStaff(userInfo.getUserId(), providedCode);
        }
        if (ROLE_DOCTOR.equalsIgnoreCase(normalizedRole)) {
            return validateDoctor(userInfo.getUserId(), providedCode);
        }

        return false;
    }

    private boolean validateStudent(int userId, String studentCode) {
        return authenticationRepository.existsStudentByCode(userId, studentCode);
    }

    private boolean validateAdministrativeStaff(int userId, String staffCode) {
        return authenticationRepository.existsAdministrativeStaffByCode(userId, staffCode);
    }

    private boolean validateDoctor(int userId, String doctorCode) {
        return authenticationRepository.existsDoctorByCode(userId, doctorCode);
    }

    private boolean isPasswordExpired(LocalDate lastPasswordChangeDate) {
        if (lastPasswordChangeDate == null) {
            return true;
        }
        return lastPasswordChangeDate.plusDays(PASSWORD_EXPIRATION_DAYS).isBefore(LocalDate.now());
    }
    
}
