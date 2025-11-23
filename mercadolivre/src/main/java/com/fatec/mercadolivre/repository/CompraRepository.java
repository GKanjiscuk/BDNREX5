package com.fatec.mercadolivre.repository;

import com.fatec.mercadolivre.model.entidades.Compra;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CompraRepository extends Neo4jRepository<Compra, String> {

    @Query("MATCH (c:Cliente)-[:FEZ_COMPRA]->(co:Compra) WHERE c.id = $clienteId RETURN co")
    List<Compra> findByClienteId(@Param("clienteId") String clienteId);

    List<Compra> findByTotalGreaterThan(Double total);
}