package com.Proyecto.Paella.repository.ClientesRPS;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public class ClienteUsuarioRepository {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    /**
     * 🔐 Obtener cliente por nombre de usuario
     * Este método vincula la autenticación con el perfil del cliente
     */
    public Map<String, Object> obtenerClientePorUsername(String username) {
        String sql = "SELECT c.*, u.nombre_usuario " +
                     "FROM clientes c " +
                     "INNER JOIN usuarios_auth u ON c.id_auth_fk = u.id_auth_pk " +
                     "WHERE u.nombre_usuario = ? AND c.estado_clien = 'activo'";
        
        try {
            return jdbcTemplate.queryForMap(sql, username);
        } catch (EmptyResultDataAccessException e) {
            System.out.println("⚠️ No se encontró cliente con username: " + username);
            return null;
        } catch (Exception e) {
            System.err.println("❌ Error en consulta de cliente por username: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Obtener cliente por ID
     */
    public Map<String, Object> obtenerClientePorId(Integer idCliente) {
        String sql = "SELECT c.*, u.nombre_usuario " +
                     "FROM clientes c " +
                     "LEFT JOIN usuarios_auth u ON c.id_auth_fk = u.id_auth_pk " +
                     "WHERE c.id_clien_pk = ?";
        
        try {
            return jdbcTemplate.queryForMap(sql, idCliente);
        } catch (EmptyResultDataAccessException e) {
            System.out.println("⚠️ Cliente no encontrado con ID: " + idCliente);
            return null;
        } catch (Exception e) {
            System.err.println("❌ Error en consulta de cliente por ID: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Obtener ID del cliente desde el ID de autenticación
     */
    public Integer obtenerIdClientePorIdAuth(Integer idAuth) {
        String sql = "SELECT id_clien_pk FROM clientes WHERE id_auth_fk = ? AND estado_clien = 'activo'";
        
        try {
            return jdbcTemplate.queryForObject(sql, Integer.class, idAuth);
        } catch (EmptyResultDataAccessException e) {
            System.out.println("⚠️ Cliente no encontrado con id_auth: " + idAuth);
            return null;
        } catch (Exception e) {
            System.err.println("❌ Error al obtener ID cliente: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Verificar si un cliente existe y está activo
     */
    public boolean clienteExisteYActivo(Integer idCliente) {
        String sql = "SELECT COUNT(*) FROM clientes WHERE id_clien_pk = ? AND estado_clien = 'activo'";
        
        try {
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, idCliente);
            return count != null && count > 0;
        } catch (Exception e) {
            System.err.println("❌ Error al verificar cliente: " + e.getMessage());
            return false;
        }
    }
}