package com.Proyecto.Paella.repository.ClientesRPS;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class MesaRepository {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    public List<Map<String, Object>> listarMesasDisponibles() {
        String sql = "SELECT id_mesa_pk, num_mesa, capa_mesa FROM mesas_eventos WHERE estado_mesa = 'disponible' ORDER BY num_mesa";
        return jdbcTemplate.queryForList(sql);
    }
}