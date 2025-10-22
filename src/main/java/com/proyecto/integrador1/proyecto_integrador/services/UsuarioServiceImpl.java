package com.proyecto.integrador1.proyecto_integrador.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.integrador1.proyecto_integrador.entities.Agente;
import com.proyecto.integrador1.proyecto_integrador.entities.Cliente;
import com.proyecto.integrador1.proyecto_integrador.entities.Rol;
import com.proyecto.integrador1.proyecto_integrador.entities.Usuario;
import com.proyecto.integrador1.proyecto_integrador.repositories.AgenteRepository;
import com.proyecto.integrador1.proyecto_integrador.repositories.ClienteRepository;
import com.proyecto.integrador1.proyecto_integrador.repositories.RolRepository;
import com.proyecto.integrador1.proyecto_integrador.repositories.UsuarioRepository;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private AgenteRepository agenteRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public void guardarUsuario(Usuario usuario) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new RuntimeException("El correo ya está registrado");
        }

        usuario.setPasswordHash(passwordEncoder.encode(usuario.getPasswordHash()));

        if (usuario.getRol() == null) {
            Rol rolCliente = rolRepository.findByNombreRol("Cliente")
                    .orElseThrow(() -> new RuntimeException("Rol Cliente no encontrado"));
            usuario.setRol(rolCliente);
        }

        usuarioRepository.save(usuario);
    }

    @Override
    public Usuario registrarCliente(Usuario usuario, String nombreEmpresa) {
        guardarUsuario(usuario);

        Cliente cliente = new Cliente();
        cliente.setNombre(usuario.getNombreCompleto());
        cliente.setCorreoElectronico(usuario.getEmail());
        cliente.setTelefono(usuario.getTelefono());
        cliente.setEmpresa(nombreEmpresa);
        cliente.setActivo(true);
        
        clienteRepository.save(cliente);

        return usuario;
    }

    @Override
    public boolean usuarioExiste(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario obtenerUsuarioCompletoPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

    @Override
    public void guardarTecnico(Usuario usuario) {
        Rol rolAgente = rolRepository.findByNombreRol("Agente de Soporte")
                .orElseThrow(() -> new RuntimeException("Rol Agente de Soporte no encontrado"));
        usuario.setRol(rolAgente);
        
        usuario.setPasswordHash(passwordEncoder.encode(usuario.getPasswordHash()));
        usuarioRepository.save(usuario);

        Agente agente = new Agente();
        agente.setUsuario(usuario);
        agente.setPuesto("Agente de Soporte");
        agente.setFechaContratacion(java.time.LocalDate.now());
        
        agenteRepository.save(agente);
    }

    @Override
    public List<Usuario> listaTecnicos() {
        return usuarioRepository.findAgentesSoporte();
    }

    @Override
    public void eliminarTecnicoPorId(Long id) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(id);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            agenteRepository.findByUsuario(usuario).ifPresent(agenteRepository::delete);
        }
        usuarioRepository.deleteById(id);
    }

    @Override
    public List<Usuario> listaTecnicosDisponibles() {
        return usuarioRepository.findAgentesDisponibles();
    }
}