package com.Proyecto.Paella.repository.ClientesRPS;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class TipoEventoRepository {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    public List<Map<String, Object>> listarTiposEvento() {
        String sql = "SELECT id_tipo_evento_pk, nom_tipo_evento FROM tipos_eventos ORDER BY nom_tipo_evento";
        return jdbcTemplate.queryForList(sql);
    }
}