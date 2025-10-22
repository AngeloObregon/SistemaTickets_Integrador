package com.proyecto.integrador1.proyecto_integrador;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class ProyectoIntegradorApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProyectoIntegradorApplication.class, args);
        
        // Opcional: Generar contraseñas para testing
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password1 = encoder.encode("12345");
        String password2 = encoder.encode("admin123");
        String password3 = encoder.encode("tecnico123");
        
        System.out.println("Contraseñas generadas para testing:");
        System.out.println("Cliente (12345): " + password1);
        System.out.println("Admin (admin123): " + password2);
        System.out.println("Técnico (tecnico123): " + password3);
        System.out.println();
    }

    @Configuration
    public static class MyConfiguration {
        @Bean
        public WebMvcConfigurer corsConfigurer() {
            return new WebMvcConfigurer() {
                @Override
                public void addCorsMappings(CorsRegistry registry) {
                    registry.addMapping("/**")
                            .allowedMethods("HEAD", "GET", "PUT", "POST", "DELETE", "PATCH");
                }
            };
        }
    }
}