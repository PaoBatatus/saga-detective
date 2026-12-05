package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Motivacao;

public interface MotivacaoRepository extends JpaRepository<Motivacao, Long> {

    List<Motivacao> findByCasoId(Long casoId);
}
