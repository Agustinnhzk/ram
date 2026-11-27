package com.ram.catalogo;

import java.util.Map;

/**
 * Lo que se edita de una PC prearmada desde el sistema.
 *
 * @param piezas el producto elegido para cada tipo. Un tipo que no está (o con null) queda vacío;
 *               sin GPU, la PC usa los gráficos del procesador.
 */
public record FichaDeModeloDePc(String nombre, String descripcion, Map<TipoComponente, ProductoId> piezas) {
}
