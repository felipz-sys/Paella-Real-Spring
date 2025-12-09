package com.Proyecto.Paella.service.usuariosSRV;

import Entity.Model.Roles.UsuarioAuth;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.Proyecto.Paella.repository.usuarios.UsuarioAuthRepository;

import java.util.Collection;
import java.util.List;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    @Autowired
    private UsuarioAuthRepository usuarioAuthRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. Buscar el usuario en la base de datos por el nombre de usuario (email)
        // Buscar por usuario normalizando a minúsculas y sin espacios
        String usernameNorm = (username == null) ? null : username.trim().toLowerCase();
        UsuarioAuth usuarioAuth = usuarioAuthRepository.findByNombreUsuario(usernameNorm);

        if (usuarioAuth == null) {
            throw new UsernameNotFoundException("Usuario o contraseña incorrectos.");
        }

        // 2. Mapear el rol del usuario a una GrantedAuthority de Spring Security
        // Nota: Spring Security espera el rol en formato "ROLE_NOMBRE", ejemplo: "ROLE_ADMIN"
        String rolName = usuarioAuth.getRol().getName().toUpperCase(); 
        Collection<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + rolName));

        // 3. Devolver un objeto UserDetails (el objeto interno de Spring Security para el login)
        return new User(
            usuarioAuth.getNombreUsuario(), // Nombre de usuario (email)
            usuarioAuth.getContrasena(),    // Contraseña cifrada (hash)
            authorities                     // Lista de roles/autoridades
        );
    }
}