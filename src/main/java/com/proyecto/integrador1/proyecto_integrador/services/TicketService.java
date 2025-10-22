package com.proyecto.integrador1.proyecto_integrador.services;

import java.util.List;
import java.util.Optional;

import com.proyecto.integrador1.proyecto_integrador.entities.Cliente;
import com.proyecto.integrador1.proyecto_integrador.entities.Ticket;
import com.proyecto.integrador1.proyecto_integrador.entities.TipoCaso;

public interface TicketService {
    
    // Métodos principales
    void guardarTicket(Ticket ticket);
    Optional<Ticket> obtenerTicketPorId(Long id);
    List<Ticket> obtenerTicketsPorCliente(Cliente cliente);
    List<Ticket> obtenerTodosTickets();
    void eliminarPorId(Long id);
    
    // Métodos de compatibilidad
    List<Ticket> obtenerTicketsPorUsuarioEmail(String email);
    List<Ticket> obtenerTicketsOrdenadosPorPrioridad();
    List<Ticket> obtenerTicketsSinAsignar();
    List<Ticket> obtenerTicketsPorClienteYEstado(String email, String estado);
    
    // Métodos auxiliares
    TipoCaso obtenerTipoCasoPorId(Long id);
    Cliente obtenerClientePorEmail(String email);
    List<TipoCaso> obtenerTodosTiposCaso();
    
    // Métodos para creación de tickets
    Ticket crearTicketDesdeFormulario(String descripcion, String direccion, String emailCliente, Long tipoCasoId);
    Ticket.PrioridadTicket determinarPrioridadAutomatica(Long tipoCasoId);
}