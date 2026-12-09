package com.example.streamplus.controller;

import com.example.streamplus.bbdd.PersistenciaException;
import com.example.streamplus.dao.SuscripcionDAO;
import com.example.streamplus.dao.SuscripcionDAOImpl;
import com.example.streamplus.model.EstadoSuscripcion;
import com.example.streamplus.model.Suscripcion;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de la ventana principal (RF2): muestra todas las suscripciones en la tabla,
 * las filtra en tiempo real con el buscador (RF3) y abre el formulario en una ventana aparte (RF1).
 * No contiene SQL: usa la interfaz SuscripcionDAO.
 */
public class MainController {

    private final SuscripcionDAO dao = new SuscripcionDAOImpl();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final String[] CLASES_ESTADO = {
            "estado-pendiente", "estado-activa", "estado-suspendida", "estado-cancelada"};

    // Todas las suscripciones leídas de MySQL.
    // La tabla no muestra esta lista directamente: muestra "filtradas", que deja pasar
    // solo las que calzan con lo que se escribe en el buscador.
    private final ObservableList<Suscripcion> suscripciones = FXCollections.observableArrayList();
    private final FilteredList<Suscripcion> filtradas = new FilteredList<>(suscripciones, s -> true);

    @FXML
    private TextField txtBuscar;

    @FXML
    private Label lblResultados, lblMensaje;

    @FXML
    private Button btnNueva, btnEditar, btnEliminar, btnRenovar, btnDetalle, btnClientes;

    @FXML
    private TableView<Suscripcion> tblSuscripciones;

    @FXML
    private TableColumn<Suscripcion, String> colCodigo, colTipo, colCliente, colPlan, colCosto, colVencimiento;

    @FXML
    private TableColumn<Suscripcion, EstadoSuscripcion> colEstado;

    // Metodo Inicializador
    @FXML
    public void initialize() {
        // Configurar columnas del TableView
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCliente().getNombreCompleto() + " (" + c.getValue().getCliente().getRut() + ")"));
        colPlan.setCellValueFactory(new PropertyValueFactory<>("detallePlan"));
        // El costo es un cálculo (no un atributo): cada tipo lo calcula a su manera (polimorfismo)
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(
                formatearPesos(c.getValue().calcularCostoMensual())));
        colVencimiento.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFechaVencimiento().format(Suscripcion.FORMATO_FECHA)));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        tblSuscripciones.setPlaceholder(new Label("No hay suscripciones para mostrar."));

        // La tabla muestra la lista filtrada; SortedList permite ordenar haciendo clic en las columnas
        SortedList<Suscripcion> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tblSuscripciones.comparatorProperty());
        tblSuscripciones.setItems(ordenadas);

        // I2: cada fila se pinta según el estado de la suscripción (clases en streamplus.css).
        // Además, doble clic sobre una fila abre el formulario para editarla.
        tblSuscripciones.setRowFactory(tabla -> {
            TableRow<Suscripcion> fila = new TableRow<>() {
                @Override
                protected void updateItem(Suscripcion item, boolean vacia) {
                    super.updateItem(item, vacia);
                    getStyleClass().removeAll(CLASES_ESTADO);
                    if (!vacia && item != null) {
                        getStyleClass().add("estado-" + item.getEstado().name().toLowerCase());
                    }
                }
            };
            fila.setOnMouseClicked(evento -> {
                if (evento.getClickCount() == 2 && !fila.isEmpty()) {
                    abrirFormulario(fila.getItem());
                }
            });
            return fila;
        });

        // RF3: cada vez que cambia el texto del buscador, se vuelve a filtrar la tabla
        txtBuscar.textProperty().addListener((obs, anterior, texto) -> aplicarFiltro(texto));

        // Asignar metodo a los botones
        btnNueva.setOnAction(event -> abrirFormulario(null));
        btnEditar.setOnAction(event -> editarSuscripcion());
        btnEliminar.setOnAction(event -> eliminarSuscripcion());
        btnRenovar.setOnAction(event -> renovarSuscripcion());
        btnDetalle.setOnAction(event -> verDetalle());
        btnClientes.setOnAction(event -> abrirClientes());

        // Cargar suscripciones desde MySQL
        listarSuscripciones();
        mostrarMensaje("Seleccione una suscripción en la tabla o presione NUEVA para registrar una.");
    }

    // ------------------------------------------------------------------ tabla y buscador

    private void listarSuscripciones() {
        try {
            suscripciones.setAll(dao.obtenerTodos());
        } catch (PersistenciaException e) {
            suscripciones.clear();
            mostrarMensaje("Error al leer las suscripciones: " + e.getMessage());
        }
        actualizarResultados();
    }

    /** RF3: deja en la tabla solo las suscripciones cuyo código, RUT o nombre del cliente contienen el texto. */
    private void aplicarFiltro(String texto) {
        String busqueda = texto == null ? "" : texto.trim().toLowerCase();
        filtradas.setPredicate(s -> busqueda.isEmpty()
                || s.getCodigo().toLowerCase().contains(busqueda)
                || s.getCliente().getRut().toLowerCase().contains(busqueda)
                || s.getCliente().getNombreCompleto().toLowerCase().contains(busqueda));
        actualizarResultados();
    }

    private void actualizarResultados() {
        lblResultados.setText("Mostrando " + filtradas.size() + " de " + suscripciones.size() + " suscripciones.");
    }

    // ------------------------------------------------------------------ ventanas secundarias

    /**
     * RF1 y RF4: abre el formulario en una ventana aparte.
     * Si recibe null es un registro nuevo; si recibe una suscripción, se abre con sus datos cargados.
     */
    private void abrirFormulario(Suscripcion aEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/example/streamplus/view/suscripcion-form-view.fxml"));
            Parent root = loader.load();
            SuscripcionFormController formulario = loader.getController();
            if (aEditar == null) {
                formulario.prepararNueva();
            } else {
                formulario.prepararEdicion(aEditar);
            }

            Stage ventana = new Stage();
            ventana.setTitle(aEditar == null ? "StreamPlus — Nueva suscripción"
                    : "StreamPlus — Editar suscripción " + aEditar.getCodigo());
            ventana.setScene(new Scene(root));
            // Modal: mientras el formulario está abierto no se puede usar la ventana principal
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tblSuscripciones.getScene().getWindow());
            ventana.showAndWait();

            // Al cerrar el formulario: si se guardó, se vuelve a leer la tabla para mostrar los cambios
            if (formulario.isGuardado()) {
                listarSuscripciones();
                mostrarMensaje(formulario.getMensajeResultado());
            }
        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    /** Abre la ventana de administración de clientes. */
    private void abrirClientes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/example/streamplus/view/clientes-view.fxml"));
            Parent root = loader.load();

            Stage ventana = new Stage();
            ventana.setTitle("StreamPlus — Administración de clientes");
            ventana.setScene(new Scene(root));
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tblSuscripciones.getScene().getWindow());
            ventana.showAndWait();

            // Si se cambió el nombre o el RUT de un cliente, la tabla debe mostrarlo
            listarSuscripciones();
        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir la ventana de clientes: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------ acciones

    private void editarSuscripcion() {
        Suscripcion seleccionada = tblSuscripciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Seleccione en la tabla la suscripción que desea editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    /** RF5: elimina la suscripción seleccionada, previa confirmación. */
    private void eliminarSuscripcion() {
        Suscripcion seleccionada = tblSuscripciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Seleccione en la tabla la suscripción que desea eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Desea eliminar la suscripción " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText(seleccionada.getTipo() + " de " + seleccionada.getCliente().getNombreCompleto()
                + ". Esta acción no se puede deshacer.");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            mostrarMensaje("Eliminación cancelada.");
            return;
        }

        try {
            dao.eliminar(seleccionada.getId());
            listarSuscripciones();
            mostrarMensaje("Suscripción " + seleccionada.getCodigo() + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    /** Comportamiento común (Renovable): suma un mes al vencimiento. Solo para suscripciones Activas. */
    private void renovarSuscripcion() {
        Suscripcion seleccionada = tblSuscripciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Seleccione en la tabla la suscripción que desea renovar.");
            return;
        }
        if (seleccionada.getEstado() != EstadoSuscripcion.ACTIVA) {
            mostrarMensaje("Estado: solo se pueden renovar las suscripciones Activas.");
            return;
        }
        try {
            seleccionada.renovarVencimiento();
            dao.actualizar(seleccionada);
            String codigo = seleccionada.getCodigo();
            String nuevaFecha = seleccionada.getFechaVencimiento().format(Suscripcion.FORMATO_FECHA);
            listarSuscripciones();
            mostrarMensaje("Suscripción " + codigo + " renovada. Nuevo vencimiento: " + nuevaFecha + ".");
        } catch (PersistenciaException e) {
            listarSuscripciones(); // se vuelve a leer para no mostrar un dato que no se guardó
            mostrarMensaje(e.getMessage());
        }
    }

    /** Comportamiento común (Renovable): muestra los datos, el costo y el descuento aplicado. */
    private void verDetalle() {
        Suscripcion seleccionada = tblSuscripciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Seleccione en la tabla la suscripción que desea ver.");
            return;
        }
        Alert detalle = new Alert(Alert.AlertType.INFORMATION);
        detalle.setTitle("Detalle de la suscripción");
        detalle.setHeaderText(seleccionada.getTipo() + " — " + seleccionada.getCodigo());
        detalle.setContentText(seleccionada.mostrarDatos());
        detalle.showAndWait();
    }

    // ------------------------------------------------------------------ apoyo

    private String formatearPesos(double valor) {
        return String.format(LOCALE_CL, "$%,.0f", valor);
    }

    /** Muestra un mensaje en la parte de abajo de la ventana. */
    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }
}
