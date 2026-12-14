package cl.duoc.gimnasiogriego.controller;

import cl.duoc.gimnasiogriego.dao.PersistenciaException;
import cl.duoc.gimnasiogriego.dao.SocioDAO;
import cl.duoc.gimnasiogriego.dao.SocioMySQLDAO;
import cl.duoc.gimnasiogriego.model.Socio;
import cl.duoc.gimnasiogriego.model.SocioClases;
import cl.duoc.gimnasiogriego.model.SocioMusculacion;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

// Controlador MVC: conecta los botones y campos de main-view.fxml con la lógica y la BD
public class MainController {

    @FXML private ComboBox<String> cmbPlan;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtEdad;

    @FXML private TextField txtObjetivo;
    @FXML private CheckBox chkEntrenador;

    @FXML private TextField txtDisciplina;
    @FXML private TextField txtClasesSemanales;

    @FXML private Button btnGuardar;
    @FXML private Button btnCancelarEdicion;

    @FXML private TableView<Socio> tblSocios;
    @FXML private TableColumn<Socio, Integer> colId;
    @FXML private TableColumn<Socio, String> colPlan;
    @FXML private TableColumn<Socio, String> colRut;
    @FXML private TableColumn<Socio, String> colNombre;
    @FXML private TableColumn<Socio, Integer> colEdad;
    @FXML private TableColumn<Socio, String> colCuota;
    @FXML private TableColumn<Socio, String> colDetalle;

    @FXML private Label lblEstado;

    // Usamos la interfaz SocioDAO para desacoplar la vista del motor de base de datos
    private final SocioDAO socioDAO = new SocioMySQLDAO();

    // ObservableList actualiza la tabla visual automáticamente cuando cambian los datos
    private final ObservableList<Socio> listaSocios = FXCollections.observableArrayList();

    // Guarda el socio en edición (si es null, el formulario crea un registro nuevo)
    private Socio socioEnEdicion = null;

    @FXML
    public void initialize() {
        cmbPlan.setItems(FXCollections.observableArrayList("Musculación", "Clases Grupales"));

        // Habilita solo los campos correspondientes al plan que el usuario elija
        cmbPlan.valueProperty().addListener((obs, anterior, nuevo) -> actualizarEstadoCampos(nuevo));
        actualizarEstadoCampos(null);

        // Enlaza cada columna de la tabla con los atributos y métodos polimórficos de Socio
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colPlan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoPlan()));
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEdad.setCellValueFactory(new PropertyValueFactory<>("edad"));
        colCuota.setCellValueFactory(c -> new SimpleStringProperty(String.format("$ %.0f", c.getValue().getCuotaMensual())));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalleEspecifico()));

        tblSocios.setItems(listaSocios);
        cargarTabla();
    }

    // Bloquea los campos del plan que no corresponde para evitar datos mezclados
    private void actualizarEstadoCampos(String plan) {
        boolean esMusculacion = "Musculación".equals(plan);
        boolean esClases = "Clases Grupales".equals(plan);

        txtObjetivo.setDisable(!esMusculacion);
        chkEntrenador.setDisable(!esMusculacion);

        txtDisciplina.setDisable(!esClases);
        txtClasesSemanales.setDisable(!esClases);
    }

    private void cargarTabla() {
        try {
            listaSocios.setAll(socioDAO.obtenerTodos());
            lblEstado.setText(listaSocios.isEmpty()
                    ? "No hay socios registrados."
                    : "Socios registrados: " + listaSocios.size());
        } catch (PersistenciaException e) {
            lblEstado.setText(e.getMessage());
        }
    }

    // Valida los datos ingresados, instancia la subclase correcta y guarda o actualiza en MySQL
    @FXML
    private void onGuardar() {
        try {
            String plan = cmbPlan.getValue();
            if (plan == null) {
                lblEstado.setText("Seleccione un tipo de plan.");
                return;
            }

            String rut = txtRut.getText().trim();
            String nombre = txtNombre.getText().trim();
            String edadTexto = txtEdad.getText().trim();

            if (rut.isEmpty() || nombre.isEmpty() || edadTexto.isEmpty()) {
                lblEstado.setText("Complete RUT, nombre y edad.");
                return;
            }

            int edad = Integer.parseInt(edadTexto);
            int idActual = (socioEnEdicion != null) ? socioEnEdicion.getId() : 0;
            Socio socio;

            if ("Musculación".equals(plan)) {
                String objetivo = txtObjetivo.getText().trim();
                if (objetivo.isEmpty()) {
                    lblEstado.setText("Ingrese el objetivo de entrenamiento.");
                    return;
                }
                socio = new SocioMusculacion(idActual, rut, nombre, edad, objetivo, chkEntrenador.isSelected());
            } else {
                String disciplina = txtDisciplina.getText().trim();
                String clasesTexto = txtClasesSemanales.getText().trim();
                if (disciplina.isEmpty() || clasesTexto.isEmpty()) {
                    lblEstado.setText("Complete disciplina y clases por semana.");
                    return;
                }
                int clases = Integer.parseInt(clasesTexto);
                socio = new SocioClases(idActual, rut, nombre, edad, disciplina, clases);
            }

            if (socioEnEdicion == null) {
                socioDAO.insertar(socio);
                lblEstado.setText("Socio registrado correctamente (" + socio.getResumenFacturacion() + ").");
            } else {
                socioDAO.actualizar(socio);
                lblEstado.setText("Socio actualizado correctamente.");
            }

            limpiarFormulario();
            cargarTabla();

        } catch (NumberFormatException e) {
            lblEstado.setText("Edad y clases semanales deben ser números enteros.");
        } catch (PersistenciaException e) {
            lblEstado.setText(e.getMessage());
        }
    }

    // Carga el socio seleccionado de la tabla en el formulario para modificarlo
    @FXML
    private void onEditar() {
        Socio seleccionado = tblSocios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblEstado.setText("Seleccione un socio en la tabla para editar.");
            return;
        }

        socioEnEdicion = seleccionado;
        txtRut.setText(seleccionado.getRut());
        txtNombre.setText(seleccionado.getNombre());
        txtEdad.setText(String.valueOf(seleccionado.getEdad()));

        // Se bloquea el cambio de plan al editar porque cada plan vive en una tabla hija distinta
        cmbPlan.setValue(seleccionado.getTipoPlan());
        cmbPlan.setDisable(true);

        if (seleccionado instanceof SocioMusculacion musc) {
            txtObjetivo.setText(musc.getObjetivo());
            chkEntrenador.setSelected(musc.isEntrenadorPersonal());
            txtDisciplina.clear();
            txtClasesSemanales.clear();
        } else if (seleccionado instanceof SocioClases clases) {
            txtDisciplina.setText(clases.getDisciplina());
            txtClasesSemanales.setText(String.valueOf(clases.getClasesSemanales()));
            txtObjetivo.clear();
            chkEntrenador.setSelected(false);
        }

        btnGuardar.setText("Guardar cambios");
        btnCancelarEdicion.setDisable(false);
        lblEstado.setText("Editando socio ID " + seleccionado.getId());
    }

    @FXML
    private void onCancelarEdicion() {
        limpiarFormulario();
        lblEstado.setText("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Socio seleccionado = tblSocios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblEstado.setText("Seleccione un socio en la tabla para eliminar.");
            return;
        }

        try {
            socioDAO.eliminar(seleccionado.getId());
            if (socioEnEdicion != null && socioEnEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            lblEstado.setText("Socio eliminado correctamente.");
        } catch (PersistenciaException e) {
            lblEstado.setText(e.getMessage());
        }
    }

    private void limpiarFormulario() {
        socioEnEdicion = null;
        cmbPlan.setDisable(false);
        cmbPlan.setValue(null);
        txtRut.clear();
        txtNombre.clear();
        txtEdad.clear();
        txtObjetivo.clear();
        chkEntrenador.setSelected(false);
        txtDisciplina.clear();
        txtClasesSemanales.clear();
        btnGuardar.setText("Registrar");
        btnCancelarEdicion.setDisable(true);
    }
}
