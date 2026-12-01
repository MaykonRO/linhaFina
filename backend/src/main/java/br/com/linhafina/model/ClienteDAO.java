package br.com.linhafina.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ClienteDAO {

    @Autowired
    private DataSource dataSource;

    private JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    public void inserirCliente(Cliente cliente) {
        String sql = "INSERT INTO clientes(nome, telefone, email, criado_em) "
                + "VALUES (?, ?, ?, CURRENT_TIMESTAMP)";
        Object[] campos = new Object[3];
        campos[0] = cliente.getNome();
        campos[1] = cliente.getTelefone();
        campos[2] = cliente.getEmail();
        jdbc.update(sql, campos);
    }

    public void atualizarCliente(Cliente cliente) {
        String sql = "UPDATE clientes SET nome = ?, telefone = ?, email = ? WHERE id = ?";
        Object[] campos = new Object[4];
        campos[0] = cliente.getNome();
        campos[1] = cliente.getTelefone();
        campos[2] = cliente.getEmail();
        campos[3] = cliente.getId();
        jdbc.update(sql, campos);
    }

    public Cliente obterCliente(int id) {
        String sql = "SELECT * FROM clientes WHERE id = ?";
        List<Map<String, Object>> resultado = jdbc.queryForList(sql, id);
        if (resultado.isEmpty()) {
            return null;
        }
        return converterParaCliente(resultado.get(0));
    }

    public List<Cliente> listarCliente() {
        String sql = "SELECT * FROM clientes ORDER BY nome";
        List<Map<String, Object>> linhas = jdbc.queryForList(sql);
        List<Cliente> clientes = new ArrayList<>();
        for (Map<String, Object> linha : linhas) {
            clientes.add(converterParaCliente(linha));
        }
        return clientes;
    }

    public void excluirCliente(int id) {
        String sql = "DELETE FROM clientes WHERE id = ?";
        jdbc.update(sql, id);
    }

    private Cliente converterParaCliente(Map<String, Object> linha) {
        Cliente cliente = new Cliente();
        cliente.setId(((Number) linha.get("id")).intValue());
        cliente.setNome((String) linha.get("nome"));
        cliente.setTelefone((String) linha.get("telefone"));
        cliente.setEmail((String) linha.get("email"));
        return cliente;
    }
}
