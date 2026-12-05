package com.example.demo.dto;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.NotNull;

/** Contratos da partida. Nenhum deles carrega o gabarito do caso. */
public final class SessaoDTO {

    private SessaoDTO() {
    }

    // ---- entradas ----
    public record IniciarRequest(@NotNull Long casoId) {
    }

    public record InterrogarRequest(@NotNull Long depoimentoId) {
    }

    public record AcusarRequest(@NotNull Long suspeitoId, @NotNull Long armaId, @NotNull Long motivacaoId) {
    }

    // ---- saidas ----
    public record Resumo(Long id, Long casoId, String casoTitulo, String status, Integer horasRestantes,
            Integer pontuacao, LocalDateTime dataInicio, LocalDateTime dataFim) {
    }

    public record PistaInfo(Long id, String nome, String descricao) {
    }

    /** texto so vem preenchido quando o depoimento ja foi desbloqueado. */
    public record DepoimentoInfo(Long id, String topico, Integer custoHoras, boolean desbloqueado, String texto) {
    }

    public record SuspeitoInfo(Long id, String nome, String ocupacao, String biografia, String relacaoVitima,
            String imagemUrl, List<DepoimentoInfo> depoimentos) {
    }

    public record Opcao(Long id, String nome) {
    }

    public record Detalhe(Long id, Long casoId, String casoTitulo, String descricaoCrime, String dificuldade,
            Integer limiteHoras, String status, Integer horasRestantes, Integer pontuacao,
            List<SuspeitoInfo> suspeitos, List<Opcao> armas, List<Opcao> motivacoes, List<PistaInfo> pistas) {
    }

    public record Interrogatorio(Long depoimentoId, String suspeito, String topico, String texto,
            PistaInfo pistaDescoberta, Integer horasRestantes) {
    }

    /** A solucao so aparece aqui, depois que a sessao foi encerrada pela acusacao. */
    public record Resultado(String status, Integer pontuacao, boolean acertouSuspeito, boolean acertouArma,
            boolean acertouMotivacao, String culpado, String arma, String motivacao) {
    }
}
