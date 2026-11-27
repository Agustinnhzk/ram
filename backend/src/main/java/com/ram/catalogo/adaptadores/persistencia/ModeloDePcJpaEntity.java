package com.ram.catalogo.adaptadores.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.TenantId;

import java.util.UUID;

/** La tabla modelos_de_pc (V17). Una columna por pieza; null = vacía (en la GPU: gráficos del procesador). */
@Entity
@Table(name = "modelos_de_pc")
class ModeloDePcJpaEntity {

    @Id
    private UUID id;

    @TenantId
    @Column(name = "taller_id", nullable = false, updatable = false)
    private UUID tallerId;

    @Column(nullable = false, updatable = false, length = 40)
    private String slug;

    @Column(nullable = false, updatable = false)
    private int posicion;

    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(nullable = false, length = 300)
    private String descripcion;

    @Column(name = "cpu_id")
    private UUID cpu;

    @Column(name = "mother_id")
    private UUID mother;

    @Column(name = "ram_id")
    private UUID ram;

    @Column(name = "gpu_id")
    private UUID gpu;

    @Column(name = "almacenamiento_id")
    private UUID almacenamiento;

    @Column(name = "fuente_id")
    private UUID fuente;

    @Column(name = "gabinete_id")
    private UUID gabinete;

    protected ModeloDePcJpaEntity() {
        // requerido por JPA
    }

    UUID id() {
        return id;
    }

    String slug() {
        return slug;
    }

    int posicion() {
        return posicion;
    }

    String nombre() {
        return nombre;
    }

    String descripcion() {
        return descripcion;
    }

    UUID cpu() {
        return cpu;
    }

    UUID mother() {
        return mother;
    }

    UUID ram() {
        return ram;
    }

    UUID gpu() {
        return gpu;
    }

    UUID almacenamiento() {
        return almacenamiento;
    }

    UUID fuente() {
        return fuente;
    }

    UUID gabinete() {
        return gabinete;
    }

    void actualizar(String nombre, String descripcion, UUID cpu, UUID mother, UUID ram, UUID gpu, UUID almacenamiento,
                    UUID fuente, UUID gabinete) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.cpu = cpu;
        this.mother = mother;
        this.ram = ram;
        this.gpu = gpu;
        this.almacenamiento = almacenamiento;
        this.fuente = fuente;
        this.gabinete = gabinete;
    }
}
