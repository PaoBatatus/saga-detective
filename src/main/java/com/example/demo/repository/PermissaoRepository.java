package com.example.demo.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Permissao;

public interface PermissaoRepository extends JpaRepository<Permissao, Long> {

    List<Permissao> findByDescricaoIn(Collection<String> descricoes);
}
