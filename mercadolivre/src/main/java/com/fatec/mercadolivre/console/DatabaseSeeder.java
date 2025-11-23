package com.fatec.mercadolivre.console;

import com.fatec.mercadolivre.model.entidades.*;
import com.fatec.mercadolivre.repository.ClienteRepository;
import com.fatec.mercadolivre.repository.CompraRepository;
import com.fatec.mercadolivre.repository.ProdutoRepository;
import com.fatec.mercadolivre.repository.VendedorRepository;
import com.fatec.mercadolivre.service.ClienteService;
import com.fatec.mercadolivre.service.VendedorService;
import com.fatec.mercadolivre.service.ProdutoService;
import com.fatec.mercadolivre.service.CompraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class DatabaseSeeder {

    @Autowired private ClienteService clienteService;
    @Autowired private VendedorService vendedorService;
    @Autowired private ProdutoService produtoService;
    @Autowired private CompraService compraService;

    @Autowired private ClienteRepository clienteRepository;
    @Autowired private VendedorRepository vendedorRepository;
    @Autowired private ProdutoRepository produtoRepository;
    @Autowired private CompraRepository compraRepository;

    public void popularBancoDeDados() {
        System.out.println("---------------------------------------------");
        System.out.println("⚙️  INICIANDO POPULAÇÃO NO NEO4J...");
        System.out.println("---------------------------------------------");

        limparBancoDeDados();

        // 1. POPULAR VENDEDORES
        Vendedor v1 = criarVendedor("João da Silva", "001.111.222-33", "ShopTech", "11.111.111/0001-11");
        Vendedor v2 = criarVendedor("Maria Oliveira", "444.555.666-77", "CasaDecor", "22.222.222/0001-22");

        // 2. POPULAR CLIENTES
        Cliente c1 = criarCliente("Vinicius Santos", "999.888.777-66", "vinicius@gmail.com");
        Cliente c2 = criarCliente("Ana Souza", "123.456.789-00", "ana.souza@outlook.com");

        // 3. POPULAR PRODUTOS (Agora o Produto é ligado ao Vendedor via Service)
        Produto p1 = criarProduto("Notebook Gamer X", "Alta performance para jogos.", 5500.00, v1.getId());
        Produto p2 = criarProduto("Mouse Sem Fio", "Ergonômico e preciso.", 120.00, v1.getId());
        Produto p3 = criarProduto("Conjunto de Taças", "Vidro cristalino, 6 unidades.", 89.90, v2.getId());
        Produto p4 = criarProduto("Luminária LED", "Com ajuste de cor.", 210.50, v2.getId());

        // 4. FAVORITOS (Cria relacionamento [:FAVORITOU])
        if (p1 != null) clienteService.adicionarFavorito(c1.getId(), p1.getId());
        if (p3 != null) clienteService.adicionarFavorito(c1.getId(), p3.getId());
        System.out.println("✓ Favoritos adicionados ao Cliente 1.");

        // 5. POPULAR COMPRAS (Ajustado para Neo4j Relationship)
        List<ItemCompra> itensCompra = new ArrayList<>();

        if (p2 != null) {
            ItemCompra item1 = new ItemCompra();
            item1.setProduto(p2); // Neo4j: Linka o objeto, não o ID
            item1.setPrecoUnitario(p2.getPreco());
            item1.setQuantidade(2);
            itensCompra.add(item1);
        }

        if (p4 != null) {
            ItemCompra item2 = new ItemCompra();
            item2.setProduto(p4); // Neo4j: Linka o objeto
            item2.setPrecoUnitario(p4.getPreco());
            item2.setQuantidade(1);
            itensCompra.add(item2);
        }

        compraService.registrarNovaCompra(c1.getId(), itensCompra);
        System.out.println("✓ Compra registrada para o Cliente 1.");

        System.out.println("---------------------------------------------");
        System.out.println("✅ POPULAÇÃO NO GRAFO CONCLUÍDA.");
        System.out.println("---------------------------------------------");
    }

    private void limparBancoDeDados() {
        clienteRepository.deleteAll();
        vendedorRepository.deleteAll();
        produtoRepository.deleteAll();
        compraRepository.deleteAll();
        System.out.println("✓ Grafo limpo.");
    }

    private Cliente criarCliente(String nome, String cpf, String email) {
        Cliente c = new Cliente();
        c.setNome(nome); c.setCpf(cpf); c.setEmail(email);

        Endereco end = new Endereco();
        // ID interno gerado manualmente se não for @GeneratedValue do Neo4j
        end.setEnderecoIdInterno(UUID.randomUUID().toString());
        end.setCidade("SJCampos"); end.setEstado("SP"); end.setPrincipal(true);

        return clienteService.criarCliente(c, Arrays.asList(end));
    }

    private Vendedor criarVendedor(String nome, String cpf, String nomeLoja, String cnpj) {
        Vendedor v = new Vendedor();
        v.setNome(nome); v.setCpf(cpf);
        v.setNomeLoja(nomeLoja); v.setCnpj(cnpj);
        v.setEmail(nome.toLowerCase().replace(" ", ".") + "@loja.com");

        Endereco end = new Endereco();
        end.setEnderecoIdInterno(UUID.randomUUID().toString());
        end.setCidade("São Paulo"); end.setEstado("SP"); end.setPrincipal(true);
        v.setEnderecos(Arrays.asList(end));

        return vendedorService.criarVendedor(v);
    }

    private Produto criarProduto(String nome, String descricao, double preco, String vendedorId) {
        Produto p = new Produto();
        p.setNome(nome); p.setDescricao(descricao); p.setPreco(preco);
        try {
            return produtoService.criarProduto(p, vendedorId);
        } catch (Exception e) {
            System.err.println("Erro ao criar produto: " + e.getMessage());
            return null;
        }
    }
}