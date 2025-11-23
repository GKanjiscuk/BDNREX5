package com.fatec.mercadolivre.service;

import com.fatec.mercadolivre.model.entidades.Produto;
import com.fatec.mercadolivre.model.entidades.Vendedor;
import com.fatec.mercadolivre.repository.ProdutoRepository;
import com.fatec.mercadolivre.repository.VendedorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProdutoService {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private VendedorRepository vendedorRepository;

    public Produto criarProduto(Produto produto, String vendedorId) {
        Optional<Vendedor> vendedorOpt = vendedorRepository.findById(vendedorId);

        if (vendedorOpt.isPresent()) {
            Vendedor vendedor = vendedorOpt.get();
            produto.setCreateAt(LocalDateTime.now());

            Produto produtoSalvo = produtoRepository.save(produto);

            vendedor.getProdutosVenda().add(produtoSalvo);
            vendedorRepository.save(vendedor);

            return produtoSalvo;
        } else {
            throw new IllegalArgumentException("Vendedor com ID " + vendedorId + " não encontrado.");
        }
    }

    public Produto atualizarProduto(String id, Produto novosDados) {
        Optional<Produto> produtoOpt = produtoRepository.findById(id);
        if (produtoOpt.isPresent()) {
            Produto produtoAtual = produtoOpt.get();
            if (novosDados.getNome() != null) produtoAtual.setNome(novosDados.getNome());
            if (novosDados.getPreco() != null) produtoAtual.setPreco(novosDados.getPreco());
            return produtoRepository.save(produtoAtual);
        }
        return null;
    }

    public boolean deletarProduto(String id) {
        if (produtoRepository.existsById(id)) {
            produtoRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public List<Produto> listarTodos() {
        return produtoRepository.findAll();
    }

    public Optional<Produto> buscarPorId(String id) {
        return produtoRepository.findById(id);
    }

    public List<Produto> buscarPorNome(String nome) {
        return produtoRepository.findByNomeContainingIgnoreCase(nome);
    }

    public List<Produto> findByVendedorId(String vendedorId) {
        return produtoRepository.findByVendedorId(vendedorId);
    }
}