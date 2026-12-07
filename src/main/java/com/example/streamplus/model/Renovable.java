package com.example.streamplus.model;

/**
 * Comportamiento común de todas las suscripciones (YouTube y Netflix):
 * renovar el vencimiento, informar el descuento aplicado y mostrar sus datos.
 */
public interface Renovable {

    /** Extiende la fecha de vencimiento un mes. */
    void renovarVencimiento();

    /** Texto con el descuento aplicado (en YouTube, si el plan es Estudiante). */
    String mostrarDescuento();

    /** Texto con todos los datos de la suscripción. */
    String mostrarDatos();
}
