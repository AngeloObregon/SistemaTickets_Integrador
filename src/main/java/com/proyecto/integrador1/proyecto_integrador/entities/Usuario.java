package com.proyecto.integrador1.proyecto_integrador.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;

    @Column(name = "nombre_completo", nullable = false)
    private String nombreCompleto;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "telefono")
    private String telefono;

    // CAMPO NUEVO - AGREGA ESTO
    @Column(name = "dni_usuario", unique = true)
    private String dniUsuario;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "activo")
    private Boolean activo = true;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL)
    private Agente agente;

    // MÉTODOS DE COMPATIBILIDAD
    public String getNombre() {
        if (this.nombreCompleto != null && this.nombreCompleto.contains(" ")) {
            return this.nombreCompleto.split(" ")[0];
        }
        return this.nombreCompleto != null ? this.nombreCompleto : "";
    }

    public String getApellido() {
        if (this.nombreCompleto != null && this.nombreCompleto.contains(" ")) {
            String[] partes = this.nombreCompleto.split(" ");
            return partes.length > 1 ? partes[partes.length - 1] : "";
        }
        return "";
    }

    public String getPassword() {
        return this.passwordHash;
    }

    public void setPassword(String password) {
        this.passwordHash = password;
    }

    public String getEmpresa() {
        return "HuntTech";
    }
}