package com.proyecto.integrador1.proyecto_integrador.services;

import java.util.Optional;
import com.proyecto.integrador1.proyecto_integrador.entities.Cliente;

public interface ClienteService {
    
    Cliente guardarCliente(Cliente cliente);
    Optional<Cliente> obtenerClientePorEmail(String email);
    Optional<Cliente> obtenerClientePorId(Long id);
    boolean clienteExiste(String email);
    Cliente crearClienteDesdeUsuario(String nombre, String email, String telefono, String empresa);
}