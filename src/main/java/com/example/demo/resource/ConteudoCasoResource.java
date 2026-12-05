package com.example.demo.resource;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.AdminDTO;
import com.example.demo.model.Arma;
import com.example.demo.model.Depoimento;
import com.example.demo.model.Motivacao;
import com.example.demo.model.Pista;
import com.example.demo.service.ConteudoCasoService;

import jakarta.validation.Valid;

/**
 * Painel admin: monta o conteudo de um caso. Tudo aqui revela a solucao do jogo,
 * por isso exige ROLE_CADASTRAR_CASO (que o jogador nao tem).
 */
@RestController
public class ConteudoCasoResource {

    private static final String LER = "hasAuthority('ROLE_CADASTRAR_CASO') and hasAuthority('SCOPE_read')";
    private static final String ESCREVER = "hasAuthority('ROLE_CADASTRAR_CASO') and hasAuthority('SCOPE_write')";
    private static final String REMOVER = "hasAuthority('ROLE_REMOVER_CASO') and hasAuthority('SCOPE_write')";

    @Autowired
    private ConteudoCasoService service;

    // ---------------- armas ----------------

    @GetMapping("/casos/{casoId}/armas")
    @PreAuthorize(LER)
    public List<Arma> listarArmas(@PathVariable Long casoId) {
        return service.listarArmas(casoId);
    }

    @PostMapping("/casos/{casoId}/armas")
    @PreAuthorize(ESCREVER)
    public ResponseEntity<Arma> criarArma(@PathVariable Long casoId, @Valid @RequestBody AdminDTO.ArmaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criarArma(casoId, req));
    }

    @DeleteMapping("/armas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(REMOVER)
    public void removerArma(@PathVariable Long id) {
        service.removerArma(id);
    }

    // ---------------- motivacoes ----------------

    @GetMapping("/casos/{casoId}/motivacoes")
    @PreAuthorize(LER)
    public List<Motivacao> listarMotivacoes(@PathVariable Long casoId) {
        return service.listarMotivacoes(casoId);
    }

    @PostMapping("/casos/{casoId}/motivacoes")
    @PreAuthorize(ESCREVER)
    public ResponseEntity<Motivacao> criarMotivacao(@PathVariable Long casoId,
            @Valid @RequestBody AdminDTO.MotivacaoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criarMotivacao(casoId, req));
    }

    @DeleteMapping("/motivacoes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(REMOVER)
    public void removerMotivacao(@PathVariable Long id) {
        service.removerMotivacao(id);
    }

    // ---------------- pistas ----------------

    @GetMapping("/casos/{casoId}/pistas")
    @PreAuthorize(LER)
    public List<Pista> listarPistas(@PathVariable Long casoId) {
        return service.listarPistas(casoId);
    }

    @PostMapping("/casos/{casoId}/pistas")
    @PreAuthorize(ESCREVER)
    public ResponseEntity<Pista> criarPista(@PathVariable Long casoId, @Valid @RequestBody AdminDTO.PistaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criarPista(casoId, req));
    }

    @PutMapping("/pistas/{id}")
    @PreAuthorize(ESCREVER)
    public Pista atualizarPista(@PathVariable Long id, @Valid @RequestBody AdminDTO.PistaRequest req) {
        return service.atualizarPista(id, req);
    }

    @DeleteMapping("/pistas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(REMOVER)
    public void removerPista(@PathVariable Long id) {
        service.removerPista(id);
    }

    // ---------------- depoimentos ----------------

    @GetMapping("/suspeitos/{suspeitoId}/depoimentos")
    @PreAuthorize(LER)
    public List<Depoimento> listarDepoimentos(@PathVariable Long suspeitoId) {
        return service.listarDepoimentos(suspeitoId);
    }

    @PostMapping("/suspeitos/{suspeitoId}/depoimentos")
    @PreAuthorize(ESCREVER)
    public ResponseEntity<Depoimento> criarDepoimento(@PathVariable Long suspeitoId,
            @Valid @RequestBody AdminDTO.DepoimentoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criarDepoimento(suspeitoId, req));
    }

    @PutMapping("/depoimentos/{id}")
    @PreAuthorize(ESCREVER)
    public Depoimento atualizarDepoimento(@PathVariable Long id, @Valid @RequestBody AdminDTO.DepoimentoRequest req) {
        return service.atualizarDepoimento(id, req);
    }

    @DeleteMapping("/depoimentos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(REMOVER)
    public void removerDepoimento(@PathVariable Long id) {
        service.removerDepoimento(id);
    }

    // ---------------- solucao ----------------

    @GetMapping("/casos/{casoId}/solucao")
    @PreAuthorize(LER)
    public AdminDTO.SolucaoResponse buscarSolucao(@PathVariable Long casoId) {
        return service.buscarSolucao(casoId);
    }

    @PutMapping("/casos/{casoId}/solucao")
    @PreAuthorize(ESCREVER)
    public AdminDTO.SolucaoResponse definirSolucao(@PathVariable Long casoId,
            @Valid @RequestBody AdminDTO.SolucaoRequest req) {
        return service.definirSolucao(casoId, req);
    }
}
