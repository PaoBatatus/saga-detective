package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.UsuarioDTO;
import com.example.demo.model.Permissao;
import com.example.demo.model.Usuario;
import com.example.demo.repository.PermissaoRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.exception.RecursoNaoEncontradoException;
import com.example.demo.service.exception.RegraNegocioException;

@Service
public class UsuarioService {

    // Permissoes de quem se cadastra pela tela publica: so joga, nao administra
    private static final List<String> PERMISSOES_JOGADOR = List.of(
            "ROLE_PESQUISAR_CASO",
            "ROLE_PESQUISAR_SUSPEITO",
            "ROLE_INICIAR_SESSAO",
            "ROLE_PESQUISAR_SESSAO");

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PermissaoRepository permissaoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioDTO.Perfil cadastrar(UsuarioDTO.Cadastro cadastro) {
        String email = cadastro.email().trim().toLowerCase();

        if (usuarioRepository.findByEmail(email).isPresent()) {
            throw new RegraNegocioException("Já existe um usuário cadastrado com este e-mail.");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(cadastro.nome().trim());
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(cadastro.senha()));
        usuario.setPerfil("ROLE_JOGADOR");
        usuario.setPermissoes(new ArrayList<>(permissaoRepository.findByDescricaoIn(PERMISSOES_JOGADOR)));

        return paraPerfil(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public UsuarioDTO.Perfil perfilDe(String email) {
        return paraPerfil(usuarioRepository.findByEmail(email).orElseThrow(RecursoNaoEncontradoException::new));
    }

    @Transactional(readOnly = true)
    public List<UsuarioDTO.RankingItem> ranking() {
        List<Usuario> melhores = usuarioRepository.findTop10ByPerfilOrderByPontuacaoGeralDesc("ROLE_JOGADOR");
        List<UsuarioDTO.RankingItem> ranking = new ArrayList<>();
        for (int i = 0; i < melhores.size(); i++) {
            Usuario u = melhores.get(i);
            ranking.add(new UsuarioDTO.RankingItem(i + 1, u.getNome(), u.getPontuacaoGeral()));
        }
        return ranking;
    }

    private UsuarioDTO.Perfil paraPerfil(Usuario u) {
        List<String> permissoes = u.getPermissoes() == null ? List.of()
                : u.getPermissoes().stream().map(Permissao::getDescricao).toList();
        return new UsuarioDTO.Perfil(u.getId(), u.getNome(), u.getEmail(), u.getPerfil(),
                u.getPontuacaoGeral(), permissoes);
    }
}
