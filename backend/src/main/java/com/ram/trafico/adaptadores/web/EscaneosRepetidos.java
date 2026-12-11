package com.ram.trafico.adaptadores.web;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;

/**
 * El mismo escaneo repetido no suma (ADR-021): si la misma persona abre el mismo QR otra vez dentro de 10 minutos
 * (lo escaneó dos veces, volvió atrás, recargó), cuenta uno solo.
 *
 * <p>"La misma persona" sin guardar quién es: se recuerda una huella (SHA-256 de IP + navegador + código + una sal
 * al azar), no la IP. La sal vive solo en memoria y cambia cada día, así que la huella no sirve para reconocer a
 * nadie después ni se puede revertir probando IPs. Todo se pierde al reiniciar el backend, y está bien así.
 */
public class EscaneosRepetidos {

    static final Duration VENTANA = Duration.ofMinutes(10);
    static final Duration CAMBIO_DE_SAL = Duration.ofDays(1);
    private static final int LIMPIAR_CADA = 500;

    private final Clock reloj;
    private final SecureRandom azar = new SecureRandom();
    private final Map<String, Instant> ultimos = new HashMap<>();
    private byte[] sal;
    private Instant salDesde;
    private int operaciones;

    public EscaneosRepetidos(Clock reloj) {
        this.reloj = reloj;
        cambiarSal(reloj.instant());
    }

    /** true = es nuevo y hay que contarlo. Lo anota para los próximos 10 minutos. */
    public synchronized boolean esNuevo(String codigo, String ip, String agente) {
        Instant ahora = reloj.instant();
        if (!ahora.isBefore(salDesde.plus(CAMBIO_DE_SAL))) {
            cambiarSal(ahora); // con otra sal las huellas viejas ya no coinciden: se borran
        }
        if (++operaciones % LIMPIAR_CADA == 0) {
            ultimos.values().removeIf(cuando -> !cuando.plus(VENTANA).isAfter(ahora));
        }
        String huella = huella(codigo, ip, agente);
        Instant anterior = ultimos.get(huella);
        if (anterior != null && anterior.plus(VENTANA).isAfter(ahora)) {
            return false;
        }
        ultimos.put(huella, ahora);
        return true;
    }

    synchronized int recordados() {
        return ultimos.size();
    }

    private void cambiarSal(Instant ahora) {
        sal = new byte[16];
        azar.nextBytes(sal);
        salDesde = ahora;
        ultimos.clear();
    }

    private String huella(String codigo, String ip, String agente) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            sha.update(sal);
            String datos = (codigo == null ? "" : codigo.strip().toLowerCase(java.util.Locale.ROOT)) + "\n" + ip + "\n" + agente;
            return HexFormat.of().formatHex(sha.digest(datos.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("La JVM no tiene SHA-256", e);
        }
    }
}
