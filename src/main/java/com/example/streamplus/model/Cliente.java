package com.example.streamplus.model;

import java.util.Objects;

/**
 * Cliente de StreamPlus. Un cliente puede tener varias suscripciones,
 * pero no más de MAX_SUSCRIPCIONES (se controla al registrar).
 * <p>
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException.
 */
public class Cliente {

    public static final int MAX_SUSCRIPCIONES = 3;

    // atributos
    private int id;
    private String rut;
    private String nombreCompleto;
    private String correo;
    private String telefono;

    // constructor
    public Cliente(String rut, String nombreCompleto, String correo, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setCorreo(correo);
        setTelefono(telefono);
    }

    // Getters and setters

    /** @return identificador (0 si aún no ha sido almacenado). */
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

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = Validaciones.rut(rut);
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = Validaciones.textoObligatorio(nombreCompleto, "El nombre completo no puede estar vacío.");
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = Validaciones.correo(correo);
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = Validaciones.telefono(telefono);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente otro)) return false;
        return rut.equals(otro.rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
