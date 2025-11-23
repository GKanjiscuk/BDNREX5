package com.fatec.mercadolivre.repository;

import com.fatec.mercadolivre.model.entidades.Vendedor;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import java.util.Optional;

public interface VendedorRepository extends Neo4jRepository<Vendedor, String> {
    Optional<Vendedor> findByCnpj(String cnpj);

    Optional<Vendedor> findByNomeLojaContainingIgnoreCase(String nomeLoja);
}