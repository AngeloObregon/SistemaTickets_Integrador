package com.proyecto.integrador1.proyecto_integrador.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "tickets")
public class Ticket {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ticket")
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_agente_asignado")
    private Agente agenteAsignado;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tipo_caso")
    private TipoCaso tipoCaso;
    
    @Column(name = "asunto", nullable = false)
    private String asunto;
    
    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    private EstadoTicket estado = EstadoTicket.ABIERTO;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "prioridad")
    private PrioridadTicket prioridad = PrioridadTicket.MEDIA;
    
    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion = LocalDateTime.now();
    
    @Column(name = "ultima_actualizacion")
    private LocalDateTime ultimaActualizacion = LocalDateTime.now();
    
    // MÉTODOS DE COMPATIBILIDAD
    public LocalDateTime getFechaHoraSolicitudTicket() {
        return this.fechaCreacion;
    }
    
    public void setFechaHoraSolicitudTicket(LocalDateTime fecha) {
        this.fechaCreacion = fecha;
    }
    
    public String getDireccion() {
        return "SJL-UTP-A0304";
    }
    
    public void setDireccion(String direccion) {
        // No hacer nada
    }
    
    // ENUM CORREGIDO - usa mayúsculas consistentes
    public enum EstadoTicket {
        ABIERTO, EN_PROGRESO, EN_ESPERA, RESUELTO, CERRADO, ANULADO
    }
        
    public enum PrioridadTicket {
        BAJA, MEDIA, ALTA, URGENTE
    }
}