package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.AdminDTO;
import com.example.demo.model.Arma;
import com.example.demo.model.Caso;
import com.example.demo.model.Depoimento;
import com.example.demo.model.Motivacao;
import com.example.demo.model.Pista;
import com.example.demo.model.SolucaoCaso;
import com.example.demo.model.Suspeito;
import com.example.demo.repository.ArmaRepository;
import com.example.demo.repository.CasoRepository;
import com.example.demo.repository.DepoimentoRepository;
import com.example.demo.repository.MotivacaoRepository;
import com.example.demo.repository.PistaRepository;
import com.example.demo.repository.SolucaoCasoRepository;
import com.example.demo.repository.SuspeitoRepository;
import com.example.demo.service.exception.RecursoNaoEncontradoException;
import com.example.demo.service.exception.RegraNegocioException;

/** CRUD do conteudo de um caso (armas, motivacoes, pistas, depoimentos e solucao). Uso do admin. */
@Service
public class ConteudoCasoService {

    @Autowired
    private CasoRepository casoRepository;

    @Autowired
    private SuspeitoRepository suspeitoRepository;

    @Autowired
    private ArmaRepository armaRepository;

    @Autowired
    private MotivacaoRepository motivacaoRepository;

    @Autowired
    private PistaRepository pistaRepository;

    @Autowired
    private DepoimentoRepository depoimentoRepository;

    @Autowired
    private SolucaoCasoRepository solucaoCasoRepository;

    // ---------------- armas ----------------

    public List<Arma> listarArmas(Long casoId) {
        exigirCaso(casoId);
        return armaRepository.findByCasoId(casoId);
    }

    public Arma criarArma(Long casoId, AdminDTO.ArmaRequest req) {
        Arma arma = new Arma();
        arma.setCaso(exigirCaso(casoId));
        arma.setNome(req.nome());
        return armaRepository.save(arma);
    }

    public void removerArma(Long id) {
        armaRepository.delete(armaRepository.findById(id).orElseThrow(RecursoNaoEncontradoException::new));
    }

    // ---------------- motivacoes ----------------

    public List<Motivacao> listarMotivacoes(Long casoId) {
        exigirCaso(casoId);
        return motivacaoRepository.findByCasoId(casoId);
    }

    public Motivacao criarMotivacao(Long casoId, AdminDTO.MotivacaoRequest req) {
        Motivacao motivacao = new Motivacao();
        motivacao.setCaso(exigirCaso(casoId));
        motivacao.setDescricao(req.descricao());
        return motivacaoRepository.save(motivacao);
    }

    public void removerMotivacao(Long id) {
        motivacaoRepository
                .delete(motivacaoRepository.findById(id).orElseThrow(RecursoNaoEncontradoException::new));
    }

    // ---------------- pistas ----------------

    public List<Pista> listarPistas(Long casoId) {
        exigirCaso(casoId);
        return pistaRepository.findByCasoIdOrderByNivelRevelacao(casoId);
    }

    public Pista criarPista(Long casoId, AdminDTO.PistaRequest req) {
        Pista pista = new Pista();
        pista.setCaso(exigirCaso(casoId));
        copiar(req, pista);
        return pistaRepository.save(pista);
    }

    public Pista atualizarPista(Long id, AdminDTO.PistaRequest req) {
        Pista pista = pistaRepository.findById(id).orElseThrow(RecursoNaoEncontradoException::new);
        copiar(req, pista);
        return pistaRepository.save(pista);
    }

    public void removerPista(Long id) {
        pistaRepository.delete(pistaRepository.findById(id).orElseThrow(RecursoNaoEncontradoException::new));
    }

    private void copiar(AdminDTO.PistaRequest req, Pista pista) {
        pista.setNome(req.nome());
        pista.setDescricao(req.descricao());
        pista.setNivelRevelacao(req.nivelRevelacao());
        pista.setCustoHoras(req.custoHoras());
    }

    // ---------------- depoimentos ----------------

    public List<Depoimento> listarDepoimentos(Long suspeitoId) {
        exigirSuspeito(suspeitoId);
        return depoimentoRepository.findBySuspeitoId(suspeitoId);
    }

    @Transactional
    public Depoimento criarDepoimento(Long suspeitoId, AdminDTO.DepoimentoRequest req) {
        Depoimento depoimento = new Depoimento();
        depoimento.setSuspeito(exigirSuspeito(suspeitoId));
        copiar(req, depoimento);
        return depoimentoRepository.save(depoimento);
    }

    @Transactional
    public Depoimento atualizarDepoimento(Long id, AdminDTO.DepoimentoRequest req) {
        Depoimento depoimento = depoimentoRepository.findById(id).orElseThrow(RecursoNaoEncontradoException::new);
        copiar(req, depoimento);
        return depoimentoRepository.save(depoimento);
    }

    public void removerDepoimento(Long id) {
        depoimentoRepository
                .delete(depoimentoRepository.findById(id).orElseThrow(RecursoNaoEncontradoException::new));
    }

    private void copiar(AdminDTO.DepoimentoRequest req, Depoimento depoimento) {
        depoimento.setTopico(req.topico());
        depoimento.setTextoResposta(req.textoResposta());
        depoimento.setCustoHoras(req.custoHoras());

        if (req.pistaDesbloqueadaId() == null) {
            depoimento.setPistaDesbloqueada(null);
            return;
        }

        Pista pista = pistaRepository.findById(req.pistaDesbloqueadaId())
                .orElseThrow(() -> new RegraNegocioException("A pista informada não existe."));
        Long casoDoDepoimento = depoimento.getSuspeito().getCaso().getId();
        if (!pista.getCaso().getId().equals(casoDoDepoimento)) {
            throw new RegraNegocioException("A pista informada pertence a outro caso.");
        }
        depoimento.setPistaDesbloqueada(pista);
    }

    // ---------------- solucao ----------------

    public AdminDTO.SolucaoResponse buscarSolucao(Long casoId) {
        exigirCaso(casoId);
        return solucaoCasoRepository.findById(casoId).map(this::paraResponse)
                .orElseThrow(RecursoNaoEncontradoException::new);
    }

    @Transactional
    public AdminDTO.SolucaoResponse definirSolucao(Long casoId, AdminDTO.SolucaoRequest req) {
        exigirCaso(casoId);

        Suspeito suspeito = suspeitoRepository.findById(req.suspeitoId())
                .filter(s -> s.getCaso().getId().equals(casoId))
                .orElseThrow(() -> new RegraNegocioException("O suspeito informado não pertence ao caso."));
        Arma arma = armaRepository.findById(req.armaId())
                .filter(a -> a.getCaso().getId().equals(casoId))
                .orElseThrow(() -> new RegraNegocioException("A arma informada não pertence ao caso."));
        Motivacao motivacao = motivacaoRepository.findById(req.motivacaoId())
                .filter(m -> m.getCaso().getId().equals(casoId))
                .orElseThrow(() -> new RegraNegocioException("A motivação informada não pertence ao caso."));

        SolucaoCaso solucao = solucaoCasoRepository.findById(casoId).orElseGet(SolucaoCaso::new);
        solucao.setCasoId(casoId);
        solucao.setSuspeito(suspeito);
        solucao.setArma(arma);
        solucao.setMotivacao(motivacao);

        return paraResponse(solucaoCasoRepository.save(solucao));
    }

    private AdminDTO.SolucaoResponse paraResponse(SolucaoCaso s) {
        return new AdminDTO.SolucaoResponse(s.getCasoId(), s.getSuspeito().getId(), s.getSuspeito().getNome(),
                s.getArma().getId(), s.getArma().getNome(), s.getMotivacao().getId(),
                s.getMotivacao().getDescricao());
    }

    // ---------------- apoio ----------------

    private Caso exigirCaso(Long casoId) {
        return casoRepository.findById(casoId).orElseThrow(RecursoNaoEncontradoException::new);
    }

    private Suspeito exigirSuspeito(Long suspeitoId) {
        return suspeitoRepository.findById(suspeitoId).orElseThrow(RecursoNaoEncontradoException::new);
    }
}
