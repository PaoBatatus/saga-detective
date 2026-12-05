package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Pista;

public interface PistaRepository extends JpaRepository<Pista, Long> {

    List<Pista> findByCasoIdOrderByNivelRevelacao(Long casoId);
}
