package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Depoimento;

public interface DepoimentoRepository extends JpaRepository<Depoimento, Long> {

    List<Depoimento> findBySuspeitoId(Long suspeitoId);
}
