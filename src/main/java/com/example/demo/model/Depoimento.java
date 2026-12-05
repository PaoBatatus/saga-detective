package com.example.demo.model;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "depoimento")
public class Depoimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String topico;

    @Column(name = "texto_resposta")
    private String textoResposta;

    @Column(name = "custo_horas")
    private Integer custoHoras;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "suspeito_id")
    private Suspeito suspeito;

    @ManyToOne
    @JoinColumn(name = "pista_desbloqueada_id")
    private Pista pistaDesbloqueada;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTopico() {
        return topico;
    }

    public void setTopico(String topico) {
        this.topico = topico;
    }

    public String getTextoResposta() {
        return textoResposta;
    }

    public void setTextoResposta(String textoResposta) {
        this.textoResposta = textoResposta;
    }

    public Integer getCustoHoras() {
        return custoHoras;
    }

    public void setCustoHoras(Integer custoHoras) {
        this.custoHoras = custoHoras;
    }

    public Suspeito getSuspeito() {
        return suspeito;
    }

    public void setSuspeito(Suspeito suspeito) {
        this.suspeito = suspeito;
    }

    public Pista getPistaDesbloqueada() {
        return pistaDesbloqueada;
    }

    public void setPistaDesbloqueada(Pista pistaDesbloqueada) {
        this.pistaDesbloqueada = pistaDesbloqueada;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Depoimento outro = (Depoimento) obj;
        return Objects.equals(id, outro.id);
    }
}
