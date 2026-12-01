package br.com.linhafina.model;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ClienteService {

    @Autowired
    private ClienteDAO clienteDAO;

    @Autowired
    private OrdemServicoDAO ordemDAO;

    public List<Cliente> listarCliente() {
        return clienteDAO.listarCliente();
    }

    public Cliente obterCliente(int id) {
        return clienteDAO.obterCliente(id);
    }

    public void salvarCliente(Cliente cliente) {
        cliente.setNome(cliente.getNome().trim());
        cliente.setTelefone(cliente.getTelefone().trim());
        if (cliente.getEmail() == null) {
            cliente.setEmail("");
        } else {
            cliente.setEmail(cliente.getEmail().trim());
        }

        if (cliente.getId() == 0) {
            clienteDAO.inserirCliente(cliente);
        } else {
            clienteDAO.atualizarCliente(cliente);
        }
    }

    public boolean excluirCliente(int id) {
        if (!ordemDAO.listarPorCliente(id).isEmpty()) {
            return false;
        }
        clienteDAO.excluirCliente(id);
        return true;
    }

    public String validar(Cliente cliente) {
        if (cliente.getNome() == null || cliente.getNome().trim().isEmpty()) {
            return "Informe o nome do cliente.";
        }
        if (cliente.getTelefone() == null || cliente.getTelefone().trim().length() < 10) {
            return "Informe um telefone com DDD.";
        }
        String email = cliente.getEmail();
        if (email != null && !email.trim().isEmpty()) {
            if (!email.contains("@") || !email.contains(".")) {
                return "Informe um e-mail válido.";
            }
        }
        return "";
    }
}
