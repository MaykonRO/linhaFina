package br.com.linhafina.model;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrdemServicoService {

    @Autowired
    private OrdemServicoDAO ordemDAO;

    @Autowired
    private ClienteDAO clienteDAO;

    public List<OrdemServico> listarOrdem() {
        List<OrdemServico> ordens = ordemDAO.listarOrdem();
        for (OrdemServico ordem : ordens) {
            preencherCliente(ordem);
        }
        return ordens;
    }

    public OrdemServico obterOrdem(int id) {
        OrdemServico ordem = ordemDAO.obterOrdem(id);
        if (ordem != null) {
            preencherCliente(ordem);
        }
        return ordem;
    }

    public void salvarOrdem(OrdemServico ordem) {
        ordem.setDescricaoServico(ordem.getDescricaoServico().trim());
        if (ordem.getId() == 0) {
            ordemDAO.inserirOrdem(ordem);
        } else {
            ordemDAO.atualizarOrdem(ordem);
        }
    }

    public void excluirOrdem(int id) {
        ordemDAO.excluirOrdem(id);
    }

    public String validar(OrdemServico ordem) {
        if (ordem.getCliente() == null) {
            return "Selecione um cliente cadastrado.";
        }
        Cliente cliente = clienteDAO.obterCliente(ordem.getCliente().getId());
        if (cliente == null) {
            return "Selecione um cliente cadastrado.";
        }
        if (ordem.getDescricaoServico() == null
                || ordem.getDescricaoServico().trim().isEmpty()) {
            return "Descreva o serviço.";
        }
        if (ordem.getValor() <= 0) {
            return "Informe um valor maior que zero.";
        }
        if (ordem.getDataEntrada() == null || ordem.getDataEntrada().isEmpty()) {
            return "Informe a data de entrada.";
        }
        if (ordem.getDataPrevistaEntrega() == null || ordem.getDataPrevistaEntrega().isEmpty()) {
            return "Informe a previsão de entrega.";
        }
        if (ordem.getDataPrevistaEntrega().compareTo(ordem.getDataEntrada()) < 0) {
            return "A entrega não pode ser anterior à entrada.";
        }
        if (!statusValido(ordem.getStatus())) {
            return "Selecione um status válido.";
        }
        return "";
    }

    private void preencherCliente(OrdemServico ordem) {
        Cliente cliente = clienteDAO.obterCliente(ordem.getCliente().getId());
        ordem.setCliente(cliente);
    }

    private boolean statusValido(String status) {
        if ("PENDENTE".equals(status)) {
            return true;
        }
        if ("EM_ANDAMENTO".equals(status)) {
            return true;
        }
        if ("CONCLUIDA".equals(status)) {
            return true;
        }
        if ("CANCELADA".equals(status)) {
            return true;
        }
        return false;
    }
}
