package com.example.streamplus.controller;

import com.example.streamplus.bbdd.PersistenciaException;
import com.example.streamplus.dao.ClienteDAO;
import com.example.streamplus.dao.ClienteDAOImpl;
import com.example.streamplus.dao.SuscripcionDAO;
import com.example.streamplus.dao.SuscripcionDAOImpl;
import com.example.streamplus.model.CalidadImagen;
import com.example.streamplus.model.Cliente;
import com.example.streamplus.model.EstadoSuscripcion;
import com.example.streamplus.model.NetflixSuscripcion;
import com.example.streamplus.model.PlanNetflix;
import com.example.streamplus.model.PlanYouTube;
import com.example.streamplus.model.Suscripcion;
import com.example.streamplus.model.YouTubeSuscripcion;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Controlador del formulario de suscripción, que se abre en una ventana aparte (RF1).
 * Sirve para registrar una suscripción nueva o para editar una existente (RF4).
 * No contiene SQL: usa las interfaces DAO.
 */
public class SuscripcionFormController {

    private final SuscripcionDAO dao = new SuscripcionDAOImpl();
    private final ClienteDAO clienteDao = new ClienteDAOImpl();

    private static final String ESTILO_ERROR = "-fx-border-color: #d32f2f; -fx-border-width: 2;";
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    // --- Datos comunes ---
    @FXML
    private ComboBox<String> cmbTipo;

    @FXML
    private ComboBox<Cliente> cmbCliente;

    @FXML
    private ComboBox<EstadoSuscripcion> cmbEstado;

    @FXML
    private TextField txtCodigo, txtNombreUsuario, txtCorreo;

    @FXML
    private DatePicker dpFechaContratacion;

    @FXML
    private Label lblTitulo, lblCupo, lblMensaje;

    // --- Datos propios de YouTube ---
    @FXML
    private ComboBox<PlanYouTube> cmbPlanYouTube;

    @FXML
    private Spinner<Integer> spnUsuarios;

    @FXML
    private CheckBox chkYouTubeMusic;

    // --- Datos propios de Netflix ---
    @FXML
    private ComboBox<PlanNetflix> cmbPlanNetflix;

    @FXML
    private Spinner<Integer> spnPantallas;

    @FXML
    private ComboBox<CalidadImagen> cmbCalidad;

    // --- Botones ---
    @FXML
    private Button btnNuevoCliente, btnGuardar, btnCancelar;

    // null = se está registrando una suscripción nueva; si no, es la que se está editando
    private Suscripcion enEdicion;

    // Lo lee la ventana principal al cerrarse este formulario
    private boolean guardado = false;
    private String mensajeResultado = "";

    // Metodo Inicializador
    @FXML
    public void initialize() {
        // Cargar ComboBox; al cambiar la plataforma se habilitan solo sus campos (RF6)
        cmbTipo.getItems().addAll(YouTubeSuscripcion.TIPO, NetflixSuscripcion.TIPO);
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> habilitarSegunTipo());
        cmbEstado.getItems().addAll(EstadoSuscripcion.values());
        cmbPlanYouTube.getItems().addAll(PlanYouTube.values());
        cmbPlanNetflix.getItems().addAll(PlanNetflix.values());
        cmbCalidad.getItems().addAll(CalidadImagen.values());

        // Configurar Spinner: mínimo, máximo y valor inicial
        spnUsuarios.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                YouTubeSuscripcion.MIN_USUARIOS, YouTubeSuscripcion.MAX_USUARIOS, 1));
        spnPantallas.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                NetflixSuscripcion.MIN_PANTALLAS, NetflixSuscripcion.MAX_PANTALLAS, 1));
        dpFechaContratacion.setEditable(false);

        // Al elegir un cliente se muestra cuántas suscripciones tiene (regla R2)
        cmbCliente.valueProperty().addListener((obs, anterior, actual) -> actualizarCupo(actual));

        // Asignar metodo a los botones
        btnGuardar.setOnAction(event -> guardar());
        btnCancelar.setOnAction(event -> cerrar());
        btnNuevoCliente.setOnAction(event -> registrarNuevoCliente());

        cargarClientes();
    }

    // ------------------------------------------------------------------ lo llama la ventana principal

    /** Deja el formulario listo para registrar una suscripción nueva. */
    public void prepararNueva() {
        enEdicion = null;
        lblTitulo.setText("Nueva suscripción");
        cmbTipo.setValue(null);
        cmbCliente.setValue(null);
        txtCodigo.clear();
        txtNombreUsuario.clear();
        txtCorreo.clear();
        dpFechaContratacion.setValue(LocalDate.now());
        // Toda suscripción nueva queda Pendiente (C6); el estado solo se cambia al editar
        cmbEstado.setValue(EstadoSuscripcion.PENDIENTE);
        cmbEstado.setDisable(true);
        habilitarSegunTipo();
        mostrarMensaje("Complete los datos. La suscripción quedará en estado Pendiente.");
    }

    /** RF4: carga en el formulario los datos de la suscripción que se va a editar. */
    public void prepararEdicion(Suscripcion suscripcion) {
        enEdicion = suscripcion;
        lblTitulo.setText("Editar suscripción " + suscripcion.getCodigo());
        cmbTipo.setValue(suscripcion.getTipo());
        cmbCliente.setValue(suscripcion.getCliente());
        txtCodigo.setText(suscripcion.getCodigo());
        txtNombreUsuario.setText(suscripcion.getNombreUsuario());
        txtCorreo.setText(suscripcion.getCorreo());
        dpFechaContratacion.setValue(suscripcion.getFechaContratacion());
        cmbEstado.setValue(suscripcion.getEstado());
        // instanceof: según el tipo real del objeto se cargan sus datos propios
        if (suscripcion instanceof YouTubeSuscripcion youtube) {
            cmbPlanYouTube.setValue(youtube.getPlan());
            spnUsuarios.getValueFactory().setValue(youtube.getCantidadUsuarios());
            chkYouTubeMusic.setSelected(youtube.isAccesoYouTubeMusic());
        } else if (suscripcion instanceof NetflixSuscripcion netflix) {
            cmbPlanNetflix.setValue(netflix.getPlan());
            spnPantallas.getValueFactory().setValue(netflix.getPantallasSimultaneas());
            cmbCalidad.setValue(netflix.getCalidad());
        }
        // Al editar no se cambian la plataforma, el cliente, el código (identificador) ni la contratación
        cmbTipo.setDisable(true);
        cmbCliente.setDisable(true);
        btnNuevoCliente.setDisable(true);
        txtCodigo.setDisable(true);
        dpFechaContratacion.setDisable(true);
        cmbEstado.setDisable(false);
        habilitarSegunTipo();
        mostrarMensaje("El código, la plataforma, el cliente y la fecha de contratación no se pueden modificar.");
    }

    public boolean isGuardado() {
        return guardado;
    }

    public String getMensajeResultado() {
        return mensajeResultado;
    }

    // ------------------------------------------------------------------ guardar

    private void guardar() {
        if (!validarFormulario()) {
            return;
        }
        try {
            Suscripcion suscripcion = crearDesdeFormulario();
            if (enEdicion == null) {
                // R2: un cliente no puede tener más de 3 suscripciones activas (no cuentan las canceladas)
                if (dao.contarVigentesPorCliente(suscripcion.getCliente().getId()) >= Cliente.MAX_SUSCRIPCIONES) {
                    error(cmbCliente, "Cliente: alcanzó el límite permitido de " + Cliente.MAX_SUSCRIPCIONES
                            + " suscripciones activas. No se puede registrar otra.");
                    return;
                }
                dao.insertar(suscripcion);  // el código repetido lo rechaza el UNIQUE de MySQL
                mensajeResultado = suscripcion.getTipo() + " " + suscripcion.getCodigo()
                        + " registrada en estado Pendiente. Costo mensual: "
                        + formatearPesos(suscripcion.calcularCostoMensual()) + ".";
            } else {
                // Una suscripción cancelada no puede volver a otro estado
                if (enEdicion.getEstado() == EstadoSuscripcion.CANCELADA
                        && suscripcion.getEstado() != EstadoSuscripcion.CANCELADA) {
                    error(cmbEstado, "Estado: una suscripción cancelada no puede cambiar de estado.");
                    return;
                }
                suscripcion.setId(enEdicion.getId());                            // mismo id = misma fila en MySQL
                suscripcion.setFechaVencimiento(enEdicion.getFechaVencimiento()); // el vencimiento se cambia con RENOVAR
                dao.actualizar(suscripcion);
                mensajeResultado = suscripcion.getCodigo() + " actualizada correctamente. Estado: "
                        + suscripcion.getEstado() + ". Costo mensual: "
                        + formatearPesos(suscripcion.calcularCostoMensual()) + ".";
            }
            guardado = true;
            cerrar();
        } catch (PersistenciaException | IllegalArgumentException e) {
            marcarDuplicado(e.getMessage());
            mostrarMensaje(e.getMessage());
        }
    }

    /** Crea una YouTubeSuscripcion o una NetflixSuscripcion según la plataforma elegida (herencia). */
    private Suscripcion crearDesdeFormulario() {
        String codigo = txtCodigo.getText();
        Cliente cliente = cmbCliente.getValue();
        String nombreUsuario = txtNombreUsuario.getText();
        String correo = txtCorreo.getText();
        LocalDate fechaContratacion = dpFechaContratacion.getValue();

        Suscripcion suscripcion;
        if (YouTubeSuscripcion.TIPO.equals(cmbTipo.getValue())) {
            suscripcion = new YouTubeSuscripcion(codigo, cliente, nombreUsuario, correo, fechaContratacion,
                    cmbPlanYouTube.getValue(), spnUsuarios.getValue(), chkYouTubeMusic.isSelected());
        } else {
            suscripcion = new NetflixSuscripcion(codigo, cliente, nombreUsuario, correo, fechaContratacion,
                    cmbPlanNetflix.getValue(), spnPantallas.getValue(), cmbCalidad.getValue());
        }
        suscripcion.setEstado(cmbEstado.getValue());
        return suscripcion;
    }

    /** C7: revisa el formulario EN ORDEN. Al primer error marca el campo en rojo y retorna false. */
    private boolean validarFormulario() {
        limpiarErrores();
        if (cmbTipo.getValue() == null) {
            return error(cmbTipo, "Plataforma: seleccione YouTube o Netflix.");
        }
        if (cmbCliente.getValue() == null) {
            return error(cmbCliente, "Cliente: seleccione un cliente o regístrelo con + NUEVO CLIENTE.");
        }
        if (txtCodigo.getText().isBlank()) {
            return error(txtCodigo, "Código: es un campo obligatorio.");
        }
        if (!txtCodigo.getText().trim().toUpperCase().matches("SUS\\d{5}")) {
            return error(txtCodigo, "Código: use SUS seguido de 5 dígitos (ej: SUS12345).");
        }
        if (txtNombreUsuario.getText().isBlank()) {
            return error(txtNombreUsuario, "Nombre de usuario: es un campo obligatorio.");
        }
        if (txtCorreo.getText().isBlank()) {
            return error(txtCorreo, "Correo: es un campo obligatorio.");
        }
        if (!txtCorreo.getText().trim().matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+")) {
            return error(txtCorreo, "Correo: formato no válido (ej: nombre@dominio.cl).");
        }
        if (dpFechaContratacion.getValue() == null) {
            return error(dpFechaContratacion, "Fecha de contratación: seleccione una fecha.");
        }
        if (enEdicion == null && dpFechaContratacion.getValue().isAfter(LocalDate.now())) {
            return error(dpFechaContratacion, "Fecha de contratación: no puede ser una fecha futura.");
        }
        if (YouTubeSuscripcion.TIPO.equals(cmbTipo.getValue())) {
            if (cmbPlanYouTube.getValue() == null) {
                return error(cmbPlanYouTube, "Plan: seleccione el plan de YouTube.");
            }
        } else {
            if (cmbPlanNetflix.getValue() == null) {
                return error(cmbPlanNetflix, "Plan: seleccione el plan de Netflix.");
            }
            if (cmbCalidad.getValue() == null) {
                return error(cmbCalidad, "Calidad de imagen: seleccione HD o 4K.");
            }
        }
        return true;
    }

    // ------------------------------------------------------------------ clientes

    /** Carga los clientes en el ComboBox. */
    private void cargarClientes() {
        try {
            cmbCliente.setItems(FXCollections.observableArrayList(clienteDao.obtenerTodos()));
        } catch (PersistenciaException e) {
            mostrarMensaje("Error al leer los clientes: " + e.getMessage());
        }
    }

    /**
     * RF1: si el cliente no existe, se registra en ese momento.
     * Abre la ventana de clientes; al cerrarla se recargan los clientes y queda elegido el recién creado.
     */
    private void registrarNuevoCliente() {
        int clientesAntes = cmbCliente.getItems().size();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/example/streamplus/view/clientes-view.fxml"));
            Parent root = loader.load();

            Stage ventana = new Stage();
            ventana.setTitle("StreamPlus — Registrar cliente");
            ventana.setScene(new Scene(root));
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(btnNuevoCliente.getScene().getWindow());
            ventana.showAndWait();
        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir la ventana de clientes: " + e.getMessage());
            return;
        }

        cargarClientes();
        List<Cliente> clientes = cmbCliente.getItems();
        if (clientes.size() > clientesAntes) {
            // El cliente nuevo es el de id más alto (MySQL los numera en orden)
            Cliente nuevo = clientes.stream().max(Comparator.comparingInt(Cliente::getId)).orElse(null);
            cmbCliente.setValue(nuevo);
            mostrarMensaje("Cliente " + nuevo + " registrado y seleccionado.");
        }
    }

    private void actualizarCupo(Cliente cliente) {
        if (cliente == null) {
            lblCupo.setText("");
            return;
        }
        try {
            int vigentes = dao.contarVigentesPorCliente(cliente.getId());
            lblCupo.setText("Suscripciones activas del cliente: " + vigentes + " de "
                    + Cliente.MAX_SUSCRIPCIONES + " permitidas.");
        } catch (PersistenciaException e) {
            lblCupo.setText("");
        }
    }

    // ------------------------------------------------------------------ apoyo

    /** RF6: habilita solo los campos que corresponden a la plataforma elegida. */
    private void habilitarSegunTipo() {
        boolean esYouTube = YouTubeSuscripcion.TIPO.equals(cmbTipo.getValue());
        boolean esNetflix = NetflixSuscripcion.TIPO.equals(cmbTipo.getValue());
        cmbPlanYouTube.setDisable(!esYouTube);
        spnUsuarios.setDisable(!esYouTube);
        chkYouTubeMusic.setDisable(!esYouTube);
        cmbPlanNetflix.setDisable(!esNetflix);
        spnPantallas.setDisable(!esNetflix);
        cmbCalidad.setDisable(!esNetflix);
    }

    private boolean error(Control campo, String mensaje) {
        campo.setStyle(ESTILO_ERROR);
        mostrarMensaje(mensaje);
        campo.requestFocus();
        return false;
    }

    /** Si la base de datos rechazó el código por repetido, se marca el campo en rojo. */
    private void marcarDuplicado(String mensaje) {
        if (mensaje != null && mensaje.startsWith("Ya existe")) {
            txtCodigo.setStyle(ESTILO_ERROR);
        }
    }

    private void limpiarErrores() {
        for (Control campo : new Control[]{cmbTipo, cmbCliente, txtCodigo, txtNombreUsuario, txtCorreo,
                dpFechaContratacion, cmbEstado, cmbPlanYouTube, cmbPlanNetflix, cmbCalidad}) {
            campo.setStyle("");
        }
    }

    private void cerrar() {
        Stage ventana = (Stage) btnCancelar.getScene().getWindow();
        ventana.close();
    }

    private String formatearPesos(double valor) {
        return String.format(LOCALE_CL, "$%,.0f", valor);
    }

    /** Muestra un mensaje en la parte de abajo de la ventana. */
    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }
}
