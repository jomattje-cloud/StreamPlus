package com.example.streamplus.bbdd;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Centraliza los datos de conexión a MySQL/MariaDB de XAMPP. */
public final class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/stream_plus";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD() {
        // Clase de utilidad: no necesita instancias.
    }

    /** Entrega una conexión abierta. Quien la usa debe cerrarla (try-with-resources). */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
