package com.example.streamplus.model;

import java.time.LocalDate;

/**
 * Suscripción de YouTube.
 * <p>
 * Costo mensual: Individual $5.500, Familiar $8.500, Premium $11.000, Estudiante $4.500.
 */
public class YouTubeSuscripcion extends Suscripcion {

    public static final String TIPO = "YouTube";
    public static final int MIN_USUARIOS = 1;
    public static final int MAX_USUARIOS = 6;

    // atributos propios
    private PlanYouTube plan;
    private int cantidadUsuarios;
    private boolean accesoYouTubeMusic;

    // constructor
    public YouTubeSuscripcion(String codigo, Cliente cliente, String nombreUsuario, String correo,
                              LocalDate fechaContratacion, PlanYouTube plan, int cantidadUsuarios,
                              boolean accesoYouTubeMusic) {
        super(codigo, cliente, nombreUsuario, correo, fechaContratacion);
        setPlan(plan);
        setCantidadUsuarios(cantidadUsuarios);
        this.accesoYouTubeMusic = accesoYouTubeMusic;
    }

    // Getters and setters
    public PlanYouTube getPlan() {
        return plan;
    }

    public void setPlan(PlanYouTube plan) {
        if (plan == null) {
            throw new IllegalArgumentException("Debe seleccionar el plan de YouTube.");
        }
        this.plan = plan;
    }

    public int getCantidadUsuarios() {
        return cantidadUsuarios;
    }

    public void setCantidadUsuarios(int cantidadUsuarios) {
        if (cantidadUsuarios < MIN_USUARIOS || cantidadUsuarios > MAX_USUARIOS) {
            throw new IllegalArgumentException("La cantidad de usuarios debe estar entre 1 y 6.");
        }
        this.cantidadUsuarios = cantidadUsuarios;
    }

    public boolean isAccesoYouTubeMusic() {
        return accesoYouTubeMusic;
    }

    public void setAccesoYouTubeMusic(boolean accesoYouTubeMusic) {
        this.accesoYouTubeMusic = accesoYouTubeMusic;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetallePlan() {
        return plan + " · " + cantidadUsuarios + " usuario(s) · Music: " + (accesoYouTubeMusic ? "Sí" : "No");
    }

    @Override
    public double calcularCostoMensual() {
        return plan.getCostoMensual();
    }

    @Override
    public String mostrarDescuento() {
        if (plan == PlanYouTube.ESTUDIANTE) {
            double descuento = PlanYouTube.INDIVIDUAL.getCostoMensual() - plan.getCostoMensual();
            return "Descuento estudiante aplicado: " + pesos(descuento)
                    + " (plan Individual " + pesos(PlanYouTube.INDIVIDUAL.getCostoMensual())
                    + " → Estudiante " + pesos(plan.getCostoMensual()) + ")";
        }
        return "Sin descuento";
    }

    @Override
    public String mostrarDatos() {
        return "Plataforma: " + TIPO + "\n" + datosComunes()
                + "Plan: " + plan + "\n"
                + "Cantidad de usuarios: " + cantidadUsuarios + "\n"
                + "Acceso a YouTube Music: " + (accesoYouTubeMusic ? "Sí" : "No") + "\n"
                + "Costo mensual: " + pesos(calcularCostoMensual()) + "\n"
                + mostrarDescuento();
    }
}
