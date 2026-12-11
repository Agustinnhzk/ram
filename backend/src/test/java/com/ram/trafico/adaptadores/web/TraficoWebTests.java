package com.ram.trafico.adaptadores.web;

import com.ram.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** La migración V20 corre con los códigos de RAM, los públicos andan sin CSRF y el sistema pide login. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class TraficoWebTests {

    private static final String CELULAR = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) Mobile/15E148";

    @Autowired
    private MockMvc mvc;

    @Test
    void losCodigosDeRamExisten_yBlancoAbreWhatsApp() throws Exception {
        mvc.perform(get("http://ram.localhost/api/publico/trafico/qr/blanco"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.destino").value(org.hamcrest.Matchers.startsWith("https://wa.me/5493417847613?text=")));
        for (String codigo : new String[] {"mostrador", "st-alarma", "st-promo", "ig", "wa"}) {
            mvc.perform(post("http://ram.localhost/api/publico/trafico/qr/" + codigo).header("User-Agent", CELULAR))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.destino").value("/"));
        }
        mvc.perform(post("http://ram.localhost/api/publico/trafico/qr/no-existe")).andExpect(status().isNotFound());
    }

    @Test
    void unEventoValidoSeRegistraSinCsrf_yUnoRaroDa400() throws Exception {
        mvc.perform(post("http://ram.localhost/api/publico/trafico/eventos").header("User-Agent", CELULAR)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"tipo\":\"VISITA\",\"fuente\":\"google\",\"pagina\":\"/\"}"))
                .andExpect(status().isNoContent());
        mvc.perform(post("http://ram.localhost/api/publico/trafico/eventos").header("User-Agent", CELULAR)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"tipo\":\"VISITA\",\"fuente\":\"<b>\",\"pagina\":\"/\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void sinLoginNoSeVenLosDelSistema() throws Exception {
        mvc.perform(get("http://ram.localhost/api/sistema/trafico/codigos-qr")).andExpect(status().isUnauthorized());
        mvc.perform(get("http://ram.localhost/api/sistema/trafico/resumen?desde=2026-12-01&hasta=2026-12-10"))
                .andExpect(status().isUnauthorized());
    }
}
