package br.com.linhafina;

import br.com.linhafina.model.AutenticacaoService;
import br.com.linhafina.model.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class LoginController {

    @Autowired
    private AutenticacaoService autenticacaoService;

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "login";
    }

    @PostMapping("/login")
    public String entrar(Model model, @ModelAttribute Usuario usuario) {
        Usuario usuarioAutenticado = autenticacaoService.entrar(
                usuario.getEmail(), usuario.getSenha());

        if (usuarioAutenticado == null) {
            model.addAttribute("erro", "E-mail ou senha inválidos.");
            return "login";
        }

        model.addAttribute("nomeUsuario", usuarioAutenticado.getNome());
        return "index";
    }

    @GetMapping("/sair")
    public String sair(Model model) {
        return login(model);
    }
}
