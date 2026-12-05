package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.SessaoDTO;
import com.example.demo.model.Arma;
import com.example.demo.model.Caso;
import com.example.demo.model.Depoimento;
import com.example.demo.model.Motivacao;
import com.example.demo.model.Pista;
import com.example.demo.model.SessaoInvestigacao;
import com.example.demo.model.SolucaoCaso;
import com.example.demo.model.StatusSessao;
import com.example.demo.model.Suspeito;
import com.example.demo.model.Usuario;
import com.example.demo.repository.ArmaRepository;
import com.example.demo.repository.CasoRepository;
import com.example.demo.repository.DepoimentoRepository;
import com.example.demo.repository.MotivacaoRepository;
import com.example.demo.repository.SessaoInvestigacaoRepository;
import com.example.demo.repository.SolucaoCasoRepository;
import com.example.demo.repository.SuspeitoRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.exception.CasoInexistenteOuInativoException;
import com.example.demo.service.exception.RecursoNaoEncontradoException;
import com.example.demo.service.exception.RegraNegocioException;

/**
 * Regras do jogo. O dono da sessao e sempre o usuario do token (e-mail), nunca um id vindo no corpo.
 */
@Service
public class SessaoInvestigacaoService {

    private static final int PONTOS_SUSPEITO = 50;
    private static final int PONTOS_ARMA = 25;
    private static final int PONTOS_MOTIVACAO = 25;
    private static final int BONUS_POR_HORA_SOBRANDO = 5;

    @Autowired
    private CasoRepository casoRepository;

    @Autowired
    private SessaoInvestigacaoRepository sessaoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private SuspeitoRepository suspeitoRepository;

    @Autowired
    private ArmaRepository armaRepository;

    @Autowired
    private MotivacaoRepository motivacaoRepository;

    @Autowired
    private DepoimentoRepository depoimentoRepository;

    @Autowired
    private SolucaoCasoRepository solucaoCasoRepository;

    @Transactional
    public SessaoDTO.Detalhe iniciar(String email, Long casoId) {
        Usuario usuario = buscarUsuario(email);

        Caso caso = casoRepository.findById(casoId).orElse(null);
        if (caso == null || caso.isInativo()) {
            throw new CasoInexistenteOuInativoException();
        }

        if (sessaoRepository.existsByUsuarioIdAndCasoIdAndStatus(usuario.getId(), casoId,
                StatusSessao.EM_ANDAMENTO)) {
            throw new RegraNegocioException("Você já tem uma investigação em andamento neste caso.");
        }

        SessaoInvestigacao sessao = new SessaoInvestigacao();
        sessao.setUsuario(usuario);
        sessao.setCaso(caso);
        sessao.setHorasRestantes(caso.getLimiteHoras());
        sessao.setStatus(StatusSessao.EM_ANDAMENTO);
        sessao.setDataInicio(LocalDateTime.now());

        return montarDetalhe(sessaoRepository.save(sessao));
    }

    @Transactional(readOnly = true)
    public List<SessaoDTO.Resumo> minhas(String email) {
        Usuario usuario = buscarUsuario(email);
        return sessaoRepository.findByUsuarioIdOrderByDataInicioDesc(usuario.getId()).stream()
                .map(this::montarResumo)
                .toList();
    }

    @Transactional(readOnly = true)
    public SessaoDTO.Detalhe detalhar(String email, Long sessaoId) {
        return montarDetalhe(buscarDoUsuario(email, sessaoId));
    }

    @Transactional
    public SessaoDTO.Interrogatorio interrogar(String email, Long sessaoId, Long depoimentoId) {
        SessaoInvestigacao sessao = buscarDoUsuario(email, sessaoId);
        exigirEmAndamento(sessao);

        Long casoId = sessao.getCaso().getId();
        Depoimento depoimento = depoimentoRepository.findById(depoimentoId)
                .filter(d -> d.getSuspeito().getCaso().getId().equals(casoId))
                .orElseThrow(() -> new RegraNegocioException("Este depoimento não pertence ao caso da sessão."));

        // Perguntar de novo o que ja foi respondido nao custa horas
        if (!sessao.getDepoimentosDesbloqueados().contains(depoimento)) {
            if (sessao.getHorasRestantes() < depoimento.getCustoHoras()) {
                throw new RegraNegocioException("Horas insuficientes para este interrogatório.");
            }
            sessao.setHorasRestantes(sessao.getHorasRestantes() - depoimento.getCustoHoras());
            sessao.getDepoimentosDesbloqueados().add(depoimento);

            if (depoimento.getPistaDesbloqueada() != null) {
                sessao.getPistasDescobertas().add(depoimento.getPistaDesbloqueada());
            }
            sessaoRepository.save(sessao);
        }

        Pista pista = depoimento.getPistaDesbloqueada();
        SessaoDTO.PistaInfo pistaInfo = pista == null ? null
                : new SessaoDTO.PistaInfo(pista.getId(), pista.getNome(), pista.getDescricao());

        return new SessaoDTO.Interrogatorio(depoimento.getId(), depoimento.getSuspeito().getNome(),
                depoimento.getTopico(), depoimento.getTextoResposta(), pistaInfo, sessao.getHorasRestantes());
    }

    @Transactional
    public SessaoDTO.Resultado acusar(String email, Long sessaoId, SessaoDTO.AcusarRequest acusacao) {
        SessaoInvestigacao sessao = buscarDoUsuario(email, sessaoId);
        exigirEmAndamento(sessao);

        Caso caso = sessao.getCaso();
        Long casoId = caso.getId();

        Suspeito suspeito = suspeitoRepository.findById(acusacao.suspeitoId())
                .filter(s -> s.getCaso().getId().equals(casoId))
                .orElseThrow(() -> new RegraNegocioException("Este suspeito não pertence ao caso da sessão."));
        Arma arma = armaRepository.findById(acusacao.armaId())
                .filter(a -> a.getCaso().getId().equals(casoId))
                .orElseThrow(() -> new RegraNegocioException("Esta arma não pertence ao caso da sessão."));
        Motivacao motivacao = motivacaoRepository.findById(acusacao.motivacaoId())
                .filter(m -> m.getCaso().getId().equals(casoId))
                .orElseThrow(() -> new RegraNegocioException("Esta motivação não pertence ao caso da sessão."));

        SolucaoCaso solucao = solucaoCasoRepository.findById(casoId)
                .orElseThrow(() -> new RegraNegocioException("Este caso ainda não tem solução cadastrada."));

        boolean acertouSuspeito = solucao.getSuspeito().getId().equals(suspeito.getId());
        boolean acertouArma = solucao.getArma().getId().equals(arma.getId());
        boolean acertouMotivacao = solucao.getMotivacao().getId().equals(motivacao.getId());
        boolean solucionado = acertouSuspeito && acertouArma && acertouMotivacao;

        int pontos = 0;
        if (acertouSuspeito) {
            pontos += PONTOS_SUSPEITO;
        }
        if (acertouArma) {
            pontos += PONTOS_ARMA;
        }
        if (acertouMotivacao) {
            pontos += PONTOS_MOTIVACAO;
        }
        if (solucionado) {
            pontos += sessao.getHorasRestantes() * BONUS_POR_HORA_SOBRANDO;
        }
        pontos *= multiplicadorDaDificuldade(caso.getDificuldade());

        sessao.setAcusacaoSuspeito(suspeito);
        sessao.setAcusacaoArma(arma);
        sessao.setAcusacaoMotivacao(motivacao);
        sessao.setStatus(solucionado ? StatusSessao.SOLUCIONADO : StatusSessao.FALHOU);
        sessao.setPontuacao(pontos);
        sessao.setDataFim(LocalDateTime.now());
        sessaoRepository.save(sessao);

        Usuario usuario = sessao.getUsuario();
        usuario.setPontuacaoGeral(usuario.getPontuacaoGeral() + pontos);
        usuarioRepository.save(usuario);

        return new SessaoDTO.Resultado(sessao.getStatus().name(), pontos, acertouSuspeito, acertouArma,
                acertouMotivacao, solucao.getSuspeito().getNome(), solucao.getArma().getNome(),
                solucao.getMotivacao().getDescricao());
    }

    // ------------------------------------------------------------------
    // apoio
    // ------------------------------------------------------------------

    private int multiplicadorDaDificuldade(String dificuldade) {
        return switch (dificuldade) {
            case "MEDIO" -> 2;
            case "DIFICIL" -> 3;
            default -> 1;
        };
    }

    private Usuario buscarUsuario(String email) {
        return usuarioRepository.findByEmail(email).orElseThrow(RecursoNaoEncontradoException::new);
    }

    /** Sessao de outro usuario e tratada como inexistente (404), para nao revelar que ela existe. */
    private SessaoInvestigacao buscarDoUsuario(String email, Long sessaoId) {
        return sessaoRepository.findById(sessaoId)
                .filter(s -> s.getUsuario().getEmail().equals(email))
                .orElseThrow(RecursoNaoEncontradoException::new);
    }

    private void exigirEmAndamento(SessaoInvestigacao sessao) {
        if (sessao.getStatus() != StatusSessao.EM_ANDAMENTO) {
            throw new RegraNegocioException("Esta investigação já foi encerrada.");
        }
    }

    private SessaoDTO.Resumo montarResumo(SessaoInvestigacao s) {
        return new SessaoDTO.Resumo(s.getId(), s.getCaso().getId(), s.getCaso().getTitulo(),
                s.getStatus().name(), s.getHorasRestantes(), s.getPontuacao(), s.getDataInicio(),
                s.getDataFim());
    }

    private SessaoDTO.Detalhe montarDetalhe(SessaoInvestigacao sessao) {
        Caso caso = sessao.getCaso();
        Long casoId = caso.getId();

        List<SessaoDTO.SuspeitoInfo> suspeitos = suspeitoRepository.findByCasoId(casoId).stream()
                .map(s -> new SessaoDTO.SuspeitoInfo(s.getId(), s.getNome(), s.getOcupacao(), s.getBiografia(),
                        s.getRelacaoVitima(), s.getImagemUrl(), montarDepoimentos(sessao, s)))
                .toList();

        List<SessaoDTO.Opcao> armas = armaRepository.findByCasoId(casoId).stream()
                .map(a -> new SessaoDTO.Opcao(a.getId(), a.getNome()))
                .toList();

        List<SessaoDTO.Opcao> motivacoes = motivacaoRepository.findByCasoId(casoId).stream()
                .map(m -> new SessaoDTO.Opcao(m.getId(), m.getDescricao()))
                .toList();

        List<SessaoDTO.PistaInfo> pistas = sessao.getPistasDescobertas().stream()
                .sorted(Comparator.comparing(Pista::getNivelRevelacao))
                .map(p -> new SessaoDTO.PistaInfo(p.getId(), p.getNome(), p.getDescricao()))
                .toList();

        return new SessaoDTO.Detalhe(sessao.getId(), casoId, caso.getTitulo(), caso.getDescricaoCrime(),
                caso.getDificuldade(), caso.getLimiteHoras(), sessao.getStatus().name(),
                sessao.getHorasRestantes(), sessao.getPontuacao(), suspeitos, armas, motivacoes, pistas);
    }

    private List<SessaoDTO.DepoimentoInfo> montarDepoimentos(SessaoInvestigacao sessao, Suspeito suspeito) {
        return depoimentoRepository.findBySuspeitoId(suspeito.getId()).stream()
                .map(d -> {
                    boolean desbloqueado = sessao.getDepoimentosDesbloqueados().contains(d);
                    return new SessaoDTO.DepoimentoInfo(d.getId(), d.getTopico(), d.getCustoHoras(),
                            desbloqueado, desbloqueado ? d.getTextoResposta() : null);
                })
                .toList();
    }
}
