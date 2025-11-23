package com.fatec.mercadolivre.model.entidades;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.RelationshipProperties;
import org.springframework.data.neo4j.core.schema.TargetNode;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;

@Data
@RelationshipProperties
public class ItemCompra {

    @Id @GeneratedValue
    private Long id;

    @TargetNode
    private Produto produto;

    private int quantidade;
    private Double precoUnitario;
}