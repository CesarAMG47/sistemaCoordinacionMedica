package sistemacoordinacionmedica.controller;

import java.lang.reflect.Method;
import java.net.URL;
import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import sistemacoordinacionmedica.domain.CourseInscriptionDomain;
import sistemacoordinacionmedica.domain.pojo.Course;
import sistemacoordinacionmedica.domain.pojo.CourseRegistration;
import sistemacoordinacionmedica.domain.pojo.MethodResult;
import sistemacoordinacionmedica.model.dao.CourseRegistrationDAO;

public class FXMLInsertCourseInscriptionController implements Initializable {

    @FXML
    private Button btnGoBack;
    @FXML
    private Label lblUser;
    @FXML
    private Button btnCancel;
    @FXML
    private Button btnInsert;
    @FXML
    private ComboBox<String> cbxCourse;
    @FXML
    private Label lblState;
    @FXML
    private Label lblDate;

    private int studentId;
    private LocalDate currentDate;
    private final Map<String, Integer> subjectNameToCourseId = new LinkedHashMap<>();
    private final CourseInscriptionDomain courseInscriptionDomain = new CourseInscriptionDomain();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        this.currentDate = LocalDate.now();
        if (lblDate != null) {
            lblDate.setText(this.currentDate.toString());
        }
        if (lblState != null) {
            lblState.setText("Activo");
        }
        if (this.studentId <= 0) {
            int idSesion = resolverStudentIdDesdeSesion();
            if (idSesion > 0) {
                this.studentId = idSesion;
            }
        }
        cargarMateriasActivas();
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public void setStudentUserId(int studentUserId) {
        setStudentId(studentUserId);
    }

    private int resolverStudentIdDesdeSesion() {
        String[] clasesCandidatas = {
            "sistemacoordinacionmedica.util.SessionManager",
            "sistemacoordinacionmedica.controller.SessionManager",
            "sistemacoordinacionmedica.domain.SessionManager",
            "sistemacoordinacionmedica.util.UserSession",
            "sistemacoordinacionmedica.controller.FXMLMainStudentController"
        };
        String[] metodosCandidatos = {
            "getSeiIdStudent",
            "getStudentId",
            "getCurrentStudentId",
            "getLoggedStudentId",
            "getIdEstudiante"
        };

        for (String nombreClase : clasesCandidatas) {
            try {
                Class<?> clazz = Class.forName(nombreClase);
                for (String nombreMetodo : metodosCandidatos) {
                    try {
                        Method metodo = clazz.getMethod(nombreMetodo);
                        Object valor = metodo.invoke(null);
                        if (valor instanceof Number && ((Number) valor).intValue() > 0) {
                            return ((Number) valor).intValue();
                        }
                   } catch (ReflectiveOperationException ex) {
                        System.out.println("[ALERTA] No se pudo obtener el id desde " + nombreClase + "." + nombreMetodo + "(): " + ex.getMessage());
                    }
                }
            } catch (ClassNotFoundException ignored) {
            }
        }
        return 0;
    }

    private void cargarMateriasActivas() {
        subjectNameToCourseId.clear();
        ObservableList<String> nombresMaterias = FXCollections.observableArrayList();

        try {
            CourseRegistrationDAO dao = new CourseRegistrationDAO();
            List<Course> cursosActivos = dao.listActiveCoursesWithActiveSubject();
            for (Course course : cursosActivos) {
                if (course != null && course.getCourseId() > 0 && course.getSubjectId() > 0) {
                    String nombreMateria = dao.getActiveSubjectNameById(course.getSubjectId());
                    if (nombreMateria != null && !nombreMateria.trim().isEmpty()) {
                        String etiqueta = nombreMateria.trim();
                        if (!subjectNameToCourseId.containsKey(etiqueta)) {
                            subjectNameToCourseId.put(etiqueta, course.getCourseId());
                            nombresMaterias.add(etiqueta);
                        }
                    }
                }
            }
        } catch (RuntimeException ex) {
            ex.printStackTrace();
        }

        if (cbxCourse != null) {
            cbxCourse.setItems(nombresMaterias);
        }
    }

    private int obtenerCourseIdSeleccionado() {
        if (cbxCourse == null || cbxCourse.getValue() == null) {
            return 0;
        }
        String seleccion = cbxCourse.getValue().trim();
        Integer courseId = subjectNameToCourseId.get(seleccion);
        return courseId != null ? courseId : 0;
    }

    private String obtenerTextoEstado() {
        if (lblState != null && lblState.getText() != null && !lblState.getText().trim().isEmpty()) {
            return lblState.getText().trim();
        }
        return "Activo";
    }

    @FXML
    private void handleGoToBack(ActionEvent event) {
        cerrar(event);
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        cerrar(event);
    }

    @FXML
    private void handleInsert(ActionEvent event) {
        if (insert(event)) {
            cerrar(event);
        }
    }

    private boolean insert(ActionEvent event) {
        if (this.studentId <= 0) {
            int idSesion = resolverStudentIdDesdeSesion();
            if (idSesion > 0) {
                this.studentId = idSesion;
            }
        }

        if (!validacion()) {
            return false;
        }

        LocalDate fechaInscripcion = this.currentDate != null ? this.currentDate : LocalDate.now();
        int courseId = obtenerCourseIdSeleccionado();
        String estado = obtenerTextoEstado();
        boolean activa = true;

        CourseRegistration registration = new CourseRegistration();
        registration.setStudentId(this.studentId);
        registration.setCourseId(courseId);
        registration.setRegistrationDate(fechaInscripcion);
        registration.setState(estado);
        registration.setActive(activa);

        try {
            CourseRegistrationDAO courseRegistrationDAO = new CourseRegistrationDAO();
            MethodResult result = courseRegistrationDAO.insertCourseRegistration(registration);
            if (result != null && !result.isError()) {
                return true;
            }
            String mensajeError = (result != null && result.getMensaje() != null)
                    ? result.getMensaje()
                    : "No fue posible registrar la inscripción al curso.";
            mostrarAlertaFaltantes(Collections.singletonList(mensajeError));
            return false;
        } catch (RuntimeException ex) {
            ex.printStackTrace();
            String detalleSql = (ex.getCause() != null && ex.getCause().getMessage() != null)
                    ? ex.getCause().getMessage()
                    : ex.getMessage();
            mostrarAlertaFaltantes(
                    Collections.singletonList("Error al registrar inscripción: " + detalleSql)
            );
            return false;
        }
    }

    private boolean validacion() {
        int courseId = obtenerCourseIdSeleccionado();
        String estado = obtenerTextoEstado();

        List<String> faltantes = courseInscriptionDomain.validarInsercion(
                this.studentId,
                courseId,
                this.currentDate,
                estado
        );

        if (!faltantes.isEmpty()) {
            mostrarAlertaFaltantes(faltantes);
            return false;
        }

        return true;
    }

    private void mostrarAlertaFaltantes(List<String> faltantes) {
        StringBuilder detalle = new StringBuilder("Revisa los siguientes datos antes de continuar:\n\n");
        for (String item : faltantes) {
            detalle.append("- ").append(item).append("\n");
        }

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Validación incompleta");
        alert.setHeaderText(null);
        alert.setContentText(detalle.toString());
        alert.showAndWait();
    }

    private void cerrar(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmación");
        alert.setHeaderText(null);
        alert.setContentText("¿Deseas continuar con esta acción?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                currentStage.close();
            } catch (NullPointerException | ClassCastException ex) {
                ex.printStackTrace();
            }
        }
    }
}