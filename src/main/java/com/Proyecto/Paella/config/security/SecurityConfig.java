package com.Proyecto.Paella.config.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import com.Proyecto.Paella.service.usuariosSRV.UsuarioDetailsService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import java.io.IOException;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UsuarioDetailsService usuarioDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder; // Inyectamos el bean que definiste en PaellaApplication

    // Bean personalizado para manejar el éxito del login según el rol
    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return new AuthenticationSuccessHandler() {
            @Override
            public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                               Authentication authentication) throws IOException, ServletException {
                // Obtener los roles del usuario autenticado
                boolean isAdmin = authentication.getAuthorities().stream()
                        .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
                boolean isEmpleado = authentication.getAuthorities().stream()
                        .anyMatch(auth -> auth.getAuthority().equals("ROLE_EMPLEADO"));
                boolean isCliente = authentication.getAuthorities().stream()
                        .anyMatch(auth -> auth.getAuthority().equals("ROLE_CLIENTE"));

                // Redirigir según el rol
                if (isAdmin) {
                    response.sendRedirect("/admin/dashboard");
                } else if (isEmpleado) {
                    response.sendRedirect("/empleado/dashboard");
                } else if (isCliente) {
                    // Redirigir al endpoint correcto definido en UsuarioController (/usuario/inicio)
                    response.sendRedirect("/usuario/inicio");
                } else {
                    // Por defecto, si no tiene un rol conocido
                    response.sendRedirect("/inicio");
                }
            }
        };
    }

    // 1. Configuración de Autorización (Qué rutas protege y cómo)
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Deshabilitar CSRF (puedes habilitarlo después si quieres)
            .authorizeHttpRequests(authorize -> authorize
                // Rutas Públicas (acceso sin login)
                .requestMatchers("/login", "/registro", "/css/**", "/js/**", "/img/**").permitAll()
                
                // Rutas Protegidas por Rol
                .requestMatchers("/admin/**").hasRole("ADMIN") // Solo acceso si el rol es 'ADMIN'
                .requestMatchers("/empleado/**").hasAnyRole("ADMIN", "EMPLEADO") // Acceso para ADMIN y EMPLEADO
                .requestMatchers("/usuario/**").hasAnyRole("ADMIN", "CLIENTE") // Acceso para ADMIN y CLIENTE
                
                // Cualquier otra ruta requiere autenticación
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login") // URL de la página de login (la que creaste)
                .successHandler(authenticationSuccessHandler()) // Usar el manejador personalizado
                .failureUrl("/login?error=true") // Redirigir si el login falla
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout") // URL para desloguearse
                .logoutSuccessUrl("/inicio") // Redirigir después del logout al inicio
                .permitAll()
            );

        return http.build();
    }

    // 2. Configuración de Autenticación (Cómo encuentra usuarios)
    @Autowired
    public void configureGlobal(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(usuarioDetailsService).passwordEncoder(passwordEncoder);
    }
}