package com.ram.proyectos.adaptadores.config;

import com.ram.proyectos.Proyectos;
import com.ram.proyectos.aplicacion.ServicioProyectos;
import com.ram.proyectos.aplicacion.ProyectosRepositorio;
import com.ram.usuarios.SesionActual;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
class ProyectosConfig {

    @Bean
    Proyectos proyectos(ProyectosRepositorio repositorio, SesionActual sesion, PlatformTransactionManager transacciones) {
        TransactionTemplate escritura = new TransactionTemplate(transacciones);
        TransactionTemplate lectura = new TransactionTemplate(transacciones);
        lectura.setReadOnly(true);
        return new ProyectosTransaccional(new ServicioProyectos(repositorio, sesion, Clock.systemUTC(),
                ZoneId.of("America/Argentina/Buenos_Aires")), escritura, lectura);
    }
}
