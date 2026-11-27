package com.ram.catalogo;

import java.util.List;

/**
 * Una PC prearmada, con sus piezas en el orden de Armá tu PC. Si no tiene GPU, usa los gráficos del procesador.
 *
 * @param piezas solo las elegidas que siguen siendo componentes (si un producto dejó de serlo, no aparece)
 */
public record DatosModeloDePc(String slug, String nombre, String descripcion, List<PiezaDeModelo> piezas) {

    /** Una pieza elegida: el producto y lo que hace falta para mostrarlo (nombre) o enlazarlo (slug). */
    public record PiezaDeModelo(TipoComponente tipo, ProductoId producto, String slug, String nombre) {
    }
}
