package com.example.streamplus.model;

/** Calidad de imagen de Netflix. La etiqueta ("HD" o "4K") es lo que se guarda en la base de datos. */
public enum CalidadImagen {
    HD("HD"),
    UHD_4K("4K");

    private final String etiqueta;

    CalidadImagen(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static CalidadImagen desdeEtiqueta(String etiqueta) {
        for (CalidadImagen c : values()) {
            if (c.etiqueta.equals(etiqueta)) {
                return c;
            }
        }
        throw new IllegalArgumentException("Calidad de imagen desconocida: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
