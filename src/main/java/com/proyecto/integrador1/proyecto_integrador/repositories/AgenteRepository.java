package com.proyecto.integrador1.proyecto_integrador.repositories;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proyecto.integrador1.proyecto_integrador.entities.Agente;
import com.proyecto.integrador1.proyecto_integrador.entities.Usuario;

public interface AgenteRepository extends JpaRepository<Agente, Long> {
    Optional<Agente> findByUsuario(Usuario usuario);
}