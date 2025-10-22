package com.proyecto.integrador1.proyecto_integrador.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "clientes")
public class Cliente {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente")
    private Long id;
    
    @Column(name = "nombre", nullable = false)
    private String nombre;
    
    @Column(name = "correo_electronico", nullable = false, unique = true)
    private String correoElectronico;
    
    @Column(name = "telefono")
    private String telefono;
    
    @Column(name = "empresa")
    private String empresa;
    
    @Column(name = "activo")
    private Boolean activo = true;
    
    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro = LocalDateTime.now();
    
    @OneToMany(mappedBy = "cliente")
    private List<Ticket> tickets;
}