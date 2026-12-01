package br.com.linhafina;

import br.com.linhafina.model.Cliente;
import br.com.linhafina.model.ClienteService;
import br.com.linhafina.model.OrdemServico;
import br.com.linhafina.model.OrdemServicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class MenuController {

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private OrdemServicoService ordemService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("nomeUsuario", "Administração");
        return "index";
    }

    @GetMapping("/cliente")
    public String cadastrarCliente(Model model) {
        model.addAttribute("cliente", new Cliente());
        return "cliente";
    }

    @PostMapping("/cliente")
    public String cadastrarCliente(Model model, @ModelAttribute Cliente cliente) {
        String erro = clienteService.validar(cliente);
        if (!erro.isEmpty()) {
            model.addAttribute("erro", erro);
            return "cliente";
        }

        boolean edicao = cliente.getId() != 0;
        clienteService.salvarCliente(cliente);

        String mensagem;
        if (edicao) {
            mensagem = "Cliente atualizado com sucesso.";
        } else {
            mensagem = "Cliente cadastrado com sucesso.";
        }
        model.addAttribute("mensagem", mensagem);
        return "sucesso";
    }

    @GetMapping("/clientes")
    public String listarClientes(Model model) {
        model.addAttribute("clientes", clienteService.listarCliente());
        return "clientes";
    }

    @PostMapping("/cliente/editar")
    public String editarCliente(Model model, @ModelAttribute Cliente cliente) {
        Cliente clienteEncontrado = clienteService.obterCliente(cliente.getId());
        if (clienteEncontrado == null) {
            model.addAttribute("erro", "Cliente não encontrado.");
            return listarClientes(model);
        }
        model.addAttribute("cliente", clienteEncontrado);
        return "cliente";
    }

    @PostMapping("/cliente/excluir")
    public String excluirCliente(Model model, @ModelAttribute Cliente cliente) {
        boolean excluido = clienteService.excluirCliente(cliente.getId());
        if (excluido) {
            model.addAttribute("mensagem", "Cliente excluído com sucesso.");
        } else {
            model.addAttribute("erro",
                    "O cliente possui ordens de serviço e não pode ser excluído.");
        }
        return listarClientes(model);
    }

    @GetMapping("/ordem")
    public String cadastrarOrdem(Model model) {
        model.addAttribute("ordem", new OrdemServico());
        model.addAttribute("clientes", clienteService.listarCliente());
        return "ordem";
    }

    @PostMapping("/ordem")
    public String cadastrarOrdem(Model model, @ModelAttribute("ordem") OrdemServico ordem) {
        String erro = ordemService.validar(ordem);
        if (!erro.isEmpty()) {
            model.addAttribute("erro", erro);
            model.addAttribute("clientes", clienteService.listarCliente());
            return "ordem";
        }

        boolean edicao = ordem.getId() != 0;
        ordemService.salvarOrdem(ordem);

        String mensagem;
        if (edicao) {
            mensagem = "Ordem de serviço atualizada com sucesso.";
        } else {
            mensagem = "Ordem de serviço cadastrada com sucesso.";
        }
        model.addAttribute("mensagem", mensagem);
        return "sucesso";
    }

    @GetMapping("/ordens")
    public String listarOrdens(Model model) {
        model.addAttribute("ordens", ordemService.listarOrdem());
        return "ordens";
    }

    @PostMapping("/ordem/editar")
    public String editarOrdem(Model model, @ModelAttribute("ordem") OrdemServico ordem) {
        OrdemServico ordemEncontrada = ordemService.obterOrdem(ordem.getId());
        if (ordemEncontrada == null) {
            model.addAttribute("erro", "Ordem de serviço não encontrada.");
            return listarOrdens(model);
        }
        model.addAttribute("ordem", ordemEncontrada);
        model.addAttribute("clientes", clienteService.listarCliente());
        return "ordem";
    }

    @PostMapping("/ordem/excluir")
    public String excluirOrdem(Model model, @ModelAttribute("ordem") OrdemServico ordem) {
        ordemService.excluirOrdem(ordem.getId());
        model.addAttribute("mensagem", "Ordem de serviço excluída com sucesso.");
        return listarOrdens(model);
    }
}
