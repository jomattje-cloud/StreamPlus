package com.example.streamplus.dao;

import com.example.streamplus.bbdd.PersistenciaException;
import com.example.streamplus.model.Suscripcion;

import java.util.List;

public interface SuscripcionDAO {

    /** @return todas las suscripciones, cada una como YouTubeSuscripcion o NetflixSuscripcion. */
    List<Suscripcion> obtenerTodos() throws PersistenciaException;

    /** @return cuántas suscripciones del cliente no están Canceladas (regla del máximo de 3). */
    int contarVigentesPorCliente(int idCliente) throws PersistenciaException;

    /** @return true si ya existe una suscripción con ese código (ficha C5: sin duplicados). */
    boolean existeCodigo(String codigo) throws PersistenciaException;

    void insertar(Suscripcion suscripcion) throws PersistenciaException;

    void actualizar(Suscripcion suscripcion) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
