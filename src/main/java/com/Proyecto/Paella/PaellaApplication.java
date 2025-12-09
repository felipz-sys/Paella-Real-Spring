package com.Proyecto.Paella;

import Entity.Model.Roles.Rol;
import Entity.Model.Roles.UsuarioAuth;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.Proyecto.Paella.repository.usuarios.RolRepository;
import com.Proyecto.Paella.repository.usuarios.UsuarioAuthRepository;

@SpringBootApplication
@EntityScan({"Entity.Model","Entity.Model.Roles"})
public class PaellaApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaellaApplication.class, args);
    }
    
    // 1. BEAN OBLIGATORIO para encriptar contraseñas
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    // 2. BEAN PARA CREAR DATOS INICIALES (Admin y Roles)
    @Bean
    public CommandLineRunner initData(RolRepository rolRepository, 
                                      UsuarioAuthRepository usuarioAuthRepository,
                                      PasswordEncoder passwordEncoder) {
        
        return args -> {
            
            // --- 2.1. Crear Roles (Si no existen) ---
            if (rolRepository.findByName("admin").isEmpty()) {
                Rol admin = new Rol();
                admin.setName("admin");
                rolRepository.save(admin);
            }
            if (rolRepository.findByName("empleado").isEmpty()) {
                Rol empleado = new Rol();
                empleado.setName("empleado");
                rolRepository.save(empleado);
            }
            if (rolRepository.findByName("cliente").isEmpty()) {
                Rol cliente = new Rol();
                cliente.setName("cliente");
                rolRepository.save(cliente);
            }

            // --- 2.2. Crear Usuario Admin (Si no existe) ---
            if (usuarioAuthRepository.findByNombreUsuario("admin@lapaellareal.com") == null) {
                
                Rol rolAdmin = rolRepository.findByName("admin").get();
                
                // Cifra la contraseña (¡NUNCA guardes contraseñas sin cifrar!)
                String passwordCifrada = passwordEncoder.encode("Admin123"); 
                
                // Crear el registro de AUTENTICACIÓN
                UsuarioAuth authAdmin = new UsuarioAuth();
                authAdmin.setNombreUsuario("admin@lapaellareal.com"); // Este es el login
                authAdmin.setContrasena(passwordCifrada);
                authAdmin.setActivo(true);
                authAdmin.setRol(rolAdmin);
                
                // Guardar el UsuarioAuth (sin necesidad de crear un Empleado)
                usuarioAuthRepository.save(authAdmin);
                
                System.out.println("✅ ADMIN CREADO: Usuario: admin@lapaellareal.com | Contraseña: Admin123");
            }
        };
    }
}
