package com.proyecto.integrador1.proyecto_integrador.repositories;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.integrador1.proyecto_integrador.entities.Rol;

public interface RolRepository extends JpaRepository<Rol, Long> {

    @Query("SELECT r FROM Rol r WHERE r.nombreRol = :nombre")
    Optional<Rol> findByNombreRol(@Param("nombre") String nombre);

    default Optional<Rol> findByNombre(String nombre) {
        return findByNombreRol(nombre);
    }
}