package com.fatec.mercadolivre.repository;

import com.fatec.mercadolivre.model.entidades.Produto;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProdutoRepository extends Neo4jRepository<Produto, String> {

    List<Produto> findByNomeContainingIgnoreCase(String nome);

    @Query("MATCH (v:Vendedor)-[:VENDE]->(p:Produto) WHERE v.id = $vendedorId RETURN p")
    List<Produto> findByVendedorId(@Param("vendedorId") String vendedorId);

    List<Produto> findByPrecoGreaterThanEqual(Double preco);
}