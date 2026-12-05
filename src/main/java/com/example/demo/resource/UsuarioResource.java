package com.example.demo.resource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.UsuarioDTO;
import com.example.demo.service.UsuarioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/usuarios")
public class UsuarioResource {

    @Autowired
    private UsuarioService usuarioService;

    /** Publico: cadastro de jogador. Sempre ROLE_JOGADOR, o corpo nao escolhe perfil nem permissoes. */
    @PostMapping
    public ResponseEntity<UsuarioDTO.Perfil> cadastrar(@Valid @RequestBody UsuarioDTO.Cadastro cadastro) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.cadastrar(cadastro));
    }

    /** Dados do usuario logado (o front usa para saber nome, pontuacao e se e admin). */
    @GetMapping("/me")
    @PreAuthorize("hasAuthority('SCOPE_read')")
    public UsuarioDTO.Perfil eu(@AuthenticationPrincipal Jwt jwt) {
        return usuarioService.perfilDe(jwt.getSubject());
    }
}
