package com.example.streamplus.model;

/** Planes de YouTube y su costo mensual en pesos. */
public enum PlanYouTube {
    INDIVIDUAL("Individual", 5500),
    FAMILIAR("Familiar", 8500),
    PREMIUM("Premium", 11000),
    ESTUDIANTE("Estudiante", 4500);

    private final String etiqueta;
    private final double costoMensual;

    PlanYouTube(String etiqueta, double costoMensual) {
        this.etiqueta = etiqueta;
        this.costoMensual = costoMensual;
    }

    public double getCostoMensual() {
        return costoMensual;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
