package com.Proyecto.Paella.repository.ClientesRPS;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class BarrioRepository {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    public List<Map<String, Object>> listarBarrios() {
        String sql = "SELECT id_barrio_pk, nom_barrio FROM barrios ORDER BY nom_barrio";
        return jdbcTemplate.queryForList(sql);
    }
}