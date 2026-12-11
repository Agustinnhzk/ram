package com.ram.trafico;

/**
 * Un código QR o link corto: ramreparaciones.com.ar/q/{codigo} lleva a {destino}.
 *
 * @param codigo  corto y sin espacios ("sticker", "mostrador"); también es la fuente con que se cuentan sus escaneos
 * @param destino una ruta de la propia web ("/", "/servicios", "/productos?categoria=camaras")
 */
public record DatosCodigoQr(String codigo, String descripcion, String destino) {
}
