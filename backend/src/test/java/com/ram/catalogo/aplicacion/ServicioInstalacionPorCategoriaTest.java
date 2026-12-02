package com.ram.catalogo.aplicacion;

import com.ram.catalogo.Condicion;
import com.ram.catalogo.Cuestionario;
import com.ram.catalogo.DatosInstalacion;
import com.ram.catalogo.DatosTecnicos;
import com.ram.catalogo.FichaDeProducto;
import com.ram.catalogo.SinPermisoException;
import com.ram.catalogo.TipoComponente;
import com.ram.catalogo.TipoRam;
import com.ram.catalogo.dominio.Categoria;
import com.ram.usuarios.Rol;
import com.ram.usuarios.TipoDeCuenta;
import com.ram.usuarios.UsuarioAutenticado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** "Quiero la instalación" (ADR-020) y DDR3 en los componentes. */
class ServicioInstalacionPorCategoriaTest {

    private final CatalogoEnMemoria catalogo = new CatalogoEnMemoria();
    private final InstalacionesEnMemoria instalaciones = new InstalacionesEnMemoria();
    private UsuarioAutenticado logueado = usuario(Rol.DUENO);
    private ServicioInstalacionPorCategoria servicio;
    private final UUID camaras = UUID.randomUUID();

    @BeforeEach
    void preparar() {
        catalogo.agregar(new Categoria(camaras, "camaras", "Cámaras", true));
        catalogo.agregar(new Categoria(UUID.randomUUID(), "alarmas", "Alarmas", true));
        catalogo.agregar(new Categoria(UUID.randomUUID(), "notebooks", "Notebooks", false));
        servicio = new ServicioInstalacionPorCategoria(catalogo, instalaciones, () -> Optional.ofNullable(logueado));
        instalaciones.guardar(camaras, new InstalacionPorCategoriaRepositorio.Configuracion(Cuestionario.CAMARAS, 45_000L));
    }

    @Test
    void soloLasCategoriasQueSeInstalan_yLasNoConfiguradasConPreguntasGenerales() {
        List<DatosInstalacion> todas = servicio.todas();

        assertThat(todas).extracting(DatosInstalacion::categoria).containsExactly("camaras", "alarmas");
        assertThat(todas.get(0).cuestionario()).isEqualTo(Cuestionario.CAMARAS);
        assertThat(todas.get(0).desde()).isEqualTo(45_000L);
        assertThat(todas.get(1).cuestionario()).isEqualTo(Cuestionario.GENERAL);
        assertThat(todas.get(1).desde()).isNull();
    }

    @Test
    void elDuenoEligeLasPreguntasYElPrecioDeReferencia_oLoSaca() {
        servicio.configurar("alarmas", Cuestionario.ALARMAS, 60_000L);
        servicio.configurar("camaras", Cuestionario.CAMARAS_Y_ALARMAS, null);

        assertThat(servicio.todas()).extracting(DatosInstalacion::cuestionario)
                .containsExactly(Cuestionario.CAMARAS_Y_ALARMAS, Cuestionario.ALARMAS);
        assertThat(servicio.todas().get(0).desde()).isNull();
        assertThat(servicio.todas().get(1).desde()).isEqualTo(60_000L);
    }

    @Test
    void validaCategoriaPreguntasYPrecio() {
        assertThatThrownBy(() -> servicio.configurar("notebooks", Cuestionario.GENERAL, null)).hasMessageContaining("no se instala");
        assertThatThrownBy(() -> servicio.configurar("no-existe", Cuestionario.GENERAL, null)).hasMessageContaining("No existe");
        assertThatThrownBy(() -> servicio.configurar("alarmas", null, null)).hasMessageContaining("preguntas");
        assertThatThrownBy(() -> servicio.configurar("alarmas", Cuestionario.ALARMAS, -1L)).hasMessageContaining("precio");
        assertThatThrownBy(() -> servicio.configurar("alarmas", Cuestionario.ALARMAS, 500_000_000L)).hasMessageContaining("precio");
    }

    @Test
    void soloElDuenoLaConfigura() {
        logueado = usuario(Rol.MOSTRADOR);
        assertThatThrownBy(() -> servicio.configurar("alarmas", Cuestionario.ALARMAS, null)).isInstanceOf(SinPermisoException.class);
    }

    @Test
    void mothersYMemoriasAceptanDdr3() {
        catalogo.agregar(new Categoria(UUID.randomUUID(), "componentes", "Componentes", false));
        ServicioCatalogo carga = new ServicioCatalogo(catalogo, catalogo, catalogo, () -> Optional.ofNullable(logueado),
                Clock.fixed(Instant.parse("2026-12-02T15:00:00Z"), ZoneOffset.UTC), ZoneId.of("America/Argentina/Buenos_Aires"));

        carga.crearProducto(new FichaDeProducto("Memoria 8 GB DDR3", "componentes", Condicion.REACONDICIONADO, "", "", List.of(), 3,
                false, new DatosTecnicos(TipoComponente.RAM, null, TipoRam.DDR3, null, List.of(), null, null, false)), 15_000L);

        assertThat(carga.componentes()).singleElement()
                .satisfies(c -> assertThat(c.tecnicos().tipoRam()).isEqualTo(TipoRam.DDR3));
    }

    private static UsuarioAutenticado usuario(Rol rol) {
        return new UsuarioAutenticado(UUID.randomUUID(), UUID.randomUUID(), "X", TipoDeCuenta.PERSONAL, rol);
    }

    static final class InstalacionesEnMemoria implements InstalacionPorCategoriaRepositorio {

        private final Map<UUID, Configuracion> configuradas = new HashMap<>();

        @Override
        public Map<UUID, Configuracion> todas() {
            return Map.copyOf(configuradas);
        }

        @Override
        public void guardar(UUID categoriaId, Configuracion configuracion) {
            configuradas.put(categoriaId, configuracion);
        }
    }
}
