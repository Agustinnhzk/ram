package com.ram.trafico;

import java.util.List;

/** El tráfico de un rango de fechas: una fila por fuente (de la que más gente trajo a la que menos) y el total. */
public record ResumenDeTrafico(List<Fila> fuentes, Fila total) {

    /**
     * @param visitas  llegadas a la web
     * @param escaneos llegadas por un QR o link corto
     */
    public record Fila(String fuente, long visitas, long escaneos, long clicsWhatsapp) {

        public long llegadas() {
            return visitas + escaneos;
        }

        /** Clics de WhatsApp sobre llegadas, de 0 a 100 (con un decimal). Sin llegadas: 0. */
        public double conversion() {
            return llegadas() == 0 ? 0 : Math.round(clicsWhatsapp * 1000.0 / llegadas()) / 10.0;
        }
    }
}
