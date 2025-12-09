package com.Proyecto.Paella.repository.ClientesRPS;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class MenuRepository {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    public Map<String, Object> obtenerMenuPorId(Integer idMenu) {
        String sql = "SELECT * FROM menus WHERE id_menu_pk = ? AND disponible_menu = 1";
        
        try {
            return jdbcTemplate.queryForMap(sql, idMenu);
        } catch (Exception e) {
            return null;
        }
    }
    
    public List<Map<String, Object>> listarMenusDisponibles() {
        String sql = "SELECT m.id_menu_pk, m.img_menu, m.nom_menu, m.precio_menu, " +
                     "m.des_menu, m.id_tipo_menu_fk, t.nom_tipo_menu " +
                     "FROM menus m " +
                     "INNER JOIN tipos_menus t ON m.id_tipo_menu_fk = t.id_tipo_menu_pk " +
                     "WHERE m.disponible_menu = 1 " +
                     "ORDER BY t.id_tipo_menu_pk, m.nom_menu";
        
        List<Map<String, Object>> menus = jdbcTemplate.queryForList(sql);
        
        // DEBUG: Ver qué se está cargando
        System.out.println("=== MENÚS CARGADOS ===");
        menus.forEach(menu -> {
            System.out.println("Menu: " + menu.get("nom_menu") + 
                             " | Tipo: " + menu.get("id_tipo_menu_fk") +
                             " | Imagen: " + menu.get("img_menu"));
        });
        
        return menus;
    }
}