package com.Proyecto.Paella.service.AdminSRV.PersonasSRV;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.Proyecto.Paella.DTO.Registro.RegistroEmpleadoDTO;
import com.Proyecto.Paella.repository.adminRPS.personasRPS.EmpleadoRepository;
import com.Proyecto.Paella.repository.usuarios.RolRepository;
import com.Proyecto.Paella.repository.usuarios.UsuarioAuthRepository;

import Entity.Model.Empleado;
import Entity.Model.Roles.Rol;
import Entity.Model.Roles.UsuarioAuth;


@Service
public class EmpleadoService {

    @Autowired
    private EmpleadoRepository empleadoRepository;
    @Autowired
    private UsuarioAuthRepository usuarioAuthRepository;
    @Autowired
    private RolRepository rolRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    public void guardarEmpleado(RegistroEmpleadoDTO registroDto) {
        
           // Normalizar email para usar como nombre de usuario (minúsculas, sin espacios)
           String usernameNorm = registroDto.getCorreo_empleado() == null ? null : registroDto.getCorreo_empleado().trim().toLowerCase();
           // 1. Verificar que el correo no esté en uso como nombre de usuario
           if (usernameNorm == null || usernameNorm.isEmpty()) {
              throw new IllegalStateException("El correo es obligatorio para crear el empleado.");
           }
           if (usuarioAuthRepository.findByNombreUsuario(usernameNorm) != null) {
               throw new IllegalStateException("El correo de acceso ya está registrado en el sistema.");
           }
        
        // 2. Obtener el Rol (por defecto "empleado")
        Rol rol = rolRepository.findByName("empleado")
                     .orElseThrow(() -> new IllegalStateException("Rol 'empleado' no encontrado en la BD."));
                     
        // 3. Crear la entidad de Autenticación (UsuarioAuth)
        UsuarioAuth nuevoAuth = new UsuarioAuth();
        nuevoAuth.setNombreUsuario(usernameNorm);

        // Validar y usar la contraseña proporcionada por el admin
        String plainPass = registroDto.getPassword();
        if (plainPass == null || plainPass.trim().isEmpty()) {
            throw new IllegalStateException("La contraseña es obligatoria para el acceso del empleado.");
        }
        String passTrim = plainPass.trim();
        // Validación mínima: al menos 8 caracteres, al menos una letra y un número
        if (!passTrim.matches("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}$")) {
            throw new IllegalStateException("La contraseña debe tener al menos 8 caracteres, una letra y un número.");
        }
        nuevoAuth.setContrasena(passwordEncoder.encode(passTrim));
        nuevoAuth.setActivo(true); // Por defecto activo
        nuevoAuth.setRol(rol);
        
        // 4. Crear la entidad de Perfil (Empleado)
        Empleado nuevoEmpleado = new Empleado();
        nuevoEmpleado.setNombre(registroDto.getNom_empleado());
        nuevoEmpleado.setApellido(registroDto.getApellido_empleado());
        nuevoEmpleado.setFechaNacimiento(registroDto.getFecha_naci_empleado());
        nuevoEmpleado.setTelefono(registroDto.getTel_empleado());
        nuevoEmpleado.setCorreo(registroDto.getCorreo_empleado());
        nuevoEmpleado.setDireccion(registroDto.getDirec_empleado());
        // Usar el valor enviado desde el formulario (Activo/Inactivo). Si no viene, por defecto 'Activo'.
        String estado = registroDto.getEstado_empleado();
        if (estado == null || estado.isEmpty()) {
            estado = "Activo";
        }
        nuevoEmpleado.setEstado(estado);

        // 5. Vincular y Guardar
        nuevoEmpleado.setUsuarioAuth(nuevoAuth); 
        empleadoRepository.save(nuevoEmpleado);
    }

    public List<Empleado> listarTodosLosEmpleados() {
        return empleadoRepository.findAll();
    }

    public List<Empleado> listarEmpleadosActivos() {
        List<Empleado> todos = empleadoRepository.findAll();
        return todos.stream()
                .filter(e -> e.getEstado() != null && e.getEstado().equalsIgnoreCase("activo"))
                .toList();
    }

    public Empleado obtenerEmpleadoPorId(Integer id) {
        return empleadoRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Empleado no encontrado con ID: " + id));
    }

    public void actualizarEmpleado(com.Proyecto.Paella.DTO.Actualizar.ActualizarEmpleadoDTO actualizado) {
        Empleado empleado = empleadoRepository.findById(actualizado.getId())
                .orElseThrow(() -> new IllegalStateException("Empleado no encontrado con ID: " + actualizado.getId()));
        
        empleado.setNombre(actualizado.getNombre());
        empleado.setApellido(actualizado.getApellido());
        empleado.setFechaNacimiento(actualizado.getFechaNacimiento());
        empleado.setTelefono(actualizado.getTelefono());
        empleado.setCorreo(actualizado.getCorreo());
        empleado.setDireccion(actualizado.getDireccion());
        
        // Respetar el estado seleccionado en el formulario
        String estado = actualizado.getEstado();
        if (estado != null && !estado.isEmpty()) {
            empleado.setEstado(estado);
        }
        
        empleadoRepository.save(empleado);
    }

    /**
     * Eliminar un empleado por ID (incluye cascada sobre UsuarioAuth si aplica).
     * Metodo provisional para uso en pruebas administrativas.
     */
    public void eliminarPorId(Integer id) {
        Empleado empleado = empleadoRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Empleado no encontrado con ID: " + id));
        empleadoRepository.deleteById(id);
    }

    public Optional<Empleado> buscarPorId(Integer id_empleado_fk) {
        return empleadoRepository.findById(id_empleado_fk);
    }
}
