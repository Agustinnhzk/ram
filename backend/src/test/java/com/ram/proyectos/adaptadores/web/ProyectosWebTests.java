package com.ram.proyectos.adaptadores.web;

import com.ram.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** La migración V21 corre, la tienda puede listar los proyectos de software y el sistema pide login. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ProyectosWebTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void laTiendaVeLaListaDeProyectos() throws Exception {
        mvc.perform(get("http://ram.localhost/api/publico/proyectos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void unProyectoQueNoExisteDa404() throws Exception {
        mvc.perform(get("http://ram.localhost/api/publico/proyectos/no-existe")).andExpect(status().isNotFound());
        mvc.perform(get("http://ram.localhost/api/publico/fotos/proyectos/00000000-0000-0000-0000-000000000000"))
                .andExpect(status().isNotFound());
    }

    @Test
    void sinLoginNoSeVenLosDelSistema() throws Exception {
        mvc.perform(get("http://ram.localhost/api/sistema/proyectos")).andExpect(status().isUnauthorized());
    }
}
