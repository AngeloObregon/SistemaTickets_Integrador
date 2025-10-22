package com.proyecto.integrador1.proyecto_integrador.configuration;

import java.util.Collections;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.proyecto.integrador1.proyecto_integrador.entities.Usuario;
import com.proyecto.integrador1.proyecto_integrador.repositories.UsuarioRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Bean
    public UserDetailsService userDetailsService() {
        return email -> {
            Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);
            Usuario usuario = usuarioOpt.orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

            String roleName = usuario.getRol().getNombreRol();
            String springSecurityRole = convertirRolASpringSecurity(roleName);

            return new User(
                    usuario.getEmail(),
                    usuario.getPasswordHash(),
                    Collections.singletonList(new SimpleGrantedAuthority(springSecurityRole)));
        };
    }

    private String convertirRolASpringSecurity(String nombreRol) {
        switch (nombreRol) {
            case "Administrador":
                return "ROLE_ADMINISTRADOR";
            case "Agente de Soporte":
                return "ROLE_TECNICO";
            case "Supervisor":
                return "ROLE_SUPERVISOR";
            case "Cliente":
                return "ROLE_CLIENTE";
            default:
                return nombreRol.startsWith("ROLE_") ? nombreRol : "ROLE_" + nombreRol;
        }
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService());
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }


     @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/", "/login", "/register", "/css/**", "/js/**", "/IMG/**").permitAll()
                .requestMatchers("/mis-solicitudes", "/generar-ticket", "/editar-ticket/**").authenticated()
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );
        return http.build();
    }
}