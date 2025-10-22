package com.proyecto.integrador1.proyecto_integrador.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.proyecto.integrador1.proyecto_integrador.entities.Cliente;
import com.proyecto.integrador1.proyecto_integrador.repositories.ClienteRepository;

@Service
public class ClienteServiceImpl implements ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Override
    public Cliente guardarCliente(Cliente cliente) {
        return clienteRepository.save(cliente);
    }

    @Override
    public Optional<Cliente> obtenerClientePorEmail(String email) {
        return clienteRepository.findByCorreoElectronico(email);
    }

    @Override
    public Optional<Cliente> obtenerClientePorId(Long id) {
        return clienteRepository.findById(id);
    }

    @Override
    public boolean clienteExiste(String email) {
        return clienteRepository.existsByCorreoElectronico(email);
    }

    @Override
    public Cliente crearClienteDesdeUsuario(String nombre, String email, String telefono, String empresa) {
        Cliente cliente = new Cliente();
        cliente.setNombre(nombre);
        cliente.setCorreoElectronico(email);
        cliente.setTelefono(telefono);
        cliente.setEmpresa(empresa);
        cliente.setActivo(true);
        
        return clienteRepository.save(cliente);
    }
}