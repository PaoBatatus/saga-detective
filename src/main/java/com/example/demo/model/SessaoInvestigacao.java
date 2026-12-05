package com.example.demo.model;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Entity
@Table(name = "sessao_investigacao")
public class SessaoInvestigacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "caso_id")
    private Caso caso;

    @NotNull
    @PositiveOrZero
    @Column(name = "horas_restantes")
    private Integer horasRestantes;

    @NotNull
    @Enumerated(EnumType.STRING)
    private StatusSessao status = StatusSessao.EM_ANDAMENTO;

    @NotNull
    @Column(name = "data_inicio")
    private LocalDateTime dataInicio = LocalDateTime.now();

    @Column(name = "data_fim")
    private LocalDateTime dataFim;

    @PositiveOrZero
    private Integer pontuacao;

    @ManyToOne
    @JoinColumn(name = "acusacao_suspeito_id")
    private Suspeito acusacaoSuspeito;

    @ManyToOne
    @JoinColumn(name = "acusacao_arma_id")
    private Arma acusacaoArma;

    @ManyToOne
    @JoinColumn(name = "acusacao_motivacao_id")
    private Motivacao acusacaoMotivacao;

    // Progresso salvo da partida: depoimentos ja ouvidos e pistas ja descobertas
    @JsonIgnore
    @ManyToMany
    @JoinTable(name = "sessao_depoimento",
            joinColumns = @JoinColumn(name = "sessao_id"),
            inverseJoinColumns = @JoinColumn(name = "depoimento_id"))
    private Set<Depoimento> depoimentosDesbloqueados = new HashSet<>();

    @JsonIgnore
    @ManyToMany
    @JoinTable(name = "sessao_pista",
            joinColumns = @JoinColumn(name = "sessao_id"),
            inverseJoinColumns = @JoinColumn(name = "pista_id"))
    private Set<Pista> pistasDescobertas = new HashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Caso getCaso() {
        return caso;
    }

    public void setCaso(Caso caso) {
        this.caso = caso;
    }

    public Integer getHorasRestantes() {
        return horasRestantes;
    }

    public void setHorasRestantes(Integer horasRestantes) {
        this.horasRestantes = horasRestantes;
    }

    public StatusSessao getStatus() {
        return status;
    }

    public void setStatus(StatusSessao status) {
        this.status = status;
    }

    public LocalDateTime getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDateTime dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDateTime getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDateTime dataFim) {
        this.dataFim = dataFim;
    }

    public Integer getPontuacao() {
        return pontuacao;
    }

    public void setPontuacao(Integer pontuacao) {
        this.pontuacao = pontuacao;
    }

    public Suspeito getAcusacaoSuspeito() {
        return acusacaoSuspeito;
    }

    public void setAcusacaoSuspeito(Suspeito acusacaoSuspeito) {
        this.acusacaoSuspeito = acusacaoSuspeito;
    }

    public Arma getAcusacaoArma() {
        return acusacaoArma;
    }

    public void setAcusacaoArma(Arma acusacaoArma) {
        this.acusacaoArma = acusacaoArma;
    }

    public Motivacao getAcusacaoMotivacao() {
        return acusacaoMotivacao;
    }

    public void setAcusacaoMotivacao(Motivacao acusacaoMotivacao) {
        this.acusacaoMotivacao = acusacaoMotivacao;
    }

    public Set<Depoimento> getDepoimentosDesbloqueados() {
        return depoimentosDesbloqueados;
    }

    public void setDepoimentosDesbloqueados(Set<Depoimento> depoimentosDesbloqueados) {
        this.depoimentosDesbloqueados = depoimentosDesbloqueados;
    }

    public Set<Pista> getPistasDescobertas() {
        return pistasDescobertas;
    }

    public void setPistasDescobertas(Set<Pista> pistasDescobertas) {
        this.pistasDescobertas = pistasDescobertas;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        SessaoInvestigacao outro = (SessaoInvestigacao) obj;
        return Objects.equals(id, outro.id);
    }
}
