package com.Proyecto.Paella.service.AdminSRV.PersonasSRV;

import com.Proyecto.Paella.DTO.Registro.RegistroClienteDTO;
import com.Proyecto.Paella.repository.adminRPS.personasRPS.ClienteRepository;
import com.Proyecto.Paella.repository.usuarios.RolRepository;
import com.Proyecto.Paella.repository.usuarios.UsuarioAuthRepository;

import Entity.Model.Cliente;
import Entity.Model.Roles.Rol;
import Entity.Model.Roles.UsuarioAuth;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ClienteService {

    // Necesitamos inyectar los tres repositorios y el encoder
    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private UsuarioAuthRepository usuarioAuthRepository;

    @Autowired
    private RolRepository rolRepository;
    
    // Necesario para encriptar la contraseña (Spring Security)
    @Autowired
    private PasswordEncoder passwordEncoder; 

    /**
     * Guarda un nuevo cliente, creando su registro de autenticación y su perfil.
     * @param registroDto Los datos del formulario de registro.
     */
    public void registrarNuevoCliente(RegistroClienteDTO registroDto) {
        
        // 1. **VALIDACIONES BÁSICAS** (pueden ser más robustas)
        // Normalizar email y password (evitar espacios y mayúsculas inesperadas)
        if (registroDto.getEmail() != null) {
            registroDto.setEmail(registroDto.getEmail().trim().toLowerCase());
        }
        if (registroDto.getPassword() != null) {
            registroDto.setPassword(registroDto.getPassword().trim());
        }

        if (!registroDto.getPassword().equals(registroDto.getPassword_confirmation())) {
            throw new IllegalStateException("Las contraseñas no coinciden.");
        }
        
        if (usuarioAuthRepository.findByNombreUsuario(registroDto.getEmail()) != null) {
             throw new IllegalStateException("El correo electrónico ya está registrado.");
        }

        if (clienteRepository.findByCorreo(registroDto.getCorreo_clien()) != null) {
            throw new IllegalStateException("El correo de contacto ya está en uso por otro cliente.");
        }
        
        // Buscar el rol 'cliente'
        Rol rolCliente = rolRepository.findByName("cliente")
                .orElseThrow(() -> new IllegalStateException("Rol 'cliente' no encontrado."));


        // 2. **CREAR ENTIDAD USUARIO AUTH (LOGIN)**
        UsuarioAuth nuevoAuth = new UsuarioAuth();
        // Usamos el email (normalizado) como nombre de usuario para el login
        nuevoAuth.setNombreUsuario(registroDto.getEmail()); 
        // ¡Cifrar la contraseña (usando la versión trim() ya aplicada arriba)!
        nuevoAuth.setContrasena(passwordEncoder.encode(registroDto.getPassword()));
        nuevoAuth.setActivo(true);
        nuevoAuth.setRol(rolCliente);
        
        // No es necesario guardar aquí, ya que el Cliente lo hará con el CascadeType.ALL
        // usuarioAuthRepository.save(nuevoAuth); 
        
        // 3. **CREAR ENTIDAD CLIENTE (PERFIL)**
        Cliente nuevoCliente = new Cliente();
        nuevoCliente.setNombre(registroDto.getNom_clien());
        nuevoCliente.setApellido(registroDto.getApellido_clien());
        nuevoCliente.setFechaNacimiento(registroDto.getFecha_naci_cliente());
        nuevoCliente.setTelefono(registroDto.getTel_cliente());
        nuevoCliente.setCorreo(registroDto.getCorreo_clien());
        nuevoCliente.setDireccion(registroDto.getDirec_clien());
        // Usar el valor enviado desde el formulario (Activo/Inactivo). Si no viene, por defecto 'Activo'.
        String estado = registroDto.getEstado_clien();
        if (estado == null || estado.isEmpty()) {
            estado = "Activo";
        }
        nuevoCliente.setEstado(estado);
        
        // **ESTABLECER EL ENLACE CLAVE:**
        nuevoCliente.setUsuarioAuth(nuevoAuth); 

        // 4. **GUARDAR EL CLIENTE**
        // Como Cliente tiene CascadeType.ALL en el UsuarioAuth, esto guarda ambos.
        clienteRepository.save(nuevoCliente); 
    }

    public List<Cliente> listarTodosLosClientes() {
        return clienteRepository.findAll();
    }

    public Cliente obtenerClientePorId(Integer id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Cliente no encontrado con ID: " + id));
    }

    public void actualizarCliente(com.Proyecto.Paella.DTO.Actualizar.ActualizarClienteDTO actualizado) {
        Cliente cliente = clienteRepository.findById(actualizado.getId())
                .orElseThrow(() -> new IllegalStateException("Cliente no encontrado con ID: " + actualizado.getId()));
        
        cliente.setNombre(actualizado.getNombre());
        cliente.setApellido(actualizado.getApellido());
        cliente.setFechaNacimiento(actualizado.getFechaNacimiento());
        cliente.setTelefono(actualizado.getTelefono());
        cliente.setCorreo(actualizado.getCorreo());
        cliente.setDireccion(actualizado.getDireccion());
        
        // Respetar el estado seleccionado en el formulario
        String estado = actualizado.getEstado();
        if (estado != null && !estado.isEmpty()) {
            cliente.setEstado(estado);
        }
        
        clienteRepository.save(cliente);
    }

    public void guardarCliente(RegistroClienteDTO registroDto) {
        // Reutilizamos la implementación existente para evitar duplicar lógica.
        // Esto valida y persiste tanto el Cliente como su UsuarioAuth.
        registrarNuevoCliente(registroDto);
    }

    /**
     * Eliminar un cliente por ID (incluye cascada sobre UsuarioAuth si aplica).
     * Metodo provisional para uso en pruebas administrativas.
     */
    public void eliminarPorId(Integer id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Cliente no encontrado con ID: " + id));
        clienteRepository.deleteById(id);
    }
}