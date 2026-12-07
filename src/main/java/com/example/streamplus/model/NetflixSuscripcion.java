package com.example.streamplus.model;

import java.time.LocalDate;

/**
 * Suscripción de Netflix.
 * <p>
 * Costo mensual: Estándar con anuncios $5.490, Estándar $8.990, Premium $11.990.
 */
public class NetflixSuscripcion extends Suscripcion {

    public static final String TIPO = "Netflix";
    public static final int MIN_PANTALLAS = 1;
    public static final int MAX_PANTALLAS = 4;

    // atributos propios
    private PlanNetflix plan;
    private int pantallasSimultaneas;
    private CalidadImagen calidad;

    // constructor
    public NetflixSuscripcion(String codigo, Cliente cliente, String nombreUsuario, String correo,
                              LocalDate fechaContratacion, PlanNetflix plan, int pantallasSimultaneas,
                              CalidadImagen calidad) {
        super(codigo, cliente, nombreUsuario, correo, fechaContratacion);
        setPlan(plan);
        setPantallasSimultaneas(pantallasSimultaneas);
        setCalidad(calidad);
    }

    // Getters and setters
    public PlanNetflix getPlan() {
        return plan;
    }

    public void setPlan(PlanNetflix plan) {
        if (plan == null) {
            throw new IllegalArgumentException("Debe seleccionar el plan de Netflix.");
        }
        this.plan = plan;
    }

    public int getPantallasSimultaneas() {
        return pantallasSimultaneas;
    }

    public void setPantallasSimultaneas(int pantallasSimultaneas) {
        if (pantallasSimultaneas < MIN_PANTALLAS || pantallasSimultaneas > MAX_PANTALLAS) {
            throw new IllegalArgumentException("Las pantallas simultáneas deben estar entre 1 y 4.");
        }
        this.pantallasSimultaneas = pantallasSimultaneas;
    }

    public CalidadImagen getCalidad() {
        return calidad;
    }

    public void setCalidad(CalidadImagen calidad) {
        if (calidad == null) {
            throw new IllegalArgumentException("Debe seleccionar la calidad de imagen.");
        }
        this.calidad = calidad;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetallePlan() {
        return plan + " · " + pantallasSimultaneas + " pantalla(s) · " + calidad;
    }

    @Override
    public double calcularCostoMensual() {
        return plan.getCostoMensual();
    }

    @Override
    public String mostrarDescuento() {
        return "Sin descuento";
    }

    @Override
    public String mostrarDatos() {
        return "Plataforma: " + TIPO + "\n" + datosComunes()
                + "Plan: " + plan + "\n"
                + "Pantallas simultáneas: " + pantallasSimultaneas + "\n"
                + "Calidad de imagen: " + calidad + "\n"
                + "Costo mensual: " + pesos(calcularCostoMensual()) + "\n"
                + mostrarDescuento();
    }
}
