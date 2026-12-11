package com.ram.trafico.adaptadores.web;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

/** Lo que evita que inflen los números: el límite por IP y los bots (ADR-021). */
class ProteccionDeEventosTest {

    private Instant ahora = Instant.parse("2026-12-02T15:00:00Z");
    private final Clock reloj = new Clock() {
        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zona) {
            return this;
        }

        @Override
        public Instant instant() {
            return ahora;
        }
    };

    @Test
    void hasta60PorMinutoPorIp_yDespuesSeRenueva() {
        LimitadorDeEventos limitador = new LimitadorDeEventos(reloj);
        for (int i = 0; i < LimitadorDeEventos.EVENTOS_POR_IP; i++) {
            assertThat(limitador.puedeRegistrar("1.1.1.1")).isTrue();
        }
        assertThat(limitador.puedeRegistrar("1.1.1.1")).isFalse();
        assertThat(limitador.puedeRegistrar("2.2.2.2")).isTrue();

        ahora = ahora.plus(Duration.ofSeconds(61));
        assertThat(limitador.puedeRegistrar("1.1.1.1")).isTrue();
    }

    @Test
    void elMismoEscaneoRepetidoEn10Minutos_cuentaUnaVez_sinGuardarLaIp() {
        EscaneosRepetidos repetidos = new EscaneosRepetidos(reloj);
        String celu = "Mozilla/5.0 (iPhone)";

        assertThat(repetidos.esNuevo("st-alarma", "1.1.1.1", celu)).isTrue();
        assertThat(repetidos.esNuevo("ST-ALARMA", "1.1.1.1", celu)).isFalse();
        assertThat(repetidos.esNuevo("mostrador", "1.1.1.1", celu)).isTrue();      // otro QR sí cuenta
        assertThat(repetidos.esNuevo("st-alarma", "1.1.1.1", "Mozilla/5.0 (Android)")).isTrue(); // otro celu en el mismo wifi
        assertThat(repetidos.esNuevo("st-alarma", "2.2.2.2", celu)).isTrue();

        ahora = ahora.plus(Duration.ofMinutes(9));
        assertThat(repetidos.esNuevo("st-alarma", "1.1.1.1", celu)).isFalse();
        ahora = ahora.plus(Duration.ofMinutes(2)); // 11 minutos después del primero: ya cuenta de nuevo
        assertThat(repetidos.esNuevo("st-alarma", "1.1.1.1", celu)).isTrue();
    }

    @Test
    void cadaDiaCambiaLaSal_yOlvidaTodo() {
        EscaneosRepetidos repetidos = new EscaneosRepetidos(reloj);
        repetidos.esNuevo("ig", "1.1.1.1", "x");
        assertThat(repetidos.recordados()).isEqualTo(1);

        ahora = ahora.plus(Duration.ofDays(1));
        assertThat(repetidos.esNuevo("ig", "1.1.1.1", "x")).isTrue();
        assertThat(repetidos.recordados()).isEqualTo(1);
    }

    @Test
    void reconoceBots_peroNoLosNavegadoresDeInstagramOFacebook() {
        assertThat(DeteccionDeBots.esBot("Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)")).isTrue();
        assertThat(DeteccionDeBots.esBot("facebookexternalhit/1.1")).isTrue();
        assertThat(DeteccionDeBots.esBot("WhatsApp/2.23.20.0 A")).isTrue();
        assertThat(DeteccionDeBots.esBot("Mozilla/5.0 HeadlessChrome/120.0")).isTrue();
        assertThat(DeteccionDeBots.esBot("curl/8.5.0")).isTrue();
        assertThat(DeteccionDeBots.esBot("")).isTrue();
        assertThat(DeteccionDeBots.esBot(null)).isTrue();

        assertThat(DeteccionDeBots.esBot("Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 Mobile/15E148 Instagram 300.0")).isFalse();
        assertThat(DeteccionDeBots.esBot("Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/120.0 Mobile Safari/537.36 [FBAN/FB4A;FBAV/440.0]")).isFalse();
        assertThat(DeteccionDeBots.esBot("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/131.0 Safari/537.36")).isFalse();
    }
}
