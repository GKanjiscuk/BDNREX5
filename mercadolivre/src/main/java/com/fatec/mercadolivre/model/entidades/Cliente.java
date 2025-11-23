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
@Node("Cliente")
public class Cliente {

    @Id @GeneratedValue(generatorClass = UUIDStringGenerator.class)
    private String id;

    private String nome;
    private String email;
    private String cpf;
    private String senha;

    private LocalDateTime createAt;

    @Relationship(type = "MORA_EM", direction = Relationship.Direction.OUTGOING)
    private List<Endereco> enderecos = new ArrayList<>();

    @Relationship(type = "FAVORITOU", direction = Relationship.Direction.OUTGOING)
    private List<Produto> favoritos = new ArrayList<>();

    @Relationship(type = "FEZ_COMPRA", direction = Relationship.Direction.OUTGOING)
    private List<Compra> compras = new ArrayList<>();

}