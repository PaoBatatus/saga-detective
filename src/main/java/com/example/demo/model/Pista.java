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
@Table(name = "pista")
public class Pista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    private String descricao;

    @Column(name = "nivel_revelacao")
    private Integer nivelRevelacao;

    @Column(name = "custo_horas")
    private Integer custoHoras;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "caso_id")
    private Caso caso;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Integer getNivelRevelacao() {
        return nivelRevelacao;
    }

    public void setNivelRevelacao(Integer nivelRevelacao) {
        this.nivelRevelacao = nivelRevelacao;
    }

    public Integer getCustoHoras() {
        return custoHoras;
    }

    public void setCustoHoras(Integer custoHoras) {
        this.custoHoras = custoHoras;
    }

    public Caso getCaso() {
        return caso;
    }

    public void setCaso(Caso caso) {
        this.caso = caso;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Pista outra = (Pista) obj;
        return Objects.equals(id, outra.id);
    }
}
