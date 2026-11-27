package com.ram.catalogo.aplicacion;

import com.ram.catalogo.Condicion;
import com.ram.catalogo.DatosModeloDePc;
import com.ram.catalogo.DatosTecnicos;
import com.ram.catalogo.FichaDeModeloDePc;
import com.ram.catalogo.FichaDeProducto;
import com.ram.catalogo.ModeloDePcNoEncontradoException;
import com.ram.catalogo.ProductoId;
import com.ram.catalogo.SinPermisoException;
import com.ram.catalogo.TipoComponente;
import com.ram.catalogo.dominio.Categoria;
import com.ram.catalogo.dominio.ModeloDePc;
import com.ram.usuarios.Rol;
import com.ram.usuarios.TipoDeCuenta;
import com.ram.usuarios.UsuarioAutenticado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Las PC prearmadas de Armá tu PC (ADR-019): se editan desde el sistema con componentes del catálogo. */
class ServicioModelosDePcTest {

    private final CatalogoEnMemoria catalogoEnMemoria = new CatalogoEnMemoria();
    private final ModelosEnMemoria modelos = new ModelosEnMemoria();
    private UsuarioAutenticado logueado = usuario(Rol.DUENO);
    private ServicioCatalogo catalogo;
    private ServicioModelosDePc servicio;

    private ProductoId cpu;
    private ProductoId gpu;
    private ProductoId gabinete;
    private ProductoId camara;

    @BeforeEach
    void preparar() {
        catalogoEnMemoria.agregar(new Categoria(UUID.randomUUID(), "componentes", "Componentes", false));
        catalogoEnMemoria.agregar(new Categoria(UUID.randomUUID(), "camaras", "Cámaras", true));
        catalogo = new ServicioCatalogo(catalogoEnMemoria, catalogoEnMemoria, catalogoEnMemoria, () -> Optional.ofNullable(logueado),
                Clock.fixed(Instant.parse("2026-11-26T15:00:00Z"), ZoneOffset.UTC), ZoneId.of("America/Argentina/Buenos_Aires"));
        servicio = new ServicioModelosDePc(modelos, catalogo, () -> Optional.ofNullable(logueado));

        cpu = catalogo.crearProducto(componente("Ryzen 5 5600G",
                new DatosTecnicos(TipoComponente.CPU, "AM4", null, null, List.of(), 65, null, true)), 180_000L);
        gpu = catalogo.crearProducto(componente("RTX 3050",
                new DatosTecnicos(TipoComponente.GPU, null, null, null, List.of(), 130, null, false)), 350_000L);
        gabinete = catalogo.crearProducto(componente("Gabinete mATX",
                new DatosTecnicos(TipoComponente.GABINETE, null, null, null, List.of(com.ram.catalogo.FormatoMother.MATX), null, null, false)), 60_000L);
        camara = catalogo.crearProducto(new FichaDeProducto("Cámara Wi-Fi", "camaras", Condicion.NUEVO, "", "", List.of(), 12, true, null), 45_000L);

        modelos.agregar(new ModeloDePc(UUID.randomUUID(), "gamer-inicial", 1, "Gamer inicial", "Para 1080p", Map.of()));
        modelos.agregar(new ModeloDePc(UUID.randomUUID(), "oficina", 0, "Oficina y estudio", "Para trabajar", Map.of()));
    }

    @Test
    void seListanEnSuOrden_ySinPiezasAlPrincipio() {
        assertThat(servicio.modelos()).extracting(DatosModeloDePc::slug).containsExactly("oficina", "gamer-inicial");
        assertThat(servicio.modelos().getFirst().piezas()).isEmpty();
    }

    @Test
    void elDuenoEligeLasPiezas_yLaTiendaLasRecibeConSlugYNombre() {
        servicio.editar("gamer-inicial", new FichaDeModeloDePc("  Gamer 1080p ", "Juegos populares",
                piezas(TipoComponente.CPU, cpu, TipoComponente.GPU, gpu, TipoComponente.GABINETE, gabinete)));

        DatosModeloDePc m = servicio.modelos().get(1);
        assertThat(m.nombre()).isEqualTo("Gamer 1080p");
        assertThat(m.piezas()).extracting(DatosModeloDePc.PiezaDeModelo::tipo)
                .containsExactly(TipoComponente.CPU, TipoComponente.GPU, TipoComponente.GABINETE);
        assertThat(m.piezas().getFirst().slug()).isEqualTo("ryzen-5-5600g");
        assertThat(m.piezas().getFirst().nombre()).isEqualTo("Ryzen 5 5600G");
    }

    @Test
    void unaPiezaNulaQuedaVacia_sinGpuEsGraficosDelProcesador() {
        servicio.editar("oficina", new FichaDeModeloDePc("Oficina", "", piezas(TipoComponente.CPU, cpu, TipoComponente.GPU, null)));

        assertThat(servicio.modelos().getFirst().piezas()).extracting(DatosModeloDePc.PiezaDeModelo::tipo)
                .containsExactly(TipoComponente.CPU);
    }

    @Test
    void noSePuedePonerUnProductoQueNoEsDeEseTipo() {
        assertThatThrownBy(() -> servicio.editar("oficina", new FichaDeModeloDePc("Oficina", "",
                piezas(TipoComponente.GPU, cpu))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("la placa de video");
        assertThatThrownBy(() -> servicio.editar("oficina", new FichaDeModeloDePc("Oficina", "",
                piezas(TipoComponente.CPU, camara))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("el procesador");
        assertThatThrownBy(() -> servicio.editar("oficina", new FichaDeModeloDePc("Oficina", "",
                piezas(TipoComponente.CPU, ProductoId.nuevo()))))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void elNombreEsObligatorio_yElModeloTieneQueExistir() {
        assertThatThrownBy(() -> servicio.editar("oficina", new FichaDeModeloDePc(" ", "", Map.of())))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nombre");
        assertThatThrownBy(() -> servicio.editar("no-existe", new FichaDeModeloDePc("X", "", Map.of())))
                .isInstanceOf(ModeloDePcNoEncontradoException.class);
    }

    @Test
    void soloElDuenoLosEdita() {
        logueado = usuario(Rol.TECNICO);
        assertThatThrownBy(() -> servicio.editar("oficina", new FichaDeModeloDePc("Oficina", "", Map.of())))
                .isInstanceOf(SinPermisoException.class);
    }

    private static Map<TipoComponente, ProductoId> piezas(Object... tipoYProducto) {
        Map<TipoComponente, ProductoId> piezas = new EnumMap<>(TipoComponente.class);
        for (int i = 0; i < tipoYProducto.length; i += 2) {
            piezas.put((TipoComponente) tipoYProducto[i], (ProductoId) tipoYProducto[i + 1]);
        }
        return piezas;
    }

    private static FichaDeProducto componente(String nombre, DatosTecnicos tecnicos) {
        return new FichaDeProducto(nombre, "componentes", Condicion.NUEVO, "", "", List.of(), 12, false, tecnicos);
    }

    private static UsuarioAutenticado usuario(Rol rol) {
        return new UsuarioAutenticado(UUID.randomUUID(), UUID.randomUUID(), "X", TipoDeCuenta.PERSONAL, rol);
    }

    /** Como la base: ordenados por posición. */
    static final class ModelosEnMemoria implements ModelosDePcRepositorio {

        private final List<ModeloDePc> modelos = new ArrayList<>();

        void agregar(ModeloDePc m) {
            modelos.add(m);
        }

        @Override
        public List<ModeloDePc> todos() {
            return modelos.stream().sorted(Comparator.comparingInt(ModeloDePc::posicion)).toList();
        }

        @Override
        public Optional<ModeloDePc> porSlug(String slug) {
            return modelos.stream().filter(m -> m.slug().equals(slug)).findFirst();
        }

        @Override
        public void guardar(ModeloDePc modelo) {
            // Es el mismo objeto que está en la lista: ya quedó cambiado.
        }
    }
}
