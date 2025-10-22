package com.proyecto.integrador1.proyecto_integrador.repositories;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.integrador1.proyecto_integrador.entities.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByCorreoElectronico(String correoElectronico);

    boolean existsByCorreoElectronico(String correoElectronico);

    @Query("SELECT c FROM Cliente c WHERE c.correoElectronico = :email")
    Optional<Cliente> findByUsuarioEmail(@Param("email") String email);
}