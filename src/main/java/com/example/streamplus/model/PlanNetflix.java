package com.example.streamplus.model;

/** Planes de Netflix y su costo mensual en pesos. */
public enum PlanNetflix {
    ESTANDAR_CON_ANUNCIOS("Estándar con anuncios", 5490),
    ESTANDAR("Estándar", 8990),
    PREMIUM("Premium", 11990);

    private final String etiqueta;
    private final double costoMensual;

    PlanNetflix(String etiqueta, double costoMensual) {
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
