package com.fatec.mercadolivre.service;

import com.fatec.mercadolivre.model.entidades.Cliente;
import com.fatec.mercadolivre.model.entidades.Compra;
import com.fatec.mercadolivre.model.entidades.ItemCompra;
import com.fatec.mercadolivre.model.entidades.Produto;
import com.fatec.mercadolivre.repository.ClienteRepository;
import com.fatec.mercadolivre.repository.CompraRepository;
import com.fatec.mercadolivre.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CompraService {

    @Autowired
    private CompraRepository compraRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ProdutoRepository produtoRepository;



    public Compra registrarNovaCompra(String clienteId, List<ItemCompra> itensDados) {
        Optional<Cliente> clienteOpt = clienteRepository.findById(clienteId);

        if (!clienteOpt.isPresent()) {
            throw new IllegalArgumentException("Cliente não encontrado.");
        }

        Compra novaCompra = new Compra();
        novaCompra.setDataCompra(LocalDateTime.now());

        double totalCompra = 0.0;
        List<ItemCompra> itensRelacionamento = new ArrayList<>();

        for (ItemCompra itemReq : itensDados) {
            if(itemReq.getProduto() != null && itemReq.getProduto().getId() != null) {
                Optional<Produto> prodOpt = produtoRepository.findById(itemReq.getProduto().getId());

                if(prodOpt.isPresent()) {
                    Produto produtoReal = prodOpt.get();

                    ItemCompra novoRelacionamento = new ItemCompra();
                    novoRelacionamento.setProduto(produtoReal);
                    novoRelacionamento.setQuantidade(itemReq.getQuantidade());
                    novoRelacionamento.setPrecoUnitario(produtoReal.getPreco());

                    totalCompra += (novoRelacionamento.getPrecoUnitario() * novoRelacionamento.getQuantidade());
                    itensRelacionamento.add(novoRelacionamento);
                }
            }
        }

        novaCompra.setTotal(totalCompra);
        novaCompra.setItens(itensRelacionamento);

        Compra compraSalva = compraRepository.save(novaCompra);

        Cliente cliente = clienteOpt.get();
        cliente.getCompras().add(compraSalva);
        clienteRepository.save(cliente);

        return compraSalva;
    }

    public Optional<Compra> buscarPorId(String id) {
        return compraRepository.findById(id);
    }

    public List<Compra> listarTodas() {
        return compraRepository.findAll();
    }

    public List<Compra> listarComprasPorCliente(String clienteId) {
        return compraRepository.findByClienteId(clienteId);
    }

    public boolean deletarCompra(String id) {
        if (compraRepository.existsById(id)) {
            compraRepository.deleteById(id);
            return true;
        }
        return false;
    }
}