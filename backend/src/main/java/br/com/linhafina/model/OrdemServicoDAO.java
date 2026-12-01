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
public class OrdemServicoDAO {

    @Autowired
    private DataSource dataSource;

    private JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    public void inserirOrdem(OrdemServico ordem) {
        Map<String, Object> resultado = jdbc.queryForMap("SELECT nextval('ordem_servico_seq') AS id");
        int id = ((Number) resultado.get("id")).intValue();
        ordem.setId(id);
        ordem.setCodigo(criarCodigo(id));

        String sql = "INSERT INTO ordens_servico"
                + "(id, codigo, cliente_id, descricao_servico, valor, data_entrada, "
                + "data_prevista_entrega, status, criado_em) "
                + "VALUES (?, ?, ?, ?, ?, CAST(? AS DATE), CAST(? AS DATE), ?, CURRENT_TIMESTAMP)";
        Object[] campos = new Object[8];
        campos[0] = ordem.getId();
        campos[1] = ordem.getCodigo();
        campos[2] = ordem.getCliente().getId();
        campos[3] = ordem.getDescricaoServico();
        campos[4] = ordem.getValor();
        campos[5] = ordem.getDataEntrada();
        campos[6] = ordem.getDataPrevistaEntrega();
        campos[7] = ordem.getStatus();
        jdbc.update(sql, campos);
    }

    public void atualizarOrdem(OrdemServico ordem) {
        String sql = "UPDATE ordens_servico SET cliente_id = ?, descricao_servico = ?, "
                + "valor = ?, data_entrada = CAST(? AS DATE), "
                + "data_prevista_entrega = CAST(? AS DATE), status = ? WHERE id = ?";
        Object[] campos = new Object[7];
        campos[0] = ordem.getCliente().getId();
        campos[1] = ordem.getDescricaoServico();
        campos[2] = ordem.getValor();
        campos[3] = ordem.getDataEntrada();
        campos[4] = ordem.getDataPrevistaEntrega();
        campos[5] = ordem.getStatus();
        campos[6] = ordem.getId();
        jdbc.update(sql, campos);
    }

    public OrdemServico obterOrdem(int id) {
        String sql = "SELECT * FROM ordens_servico WHERE id = ?";
        List<Map<String, Object>> resultado = jdbc.queryForList(sql, id);
        if (resultado.isEmpty()) {
            return null;
        }
        return converterParaOrdem(resultado.get(0));
    }

    public List<OrdemServico> listarOrdem() {
        return buscarOrdens("SELECT * FROM ordens_servico ORDER BY id");
    }

    public List<OrdemServico> listarPorCliente(int clienteId) {
        return buscarOrdens("SELECT * FROM ordens_servico WHERE cliente_id = ? ORDER BY id", clienteId);
    }

    public void excluirOrdem(int id) {
        String sql = "DELETE FROM ordens_servico WHERE id = ?";
        jdbc.update(sql, id);
    }

    private List<OrdemServico> buscarOrdens(String sql) {
        List<Map<String, Object>> linhas = jdbc.queryForList(sql);
        return converterLista(linhas);
    }

    private List<OrdemServico> buscarOrdens(String sql, int clienteId) {
        List<Map<String, Object>> linhas = jdbc.queryForList(sql, clienteId);
        return converterLista(linhas);
    }

    private List<OrdemServico> converterLista(List<Map<String, Object>> linhas) {
        List<OrdemServico> ordens = new ArrayList<>();
        for (Map<String, Object> linha : linhas) {
            ordens.add(converterParaOrdem(linha));
        }
        return ordens;
    }

    private OrdemServico converterParaOrdem(Map<String, Object> linha) {
        OrdemServico ordem = new OrdemServico();
        ordem.setId(((Number) linha.get("id")).intValue());
        ordem.setCodigo((String) linha.get("codigo"));

        Cliente cliente = new Cliente();
        cliente.setId(((Number) linha.get("cliente_id")).intValue());
        ordem.setCliente(cliente);

        ordem.setDescricaoServico((String) linha.get("descricao_servico"));
        ordem.setValor(Double.parseDouble(String.valueOf(linha.get("valor"))));
        ordem.setDataEntrada(String.valueOf(linha.get("data_entrada")));
        ordem.setDataPrevistaEntrega(String.valueOf(linha.get("data_prevista_entrega")));
        ordem.setStatus((String) linha.get("status"));
        return ordem;
    }

    private String criarCodigo(int id) {
        String numero = String.valueOf(id);
        while (numero.length() < 6) {
            numero = "0" + numero;
        }
        return "OS-" + numero;
    }
}
