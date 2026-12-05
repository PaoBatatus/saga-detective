package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Arma;

public interface ArmaRepository extends JpaRepository<Arma, Long> {

    List<Arma> findByCasoId(Long casoId);
}
