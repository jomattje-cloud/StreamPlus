package com.example.streamplus.bbdd;

import java.sql.SQLException;

/**
 * Convierte un SQLException de MySQL en una PersistenciaException con un mensaje claro
 * (qué operación falló y por qué), para que la ventana lo muestre sin cerrarse.
 */
public final class ErroresBD {

    private ErroresBD() {
        // Clase de utilidad: no necesita instancias.
    }

    /**
     * @param e                excepción original de JDBC
     * @param operacion        qué se intentaba hacer, ej: "registrar la suscripción"
     * @param mensajeDuplicado mensaje si el dato viola un UNIQUE (ej: "Ya existe un cliente con el RUT ..."),
     *                         o null si la operación no puede duplicar datos
     */
    public static PersistenciaException traducir(SQLException e, String operacion, String mensajeDuplicado) {
        String estado = e.getSQLState() == null ? "" : e.getSQLState();
        int codigo = e.getErrorCode();

        if (estado.startsWith("08")) { // 08xxx = problemas de conexión (MySQL apagado, puerto incorrecto)
            return new PersistenciaException(
                    "No hay conexión con la base de datos. Inicie MySQL en XAMPP e intente nuevamente.", e);
        }
        if (codigo == 1049) { // Unknown database
            return new PersistenciaException(
                    "No existe la base de datos stream_plus. Ejecute scripts/streamplus_mysql.sql en phpMyAdmin.", e);
        }
        if (codigo == 1045) { // Access denied
            return new PersistenciaException(
                    "MySQL rechazó el usuario o la clave. Revise los datos de ConexionBD.", e);
        }
        if (codigo == 1062 && mensajeDuplicado != null) { // Duplicate entry (UNIQUE)
            return new PersistenciaException(mensajeDuplicado, e);
        }
        if (codigo == 1451) { // FK: hay filas que dependen de esta
            return new PersistenciaException(
                    "No fue posible " + operacion + ": el registro tiene datos asociados.", e);
        }
        if (codigo == 3819 || codigo == 4025) { // CHECK violado (MySQL / MariaDB)
            return new PersistenciaException(
                    "No fue posible " + operacion + ": los datos no cumplen las restricciones de la base de datos.", e);
        }
        return new PersistenciaException("No fue posible " + operacion + " en la base de datos.", e);
    }
}
