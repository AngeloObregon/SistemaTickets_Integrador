package com.proyecto.integrador1.proyecto_integrador.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.integrador1.proyecto_integrador.entities.Cliente;
import com.proyecto.integrador1.proyecto_integrador.entities.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByCliente(Cliente cliente);
    
    List<Ticket> findByClienteAndEstado(Cliente cliente, Ticket.EstadoTicket estado);

    @Query("SELECT t FROM Ticket t WHERE t.cliente.correoElectronico = :email")
    List<Ticket> findByClienteEmail(@Param("email") String email);

    @Query("SELECT t FROM Ticket t WHERE t.estado = :estado")
    List<Ticket> findByEstado(@Param("estado") Ticket.EstadoTicket estado);

    @Query("SELECT t FROM Ticket t ORDER BY " +
           "CASE t.prioridad " +
           "WHEN 'URGENTE' THEN 1 " +
           "WHEN 'ALTA' THEN 2 " + 
           "WHEN 'MEDIA' THEN 3 " +
           "ELSE 4 END")
    List<Ticket> findAllOrderByPrioridad();

    @Query("SELECT t FROM Ticket t WHERE t.agenteAsignado IS NULL")
    List<Ticket> findTicketsSinAsignar();
}