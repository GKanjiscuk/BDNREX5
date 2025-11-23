package com.fatec.mercadolivre.model.entidades;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;
import org.springframework.data.neo4j.core.support.UUIDStringGenerator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Node("Compra")
public class Compra {

    @Id @GeneratedValue(generatorClass = UUIDStringGenerator.class)
    private String id;

    private Double total;
    private LocalDateTime dataCompra = LocalDateTime.now();


    @Relationship(type = "CONTEM_ITEM", direction = Relationship.Direction.OUTGOING)
    private List<ItemCompra> itens = new ArrayList<>();
}