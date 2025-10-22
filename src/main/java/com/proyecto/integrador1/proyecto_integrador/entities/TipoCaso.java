package com.proyecto.integrador1.proyecto_integrador.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "tiposdecaso")
public class TipoCaso {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_caso")
    private Long id;
    
    @Column(name = "nombre_tipo", nullable = false, unique = true)
    private String nombreTipo;
    
    @Column(name = "descripcion")
    private String descripcion;
    
    @Column(name = "activo")
    private Boolean activo = true;
    
    @OneToMany(mappedBy = "tipoCaso")
    private List<Ticket> tickets;
    
    public String getNombre() {
        return this.nombreTipo;
    }
    
    public void setNombre(String nombre) {
        this.nombreTipo = nombre;
    }
}