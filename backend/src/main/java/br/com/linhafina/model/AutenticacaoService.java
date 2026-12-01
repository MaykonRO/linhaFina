package br.com.linhafina.model;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AutenticacaoService {

    @Autowired
    private UsuarioDAO usuarioDAO;

    public Usuario entrar(String email, String senha) {
        if (email == null || senha == null) {
            return null;
        }

        Usuario usuario = usuarioDAO.buscarPorEmail(email.trim());
        if (usuario == null) {
            return null;
        }
        if (!usuario.getSenha().equals(senha)) {
            return null;
        }

        return new Usuario(usuario.getId(), usuario.getNome(), usuario.getEmail());
    }
}
