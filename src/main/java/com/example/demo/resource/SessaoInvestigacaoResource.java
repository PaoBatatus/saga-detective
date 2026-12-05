package com.example.demo.resource;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.SessaoDTO;
import com.example.demo.event.RecursoCriadoEvent;
import com.example.demo.service.SessaoInvestigacaoService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/sessoes")
public class SessaoInvestigacaoResource {

    private static final String LER = "hasAuthority('ROLE_PESQUISAR_SESSAO') and hasAuthority('SCOPE_read')";
    private static final String JOGAR = "hasAuthority('ROLE_INICIAR_SESSAO') and hasAuthority('SCOPE_write')";

    @Autowired
    private SessaoInvestigacaoService sessaoService;

    @Autowired
    private ApplicationEventPublisher publisher;

    /** Historico do usuario logado. Vem antes de /{id} na leitura, mas o Spring prefere o caminho literal. */
    @GetMapping("/minhas")
    @PreAuthorize(LER)
    public List<SessaoDTO.Resumo> minhas(@AuthenticationPrincipal Jwt jwt) {
        return sessaoService.minhas(jwt.getSubject());
    }

    @GetMapping("/{id}")
    @PreAuthorize(LER)
    public SessaoDTO.Detalhe detalhar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return sessaoService.detalhar(jwt.getSubject(), id);
    }

    @PostMapping
    @PreAuthorize(JOGAR)
    public ResponseEntity<SessaoDTO.Detalhe> iniciar(@Valid @RequestBody SessaoDTO.IniciarRequest request,
            @AuthenticationPrincipal Jwt jwt, HttpServletResponse response) {
        SessaoDTO.Detalhe sessao = sessaoService.iniciar(jwt.getSubject(), request.casoId());

        publisher.publishEvent(new RecursoCriadoEvent(this, response, sessao.id()));

        return ResponseEntity.status(HttpStatus.CREATED).body(sessao);
    }

    @PostMapping("/{id}/interrogar")
    @PreAuthorize(JOGAR)
    public SessaoDTO.Interrogatorio interrogar(@PathVariable Long id,
            @Valid @RequestBody SessaoDTO.InterrogarRequest request, @AuthenticationPrincipal Jwt jwt) {
        return sessaoService.interrogar(jwt.getSubject(), id, request.depoimentoId());
    }

    @PostMapping("/{id}/acusar")
    @PreAuthorize(JOGAR)
    public SessaoDTO.Resultado acusar(@PathVariable Long id, @Valid @RequestBody SessaoDTO.AcusarRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return sessaoService.acusar(jwt.getSubject(), id, request);
    }
}
