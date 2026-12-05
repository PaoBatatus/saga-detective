package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.SessaoInvestigacao;
import com.example.demo.model.StatusSessao;

public interface SessaoInvestigacaoRepository extends JpaRepository<SessaoInvestigacao, Long> {

    List<SessaoInvestigacao> findByUsuarioId(Long usuarioId);

    List<SessaoInvestigacao> findByUsuarioIdOrderByDataInicioDesc(Long usuarioId);

    boolean existsByUsuarioIdAndCasoIdAndStatus(Long usuarioId, Long casoId, StatusSessao status);
}
