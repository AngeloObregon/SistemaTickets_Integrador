package com.proyecto.integrador1.proyecto_integrador.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.proyecto.integrador1.proyecto_integrador.entities.Cliente;
import com.proyecto.integrador1.proyecto_integrador.entities.Ticket;
import com.proyecto.integrador1.proyecto_integrador.entities.TipoCaso;
import com.proyecto.integrador1.proyecto_integrador.repositories.ClienteRepository;
import com.proyecto.integrador1.proyecto_integrador.repositories.TicketRepository;
import com.proyecto.integrador1.proyecto_integrador.repositories.TipoCasoRepository;

@Service
public class TicketServiceImpl implements TicketService {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private TipoCasoRepository tipoCasoRepository;

    @Override
    public void guardarTicket(Ticket ticket) {
        ticketRepository.save(ticket);
    }

    @Override
    public Optional<Ticket> obtenerTicketPorId(Long id) {
        return ticketRepository.findById(id);
    }

    @Override
    public List<Ticket> obtenerTicketsPorCliente(Cliente cliente) {
        return ticketRepository.findByCliente(cliente);
    }

    @Override
    public List<Ticket> obtenerTodosTickets() {
        return ticketRepository.findAll();
    }

    @Override
    public void eliminarPorId(Long id) {
        ticketRepository.deleteById(id);
    }

    @Override
    public List<Ticket> obtenerTicketsPorUsuarioEmail(String email) {
        Optional<Cliente> clienteOpt = clienteRepository.findByCorreoElectronico(email);
        return clienteOpt.map(ticketRepository::findByCliente).orElse(List.of());
    }

    @Override
    public List<Ticket> obtenerTicketsOrdenadosPorPrioridad() {
        return ticketRepository.findAllOrderByPrioridad();
    }

    @Override
    public List<Ticket> obtenerTicketsSinAsignar() {
        return ticketRepository.findTicketsSinAsignar();
    }

    @Override
    public List<Ticket> obtenerTicketsPorClienteYEstado(String email, String estado) {
        Optional<Cliente> clienteOpt = clienteRepository.findByCorreoElectronico(email);
        if (clienteOpt.isEmpty()) {
            return List.of();
        }

        try {
            Ticket.EstadoTicket estadoEnum = Ticket.EstadoTicket.valueOf(estado.toUpperCase().replace(" ", "_"));
            return ticketRepository.findByClienteAndEstado(clienteOpt.get(), estadoEnum);
        } catch (IllegalArgumentException e) {
            return ticketRepository.findByCliente(clienteOpt.get());
        }
    }

    @Override
    public TipoCaso obtenerTipoCasoPorId(Long id) {
        return tipoCasoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tipo de caso no encontrado"));
    }

    @Override
    public Cliente obtenerClientePorEmail(String email) {
        return clienteRepository.findByCorreoElectronico(email)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con email: " + email));
    }

    @Override
    public List<TipoCaso> obtenerTodosTiposCaso() {
        return tipoCasoRepository.findByActivoTrue();
    }

    @Override
    public Ticket crearTicketDesdeFormulario(String descripcion, String direccion, String emailCliente, Long tipoCasoId) {
        Cliente cliente = obtenerClientePorEmail(emailCliente);
        TipoCaso tipoCaso = obtenerTipoCasoPorId(tipoCasoId);

        Ticket ticket = new Ticket();
        ticket.setCliente(cliente);
        ticket.setTipoCaso(tipoCaso);
        ticket.setAsunto("Solicitud de soporte - " + tipoCaso.getNombre());
        ticket.setDescripcion(descripcion);
        ticket.setEstado(Ticket.EstadoTicket.ABIERTO);
        ticket.setPrioridad(determinarPrioridadAutomatica(tipoCasoId));
        ticket.setFechaCreacion(LocalDateTime.now());
        ticket.setUltimaActualizacion(LocalDateTime.now());
        
        return ticket;
    }

    @Override
    public Ticket.PrioridadTicket determinarPrioridadAutomatica(Long tipoCasoId) {
        if (tipoCasoId == 2L) {
            return Ticket.PrioridadTicket.URGENTE;
        } else if (tipoCasoId == 4L || tipoCasoId == 7L) {
            return Ticket.PrioridadTicket.ALTA;
        } else {
            return Ticket.PrioridadTicket.MEDIA;
        }
    }
}