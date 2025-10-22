package com.proyecto.integrador1.proyecto_integrador.repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.integrador1.proyecto_integrador.entities.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByEmail(String email);

    @EntityGraph(attributePaths = { "rol" })
    Optional<Usuario> findByEmail(String email);

    @Query("SELECT u FROM Usuario u WHERE u.nombreCompleto LIKE %:nombre%")
    List<Usuario> findByNombreCompletoContaining(@Param("nombre") String nombre);

    @Query("SELECT u FROM Usuario u WHERE u.rol.nombreRol = 'Agente de Soporte'")
    List<Usuario> findAgentesSoporte();

    @Query("SELECT u FROM Usuario u WHERE u.rol.nombreRol = 'Agente de Soporte' AND u.activo = true")
    List<Usuario> findAgentesDisponibles();
}