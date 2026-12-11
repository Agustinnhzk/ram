package com.ram.proyectos.dominio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Las tecnologías de un proyecto ("Next.js", "Spring Boot"): sin repetidas ni vacías, hasta 12. */
public final class Tecnologias {

    static final int MAXIMAS = 12;
    static final int LARGO_MAXIMO = 30;

    private Tecnologias() {
    }

    public static List<String> limpiar(List<String> lista) {
        Map<String, String> unicas = new LinkedHashMap<>();
        for (String t : lista == null ? List.<String>of() : lista) {
            String limpia = t == null ? "" : t.strip().replaceAll("\\s+", " ");
            if (limpia.isEmpty()) {
                continue;
            }
            if (limpia.length() > LARGO_MAXIMO || limpia.contains(",")) {
                throw new IllegalArgumentException("Cada tecnología puede tener hasta " + LARGO_MAXIMO + " caracteres, sin comas");
            }
            unicas.putIfAbsent(limpia.toLowerCase(Locale.ROOT), limpia);
        }
        if (unicas.size() > MAXIMAS) {
            throw new IllegalArgumentException("Poné hasta " + MAXIMAS + " tecnologías: las principales");
        }
        return List.copyOf(new ArrayList<>(unicas.values()));
    }

    /** Para la base: "Next.js,Spring Boot". */
    public static String unir(List<String> tecnologias) {
        return String.join(",", tecnologias);
    }

    public static List<String> separar(String texto) {
        return texto == null || texto.isBlank() ? List.of() : List.of(texto.split(","));
    }
}
