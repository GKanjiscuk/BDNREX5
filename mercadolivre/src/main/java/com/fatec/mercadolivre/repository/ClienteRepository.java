package com.fatec.mercadolivre.repository;

import com.fatec.mercadolivre.model.entidades.Cliente;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends Neo4jRepository<Cliente, String> {

    Optional<Cliente> findByEmail(String email);

    List<Cliente> findByNomeContainingIgnoreCase(String nome);
}