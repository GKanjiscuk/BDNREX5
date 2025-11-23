package com.fatec.mercadolivre.model.entidades;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.support.UUIDStringGenerator;

import java.time.LocalDateTime;

@Data
@Node("Produto")
public class Produto {

    @Id @GeneratedValue(generatorClass = UUIDStringGenerator.class)
    private String id;

    private String nome;
    private String descricao;
    private Double preco;

    private LocalDateTime createAt = LocalDateTime.now();

}