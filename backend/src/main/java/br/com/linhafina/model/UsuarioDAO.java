package br.com.linhafina.model;

import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UsuarioDAO {

    @Autowired
    private DataSource dataSource;

    private JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    public Usuario buscarPorEmail(String email) {
        String sql = "SELECT * FROM usuarios WHERE email = ? AND ativo = true";
        List<Map<String, Object>> resultado = jdbc.queryForList(sql, email);
        if (resultado.isEmpty()) {
            return null;
        }

        Map<String, Object> linha = resultado.get(0);
        Usuario usuario = new Usuario();
        usuario.setId(((Number) linha.get("id")).intValue());
        usuario.setNome((String) linha.get("nome"));
        usuario.setEmail((String) linha.get("email"));
        usuario.setSenha((String) linha.get("senha"));
        return usuario;
    }
}
