package com.fatec.mercadolivre.model.entidades;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.support.UUIDStringGenerator;

@Data
@Node("Endereco")
public class Endereco {

    @Id @GeneratedValue(generatorClass = UUIDStringGenerator.class)
    private String id;

    private String enderecoIdInterno;

    private String estado;
    private String cidade;
    private String cep;
    private boolean principal;
}