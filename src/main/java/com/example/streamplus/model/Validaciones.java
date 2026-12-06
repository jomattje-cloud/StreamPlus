package com.example.streamplus.model;

import java.time.LocalDate;
import java.util.regex.Pattern;

public final class Validaciones {
    private static final Pattern CODIGO = Pattern.compile("^SUS\\d{5}$");
    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern RUT = Pattern.compile("^\\d{7,8}-[\\dK]$");
    private static final Pattern TELEFONO = Pattern.compile("^\\d{9}$");
    private static final Pattern NOMBRE = Pattern.compile("^\\p{L}[\\p{L} .'-]*$");

    private Validaciones() {
    }

    public static String textoObligatorio(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }
        return valor.trim();
    }

    public static String codigo(String valor) {
        String v = textoObligatorio(valor, "El código de suscripción es obligatorio.").toUpperCase();
        if (!CODIGO.matcher(v).matches()) {
            throw new IllegalArgumentException("El código debe ser SUS seguido de 5 dígitos (ej: SUS12345).");
        }
        return v;
    }

    public static String correo(String valor) {
        String v = textoObligatorio(valor, "El correo electrónico es obligatorio.");
        if (v.length() > 100 || !CORREO.matcher(v).matches()) {
            throw new IllegalArgumentException("El correo electrónico no es válido (ej: nombre@dominio.cl).");
        }
        return v;
    }

    public static String telefono(String valor) {
        String v = textoObligatorio(valor, "El teléfono es obligatorio.");
        if (!TELEFONO.matcher(v).matches()) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        return v;
    }

    public static String rut(String valor) {
        String v = textoObligatorio(valor, "El RUT es obligatorio.").replace(".", "").replace(" ", "").toUpperCase();
        if (!RUT.matcher(v).matches()) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-9 (con guion).");
        }
        String cuerpo = v.substring(0, v.length() - 2);
        char dv = v.charAt(v.length() - 1);
        if (calcularDigitoVerificador(cuerpo) != dv) {
            throw new IllegalArgumentException("El RUT no es válido: el dígito verificador no corresponde.");
        }
        return v;
    }

    public static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return (char) ('0' + resto);
    }

    public static String nombreCompleto(String valor) {
        String v = textoObligatorio(valor, "El nombre completo es obligatorio.").replaceAll("\\s+", " ");
        if (v.length() > 100 || !NOMBRE.matcher(v).matches() || v.split(" ").length < 2) {
            throw new IllegalArgumentException("Ingrese el nombre completo (nombre y apellido, solo letras).");
        }
        return v;
    }

    public static String nombreUsuario(String valor) {
        String v = textoObligatorio(valor, "El nombre del usuario es obligatorio.");
        if (v.length() > 100) {
            throw new IllegalArgumentException("El nombre del usuario no puede superar los 100 caracteres.");
        }
        return v;
    }

    public static LocalDate fechaContratacion(LocalDate valor) {
        if (valor == null) {
            throw new IllegalArgumentException("La fecha de contratación es obligatoria.");
        }
        if (valor.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de contratación no puede ser futura.");
        }
        return valor;
    }

}
