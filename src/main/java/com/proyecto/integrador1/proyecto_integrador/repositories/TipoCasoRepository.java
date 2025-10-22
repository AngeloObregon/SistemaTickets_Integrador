package com.proyecto.integrador1.proyecto_integrador.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proyecto.integrador1.proyecto_integrador.entities.TipoCaso;

public interface TipoCasoRepository extends JpaRepository<TipoCaso, Long> {
    
    List<TipoCaso> findByActivoTrue();
    
    TipoCaso findByNombreTipo(String nombreTipo);
}