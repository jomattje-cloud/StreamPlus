package com.example.streamplus.controller;

import com.example.streamplus.bbdd.PersistenciaException;
import com.example.streamplus.dao.ClienteDAO;
import com.example.streamplus.dao.ClienteDAOImpl;
import com.example.streamplus.model.Cliente;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Optional;

/** Controlador del mantenedor de clientes. No contiene SQL: usa la interfaz ClienteDAO. */
public class ClientesController {

    // =====================================================================
    // PASO 6: asigna aquí la implementación del DAO: new ClienteDAOImpl()
    //         (mientras sea null, la ventana abre y avisa que falta el DAO)
    // =====================================================================
    private final ClienteDAO dao = new ClienteDAOImpl();

    private static final String ESTILO_ERROR = "-fx-border-color: #d32f2f; -fx-border-width: 2;";

    @FXML
    private TextField txtRut, txtNombreCompleto, txtCorreo, txtTelefono;

    @FXML
    private Button btnCrear, btnEditar, btnEliminar, btnLimpiar;

    @FXML
    private Label lblMensaje;

    @FXML
    private TableView<Cliente> tblClientes;

    @FXML
    private TableColumn<Cliente, Integer> colId;

    @FXML
    private TableColumn<Cliente, String> colRut, colNombreCompleto, colCorreo, colTelefono;

    // Metodo Inicializador
    @FXML
    public void initialize() {
        // Configurar columnas del TableView
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombreCompleto.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        tblClientes.setPlaceholder(new Label("No hay clientes registrados."));

        // Al seleccionar una fila, sus datos pasan al formulario
        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                cargarEnFormulario(actual);
            }
        });

        // Asignar metodo a los botones
        btnCrear.setOnAction(event -> guardarCliente());
        btnEditar.setOnAction(event -> modificarCliente());
        btnEliminar.setOnAction(event -> eliminarCliente());
        btnLimpiar.setOnAction(event -> limpiarCampos());

        limpiarCampos();
        // Cargar clientes desde MySQL
        listarClientes();
    }

    // ------------------------------------------------------------------ CRUD

    private void listarClientes() {
        if (!hayDao()) {
            return;
        }
        try {
            ObservableList<Cliente> lista = FXCollections.observableArrayList(dao.obtenerTodos());
            tblClientes.setItems(lista);
        } catch (PersistenciaException e) {
            tblClientes.getItems().clear();
            mostrarMensaje("Error al leer la información: " + e.getMessage());
        }
    }

    private void guardarCliente() {
        if (!hayDao() || !validarFormulario()) {
            return;
        }
        if (tblClientes.getSelectionModel().getSelectedItem() != null) {
            mostrarMensaje("Hay un cliente seleccionado: use EDITAR, o LIMPIAR para registrar uno nuevo.");
            return;
        }
        try {
            Cliente cliente = crearDesdeFormulario();
            dao.insertar(cliente);          // 1° INSERT en MySQL
            listarClientes();               // 2° se vuelve a leer la tabla
            limpiarCampos();
            mostrarMensaje(cliente + " registrado correctamente.");
        } catch (PersistenciaException | IllegalArgumentException e) {
            marcarDuplicado(e.getMessage());
            mostrarMensaje(e.getMessage());
        }
    }

    private void modificarCliente() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione en la tabla el cliente que desea editar.");
            return;
        }
        if (!hayDao() || !validarFormulario()) {
            return;
        }
        try {
            Cliente cliente = crearDesdeFormulario();
            cliente.setId(seleccionado.getId());   // mismo id = misma fila en MySQL
            dao.actualizar(cliente);
            listarClientes();
            limpiarCampos();
            mostrarMensaje(cliente + " actualizado correctamente.");
        } catch (PersistenciaException | IllegalArgumentException e) {
            marcarDuplicado(e.getMessage());
            mostrarMensaje(e.getMessage());
        }
    }

    private void eliminarCliente() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione en la tabla el cliente que desea eliminar.");
            return;
        }
        if (!hayDao()) {
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Desea eliminar a " + seleccionado + "?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            dao.eliminar(seleccionado.getId());
            listarClientes();
            limpiarCampos();
            mostrarMensaje(seleccionado + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    // ------------------------------------------------------------------ apoyo

    private boolean hayDao() {
        if (dao == null) {
            mostrarMensaje("Aún no hay una implementación de ClienteDAO asignada en ClientesController.");
            return false;
        }
        return true;
    }

    private Cliente crearDesdeFormulario() {
        return new Cliente(txtRut.getText(), txtNombreCompleto.getText(), txtCorreo.getText(), txtTelefono.getText());
    }

    private void cargarEnFormulario(Cliente cliente) {
        limpiarErrores();
        txtRut.setText(cliente.getRut());
        txtNombreCompleto.setText(cliente.getNombreCompleto());
        txtCorreo.setText(cliente.getCorreo());
        txtTelefono.setText(cliente.getTelefono());
        mostrarMensaje("Editando a " + cliente + ". Modifique los datos y presione EDITAR.");
    }

    /** Revisa el formulario EN ORDEN. Al primer error marca el campo en rojo y retorna false. */
    private boolean validarFormulario() {
        limpiarErrores();
        if (txtRut.getText().isBlank()) {
            return error(txtRut, "RUT: es un campo obligatorio.");
        }
        if (!txtRut.getText().trim().matches("\\d{7,8}-[\\dkK]")) {
            return error(txtRut, "RUT: use el formato 12345678-9 (sin puntos, con guion).");
        }
        if (txtNombreCompleto.getText().isBlank()) {
            return error(txtNombreCompleto, "Nombre completo: es un campo obligatorio.");
        }
        if (txtCorreo.getText().isBlank()) {
            return error(txtCorreo, "Correo: es un campo obligatorio.");
        }
        if (!txtCorreo.getText().trim().matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+")) {
            return error(txtCorreo, "Correo: formato no válido (ej: nombre@dominio.cl).");
        }
        if (txtTelefono.getText().isBlank()) {
            return error(txtTelefono, "Teléfono: es un campo obligatorio.");
        }
        if (!txtTelefono.getText().trim().matches("\\d{9}")) {
            return error(txtTelefono, "Teléfono: debe tener exactamente 9 dígitos.");
        }
        return true;
    }

    private boolean error(Control campo, String mensaje) {
        campo.setStyle(ESTILO_ERROR);
        mostrarMensaje(mensaje);
        campo.requestFocus();
        return false;
    }

    /** Si la base de datos rechazó el RUT por repetido, se marca el campo en rojo. */
    private void marcarDuplicado(String mensaje) {
        if (mensaje != null && mensaje.startsWith("Ya existe")) {
            txtRut.setStyle(ESTILO_ERROR);
        }
    }

    private void limpiarErrores() {
        for (Control campo : new Control[]{txtRut, txtNombreCompleto, txtCorreo, txtTelefono}) {
            campo.setStyle("");
        }
    }

    private void limpiarCampos() {
        tblClientes.getSelectionModel().clearSelection();
        limpiarErrores();
        txtRut.clear();
        txtNombreCompleto.clear();
        txtCorreo.clear();
        txtTelefono.clear();
        mostrarMensaje("Formulario listo para registrar un cliente nuevo.");
    }

    /** Muestra un mensaje en la parte de abajo de la ventana. */
    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }
}
