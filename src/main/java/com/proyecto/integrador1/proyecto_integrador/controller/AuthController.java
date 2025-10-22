package com.proyecto.integrador1.proyecto_integrador.controller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.proyecto.integrador1.proyecto_integrador.entities.Cliente;
import com.proyecto.integrador1.proyecto_integrador.entities.Ticket;
import com.proyecto.integrador1.proyecto_integrador.entities.TipoCaso;
import com.proyecto.integrador1.proyecto_integrador.entities.Usuario;
import com.proyecto.integrador1.proyecto_integrador.repositories.UsuarioRepository;
import com.proyecto.integrador1.proyecto_integrador.services.TicketService;
import com.proyecto.integrador1.proyecto_integrador.services.UsuarioService;

@Controller
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TicketService ticketService;

    @GetMapping("/login")
    public String login() {
        return "LoginCliente";
    }

    @GetMapping("/register")
    public String mostrarRegistro(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "RegistroUsuario";
    }

    @PostMapping("/register")
    public String registrar(
            @ModelAttribute("usuario") Usuario usuario,
            @RequestParam("empresa") String empresa,
            Model model) {

        if (usuarioService.usuarioExiste(usuario.getEmail())) {
            model.addAttribute("error", "El correo ya está registrado.");
            return "RegistroUsuario";
        }

        try {
            usuarioService.registrarCliente(usuario, empresa);
            return "redirect:/login?success";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "RegistroUsuario";
        }
    }

    @GetMapping("/")
    public String home(Model model, Principal principal) {
        if (principal != null) {
            Usuario usuario = usuarioRepository.findByEmail(principal.getName())
                    .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
            model.addAttribute("usuario", usuario);
            
            String nombreRol = usuario.getRol().getNombreRol();
            if ("Cliente".equals(nombreRol)) {
                return "HomeCliente";
            } else {
                // ✅ TÉCNICOS, ADMINISTRADORES y SUPERVISORES van al MISMO template
                return "HomeAdministrador";
            }
        }
        return "HomeCliente";
    }

    @GetMapping("/generar-ticket")
    public String mostrarFormularioTicket(Model model, Principal principal) {
        if (principal != null) {
            Usuario usuario = usuarioRepository.findByEmail(principal.getName())
                    .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
            model.addAttribute("usuario", usuario);
        }
        
        List<TipoCaso> tiposCaso = ticketService.obtenerTodosTiposCaso();
        model.addAttribute("tiposCaso", tiposCaso);
        model.addAttribute("ticket", new Ticket());

        return "RegistroTickets";
    }

    @PostMapping("/generar-ticket")
    public String guardarTicket(
            @RequestParam("descripcion") String descripcion,
            @RequestParam("tipoCasoId") Long tipoCasoId,
            Principal principal) {

        if (principal == null) return "redirect:/login";

        Usuario usuario = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        Ticket ticket = ticketService.crearTicketDesdeFormulario(
            descripcion, 
            "SJL-UTP-A0304",
            usuario.getEmail(), 
            tipoCasoId
        );
        
        ticketService.guardarTicket(ticket);
        return "redirect:/";
    }

    @GetMapping("/tickets-administrador")
    public String mostrarTicketsTecnico(@RequestParam(required = false) String orden, Model model,
            Principal principal) {
        Usuario usuario = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        
        List<Ticket> tickets;
        if ("prioridad".equals(orden)) {
            tickets = ticketService.obtenerTicketsOrdenadosPorPrioridad();
        } else {
            tickets = ticketService.obtenerTicketsSinAsignar();
        }
        
        model.addAttribute("tickets", tickets);
        model.addAttribute("usuario", usuario);
        return "TicketsGenerados";
    }

    @GetMapping("/editar-ticket/{id}")
    public String mostrarFormularioEdicion(@PathVariable Long id, Model model, Principal principal) {
        Usuario usuario = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        
        Ticket ticket = ticketService.obtenerTicketPorId(id)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        List<TipoCaso> tiposCaso = ticketService.obtenerTodosTiposCaso();
        model.addAttribute("tiposCaso", tiposCaso);
        model.addAttribute("ticket", ticket);
        model.addAttribute("usuario", usuario);
        return "EditarTicketCliente";
    }

    @PostMapping("/editar-ticket/{id}")
    public String actualizarTickets(@PathVariable Long id, 
                                   @RequestParam("descripcion") String descripcion,
                                   @RequestParam("tipoCasoId") Long tipoCasoId,
                                   Principal principal) {
        if (principal == null) return "redirect:/login";
        
        Ticket ticket = ticketService.obtenerTicketPorId(id)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));
        
        ticket.setDescripcion(descripcion);
        ticket.setTipoCaso(ticketService.obtenerTipoCasoPorId(tipoCasoId));
        ticket.setUltimaActualizacion(LocalDateTime.now());
        
        ticketService.guardarTicket(ticket);
        return "redirect:/mis-tickets";
    }

    @PostMapping("/eliminar-ticket/{id}")
    public String eliminarTicket(@PathVariable Long id, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        ticketService.eliminarPorId(id);
        return "redirect:/mis-tickets";
    }

    @GetMapping("/mi-empresa")
    public String mostrarMiEmpresa(Model model, Principal principal) {
        Usuario usuario = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        model.addAttribute("usuario", usuario);
        return "MiEmpresa";
    }

    @GetMapping("/mantenimiento-tecnicos")
    public String mostrarMantenimientoTecnicos(Model model, Principal principal) {
        Usuario usuario = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        
        List<Usuario> tecnicos = usuarioService.listaTecnicos();
        model.addAttribute("usuario", usuario);
        model.addAttribute("tecnicos", tecnicos);
        return "MantenimientoTecnicos";
    }

   @GetMapping("/mis-solicitudes")
public String mostrarMisSolicitudes(
        @RequestParam(required = false) String estado,
        Model model,
        Principal principal) {

    // DEBUG
    System.out.println("=== DEBUG /mis-solicitudes ===");
    System.out.println("Principal: " + principal);
    
    if (principal == null) {
        System.out.println("ERROR: No autenticado");
        model.addAttribute("error", "No estás autenticado. Por favor inicia sesión.");
        return "error-auth";
    }

    try {
        Usuario usuario = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        System.out.println("Usuario: " + usuario.getEmail());
        
        // Obtener tickets SIN filtrar por estado primero
        List<Ticket> todasLasSolicitudes = ticketService.obtenerTicketsPorUsuarioEmail(usuario.getEmail());
        System.out.println("Total tickets: " + (todasLasSolicitudes != null ? todasLasSolicitudes.size() : 0));
        
        List<Ticket> solicitudes;
        
        if (estado != null && !estado.isEmpty()) {
            // Convertir el estado del parámetro al formato del Enum
            String estadoUpper = estado.toUpperCase();
            System.out.println("Filtrando por estado: " + estadoUpper);
            
            // Filtrar manualmente para evitar el error del Enum
            solicitudes = todasLasSolicitudes.stream()
                .filter(ticket -> ticket != null && ticket.getEstado() != null)
                .filter(ticket -> ticket.getEstado().name().equals(estadoUpper))
                .collect(Collectors.toList());
        } else {
            solicitudes = todasLasSolicitudes;
        }

        System.out.println("Solicitudes después de filtrar: " + (solicitudes != null ? solicitudes.size() : 0));

        // Estadísticas seguras
        long total = solicitudes != null ? solicitudes.size() : 0;
        long pendientes = 0;
        long progreso = 0;
        long resueltos = 0;

        if (solicitudes != null) {
            for (Ticket ticket : solicitudes) {
                if (ticket != null && ticket.getEstado() != null) {
                    switch (ticket.getEstado()) {
                        case EN_ESPERA:
                            pendientes++;
                            break;
                        case EN_PROGRESO:
                            progreso++;
                            break;
                        case RESUELTO:
                            resueltos++;
                            break;
                        default:
                            // Otros estados
                            break;
                    }
                }
            }
        }

        Cliente cliente = ticketService.obtenerClientePorEmail(usuario.getEmail());
        
        model.addAttribute("cliente", cliente);
        model.addAttribute("solicitudes", solicitudes);
        model.addAttribute("usuario", usuario);
        model.addAttribute("estadoFiltro", estado);
        model.addAttribute("totalTickets", total);
        model.addAttribute("ticketsPendientes", pendientes);
        model.addAttribute("ticketsProgreso", progreso);
        model.addAttribute("ticketsResueltos", resueltos);
        
        return "MisSolicitudes";
        
    } catch (Exception e) {
        System.out.println("ERROR COMPLETO: " + e.getMessage());
        e.printStackTrace();
        model.addAttribute("error", "Error al cargar las solicitudes: " + e.getMessage());
        return "error-auth";
    }
}
}