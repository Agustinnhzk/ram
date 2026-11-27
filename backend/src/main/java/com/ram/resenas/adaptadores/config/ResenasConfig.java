package com.ram.resenas.adaptadores.config;

import com.ram.resenas.Resenas;
import com.ram.resenas.aplicacion.ResenasRepositorio;
import com.ram.resenas.aplicacion.ServicioResenas;
import com.ram.usuarios.SesionActual;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
class ResenasConfig {

    @Bean
    Resenas resenas(ResenasRepositorio repositorio, SesionActual sesion, PlatformTransactionManager transacciones) {
        TransactionTemplate escritura = new TransactionTemplate(transacciones);
        TransactionTemplate lectura = new TransactionTemplate(transacciones);
        lectura.setReadOnly(true);
        return new ResenasTransaccional(new ServicioResenas(repositorio, sesion, Clock.systemUTC(),
                ZoneId.of("America/Argentina/Buenos_Aires")), escritura, lectura);
    }
}
