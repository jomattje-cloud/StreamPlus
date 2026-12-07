package com.example.streamplus.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Datos comunes de todas las suscripciones de StreamPlus.
 * <p>
 * El código (SUS + 5 dígitos) identifica a la suscripción. Al crearla queda en estado
 * Pendiente y con vencimiento un mes después de la contratación.
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException.
 */
public abstract class Suscripcion implements Renovable {

    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    // atributos
    private int id;
    private String codigo;
    private Cliente cliente;
    private String nombreUsuario;
    private String correo;
    private LocalDate fechaContratacion;
    private LocalDate fechaVencimiento;
    private EstadoSuscripcion estado;

    // constructor
    protected Suscripcion(String codigo, Cliente cliente, String nombreUsuario, String correo,
                          LocalDate fechaContratacion) {
        setCodigo(codigo);
        setCliente(cliente);
        setNombreUsuario(nombreUsuario);
        setCorreo(correo);
        setFechaContratacion(fechaContratacion);
        this.fechaVencimiento = fechaContratacion.plusMonths(1);
        this.estado = EstadoSuscripcion.PENDIENTE;
    }

    // Getters and setters

    /** @return identificador (0 si aún no ha sido almacenada). */
    public int getId() {
        return id;
    }

    /** @param id identificador asignado por la base de datos (no negativo). */
    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = Validaciones.codigo(codigo);
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe seleccionar un cliente.");
        }
        this.cliente = cliente;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = Validaciones.textoObligatorio(nombreUsuario, "El nombre del usuario no puede estar vacío.");
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = Validaciones.correo(correo);
    }

    public LocalDate getFechaContratacion() {
        return fechaContratacion;
    }

    public void setFechaContratacion(LocalDate fechaContratacion) {
        if (fechaContratacion == null) {
            throw new IllegalArgumentException("Debe indicar la fecha de contratación.");
        }
        this.fechaContratacion = fechaContratacion;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        if (fechaVencimiento == null || fechaVencimiento.isBefore(fechaContratacion)) {
            throw new IllegalArgumentException("La fecha de vencimiento no puede ser anterior a la contratación.");
        }
        this.fechaVencimiento = fechaVencimiento;
    }

    public EstadoSuscripcion getEstado() {
        return estado;
    }

    public void setEstado(EstadoSuscripcion estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Debe seleccionar el estado de la suscripción.");
        }
        this.estado = estado;
    }

    /** @return plataforma: "YouTube" o "Netflix". */
    public abstract String getTipo();

    /** @return descripción corta del plan y sus datos propios (para la tabla). */
    public abstract String getDetallePlan();

    /** @return costo mensual de la suscripción, en pesos. */
    public abstract double calcularCostoMensual();

    @Override
    public void renovarVencimiento() {
        fechaVencimiento = fechaVencimiento.plusMonths(1);
    }

    /** Líneas de datos comunes, usadas por mostrarDatos() de cada tipo. */
    protected String datosComunes() {
        return "Código: " + codigo + "\n"
                + "Cliente: " + cliente + "\n"
                + "Usuario: " + nombreUsuario + "\n"
                + "Correo: " + correo + "\n"
                + "Fecha de contratación: " + fechaContratacion.format(FORMATO_FECHA) + "\n"
                + "Fecha de vencimiento: " + fechaVencimiento.format(FORMATO_FECHA) + "\n"
                + "Estado: " + estado + "\n";
    }

    /** 5500 -> "$5.500" */
    protected static String pesos(double valor) {
        return String.format(LOCALE_CL, "$%,.0f", valor);
    }
}
