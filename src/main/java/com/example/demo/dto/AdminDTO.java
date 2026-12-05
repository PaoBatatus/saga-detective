package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Contratos do painel admin (conteudo dos casos). */
public final class AdminDTO {

    private AdminDTO() {
    }

    public record ArmaRequest(@NotBlank @Size(max = 100) String nome) {
    }

    public record MotivacaoRequest(@NotBlank @Size(max = 255) String descricao) {
    }

    public record PistaRequest(
            @NotBlank @Size(max = 100) String nome,
            @NotBlank String descricao,
            @NotNull @Positive Integer nivelRevelacao,
            @NotNull @PositiveOrZero Integer custoHoras) {
    }

    public record DepoimentoRequest(
            @NotBlank @Size(max = 150) String topico,
            @NotBlank String textoResposta,
            Long pistaDesbloqueadaId,
            @NotNull @PositiveOrZero Integer custoHoras) {
    }

    public record SolucaoRequest(@NotNull Long suspeitoId, @NotNull Long armaId, @NotNull Long motivacaoId) {
    }

    public record SolucaoResponse(Long casoId, Long suspeitoId, String suspeito, Long armaId, String arma,
            Long motivacaoId, String motivacao) {
    }
}
