package com.example.streamplus.model;

/** Estados de una suscripción, en el orden de la ficha. El id coincide con la tabla estado_suscripcion. */
public enum EstadoSuscripcion {
    PENDIENTE(1, "Pendiente"),
    ACTIVA(2, "Activa"),
    SUSPENDIDA(3, "Suspendida"),
    CANCELADA(4, "Cancelada");

    private final int id;
    private final String etiqueta;

    EstadoSuscripcion(int id, String etiqueta) {
        this.id = id;
        this.etiqueta = etiqueta;
    }

    public int getId() {
        return id;
    }

    public static EstadoSuscripcion desdeId(int id) {
        for (EstadoSuscripcion e : values()) {
            if (e.id == id) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado de suscripción desconocido: " + id);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
