package com.fatec.mercadolivre.model.entidades;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;
import org.springframework.data.neo4j.core.support.UUIDStringGenerator;

import java.util.ArrayList;
import java.util.List;

@Data
@Node("Vendedor")
public class Vendedor {

    @Id @GeneratedValue(generatorClass = UUIDStringGenerator.class)
    private String id;

    private String nome;
    private String cpf;
    private String nomeLoja;
    private String cnpj;
    private String dataNasc;
    private String telefone;
    private String email;
    private String senha;

    @Relationship(type = "TEM_SEDE_EM", direction = Relationship.Direction.OUTGOING)
    private List<Endereco> enderecos = new ArrayList<>();

    @Relationship(type = "VENDE", direction = Relationship.Direction.OUTGOING)
    private List<Produto> produtosVenda = new ArrayList<>();

}