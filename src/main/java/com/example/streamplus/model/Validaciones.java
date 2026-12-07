package com.example.streamplus.model;

import java.util.regex.Pattern;

/** Validaciones compartidas por las clases del modelo. Lanzan IllegalArgumentException con el motivo. */
final class Validaciones {

    private static final Pattern CODIGO = Pattern.compile("^SUS\\d{5}$");
    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern RUT = Pattern.compile("^\\d{7,8}-[\\dK]$");
    private static final Pattern TELEFONO = Pattern.compile("^\\d{9}$");

    private Validaciones() {
    }

    static String textoObligatorio(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }
        return valor.trim();
    }

    /** Código de suscripción: SUS + 5 dígitos (ej: SUS12345). */
    static String codigo(String valor) {
        String v = textoObligatorio(valor, "El código de suscripción no puede estar vacío.").toUpperCase();
        if (!CODIGO.matcher(v).matches()) {
            throw new IllegalArgumentException("El código debe ser SUS seguido de 5 dígitos (ej: SUS12345).");
        }
        return v;
    }

    static String correo(String valor) {
        String v = textoObligatorio(valor, "El correo electrónico no puede estar vacío.");
        if (!CORREO.matcher(v).matches()) {
            throw new IllegalArgumentException("El correo electrónico no es válido.");
        }
        return v;
    }

    /** Teléfono de exactamente 9 dígitos. */
    static String telefono(String valor) {
        String v = textoObligatorio(valor, "El teléfono no puede estar vacío.");
        if (!TELEFONO.matcher(v).matches()) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        return v;
    }

    /** RUT sin puntos y con guion (ej: 12345678-9). La "K" se guarda en mayúscula. */
    static String rut(String valor) {
        String v = textoObligatorio(valor, "El RUT no puede estar vacío.").toUpperCase();
        if (!RUT.matcher(v).matches()) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-9 (sin puntos y con guion).");
        }
        return v;
    }
}
