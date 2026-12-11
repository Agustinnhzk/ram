package com.ram.trafico.adaptadores.config;

import com.ram.trafico.Trafico;
import com.ram.trafico.adaptadores.web.EscaneosRepetidos;
import com.ram.trafico.adaptadores.web.LimitadorDeEventos;
import com.ram.trafico.aplicacion.CodigosQrRepositorio;
import com.ram.trafico.aplicacion.ServicioTrafico;
import com.ram.trafico.aplicacion.TraficoRepositorio;
import com.ram.usuarios.SesionActual;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
class TraficoConfig {

    @Bean
    Trafico trafico(TraficoRepositorio eventos, CodigosQrRepositorio codigos, SesionActual sesion,
                    PlatformTransactionManager transacciones) {
        TransactionTemplate escritura = new TransactionTemplate(transacciones);
        TransactionTemplate lectura = new TransactionTemplate(transacciones);
        lectura.setReadOnly(true);
        return new TraficoTransaccional(new ServicioTrafico(eventos, codigos, sesion, Clock.systemUTC(),
                ZoneId.of("America/Argentina/Buenos_Aires")), escritura, lectura);
    }

    @Bean
    EscaneosRepetidos escaneosRepetidos() {
        return new EscaneosRepetidos(Clock.systemUTC());
    }

    @Bean
    LimitadorDeEventos limitadorDeEventos() {
        return new LimitadorDeEventos(Clock.systemUTC());
    }
}
