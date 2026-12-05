package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Gabarito do caso. Nunca e serializado diretamente: so o admin ve, via DTO. */
@Entity
@Table(name = "solucao_caso")
public class SolucaoCaso {

    @Id
    @Column(name = "caso_id")
    private Long casoId;

    @ManyToOne
    @JoinColumn(name = "suspeito_id")
    private Suspeito suspeito;

    @ManyToOne
    @JoinColumn(name = "arma_id")
    private Arma arma;

    @ManyToOne
    @JoinColumn(name = "motivacao_id")
    private Motivacao motivacao;

    public Long getCasoId() {
        return casoId;
    }

    public void setCasoId(Long casoId) {
        this.casoId = casoId;
    }

    public Suspeito getSuspeito() {
        return suspeito;
    }

    public void setSuspeito(Suspeito suspeito) {
        this.suspeito = suspeito;
    }

    public Arma getArma() {
        return arma;
    }

    public void setArma(Arma arma) {
        this.arma = arma;
    }

    public Motivacao getMotivacao() {
        return motivacao;
    }

    public void setMotivacao(Motivacao motivacao) {
        this.motivacao = motivacao;
    }
}
