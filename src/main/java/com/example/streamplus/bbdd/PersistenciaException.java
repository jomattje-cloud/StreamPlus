package com.example.streamplus.bbdd;

/** Error de acceso o persistencia de datos. Su mensaje se muestra en el área de mensajes. */
public class PersistenciaException extends Exception {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
