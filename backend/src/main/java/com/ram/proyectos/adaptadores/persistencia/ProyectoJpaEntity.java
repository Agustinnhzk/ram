package com.ram.proyectos.adaptadores.persistencia;

import com.ram.proyectos.TipoDeProyecto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.TenantId;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "proyectos")
class ProyectoJpaEntity {

    @Id
    private UUID id;

    @TenantId
    @Column(name = "taller_id", nullable = false, updatable = false)
    private UUID tallerId;

    @Column(nullable = false, updatable = false, length = 100)
    private String slug;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoDeProyecto tipo;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(length = 80)
    private String cliente;

    @Column(nullable = false, length = 220)
    private String resumen;

    @Column(nullable = false, length = 1500)
    private String desafio;

    @Column(nullable = false, length = 1500)
    private String solucion;

    @Column(length = 1500)
    private String resultado;

    @Column(nullable = false, length = 400)
    private String tecnologias;

    @Column(length = 300)
    private String enlace;

    @Column(length = 200)
    private String video;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private boolean consentimiento;

    @Column(nullable = false)
    private boolean publicado;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    protected ProyectoJpaEntity() {
        // requerido por JPA
    }

    ProyectoJpaEntity(UUID id, String slug, Instant creadoEn) {
        this.id = id;
        this.slug = slug;
        this.creadoEn = creadoEn;
    }

    void actualizar(TipoDeProyecto tipo, String titulo, String cliente, String resumen, String desafio, String solucion,
                    String resultado, String tecnologias, String enlace, String video, LocalDate fecha, boolean consentimiento,
                    boolean publicado) {
        this.tipo = tipo;
        this.titulo = titulo;
        this.cliente = cliente;
        this.resumen = resumen;
        this.desafio = desafio;
        this.solucion = solucion;
        this.resultado = resultado;
        this.tecnologias = tecnologias;
        this.enlace = enlace;
        this.video = video;
        this.fecha = fecha;
        this.consentimiento = consentimiento;
        this.publicado = publicado;
    }

    UUID getId() {
        return id;
    }

    String getSlug() {
        return slug;
    }

    TipoDeProyecto getTipo() {
        return tipo;
    }

    String getTitulo() {
        return titulo;
    }

    String getCliente() {
        return cliente;
    }

    String getResumen() {
        return resumen;
    }

    String getDesafio() {
        return desafio;
    }

    String getSolucion() {
        return solucion;
    }

    String getResultado() {
        return resultado;
    }

    String getTecnologias() {
        return tecnologias;
    }

    String getEnlace() {
        return enlace;
    }

    String getVideo() {
        return video;
    }

    LocalDate getFecha() {
        return fecha;
    }

    boolean isConsentimiento() {
        return consentimiento;
    }

    boolean isPublicado() {
        return publicado;
    }

    Instant getCreadoEn() {
        return creadoEn;
    }
}
