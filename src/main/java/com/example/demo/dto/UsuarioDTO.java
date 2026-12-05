package com.example.demo.dto;

import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class UsuarioDTO {

    private UsuarioDTO() {
    }

    public record Cadastro(
            @NotBlank @Size(min = 2, max = 100) String nome,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(min = 6, max = 72) String senha) {
    }

    public record Perfil(Long id, String nome, String email, String perfil, Integer pontuacaoGeral,
            List<String> permissoes) {
    }

    public record RankingItem(int posicao, String nome, Integer pontuacao) {
    }
}
