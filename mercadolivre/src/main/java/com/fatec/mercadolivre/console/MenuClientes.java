package com.fatec.mercadolivre.console;

import com.fatec.mercadolivre.model.entidades.Cliente;
import com.fatec.mercadolivre.model.entidades.Endereco;
import com.fatec.mercadolivre.service.ClienteService;
import com.fatec.mercadolivre.service.ProdutoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Component
public class MenuClientes {

    @Autowired private ClienteService clienteService;
    @Autowired private ProdutoService produtoService; // Para injeção no menuProdutos

    // Este getter público é necessário para o MenuCompras conseguir selecionar clientes
    public ClienteService getClienteService() {
        return clienteService;
    }

    private final Scanner scanner = new Scanner(System.in);

    public void exibirMenu() {
        while (true) {
            System.out.println("\n--- Menu de Clientes (Neo4j) ---");
            System.out.println("1. Cadastrar novo Cliente");
            System.out.println("2. Ler dados de um Cliente");
            System.out.println("3. Atualizar um Cliente");
            System.out.println("4. Deletar um Cliente");
            System.out.println("5. Gerenciar Produtos Favoritos");
            System.out.println("6. Listar todos os Clientes");
            System.out.println("7. Voltar ao Menu Principal");

            String escolha = scanner.nextLine();
            switch (escolha) {
                case "1": criarCliente(); break;
                case "2": lerClienteDetalhado(); break;
                case "3": atualizarCliente(); break;
                case "4": deletarCliente(); break;
                case "5": menuFavoritos(); break;
                case "6": listarTodosClientes(); break;
                case "7": return;
                default: System.out.println("Opção inválida.");
            }
        }
    }

    private void criarCliente() {
        System.out.println("\n-- Cadastro de Novos Clientes --");
        Cliente c = new Cliente();
        System.out.print("Nome completo: "); c.setNome(scanner.nextLine());
        System.out.print("CPF: "); c.setCpf(scanner.nextLine());
        System.out.print("E-mail: "); c.setEmail(scanner.nextLine());

        List<Endereco> enderecos = new ArrayList<>();
        // Lógica simplificada de endereço
        Endereco end = new Endereco();
        end.setCidade("Cidade Exemplo");
        end.setPrincipal(true);
        enderecos.add(end);

        try {
            Cliente novo = clienteService.criarCliente(c, enderecos);
            System.out.println("Cliente criado no Grafo! ID: " + novo.getId());
        } catch (Exception e) {
            System.out.println("Erro ao criar cliente: " + e.getMessage());
        }
    }

    private void lerClienteDetalhado() {
        String id = selecionarClienteId();
        if (id == null) return;

        Optional<Cliente> clienteOpt = clienteService.buscarPorId(id);
        if (clienteOpt.isPresent()) {
            Cliente cliente = clienteOpt.get();
            System.out.println("\n--- Dados Completos do Cliente ---");
            System.out.println("ID: " + cliente.getId());
            System.out.println("Nome: " + cliente.getNome());

            // Navegação no Grafo: (Cliente)-[:FAVORITOU]->(Produto)
            System.out.println("\n--- Produtos Favoritos (Relacionamento) ---");
            if (cliente.getFavoritos() != null && !cliente.getFavoritos().isEmpty()) {
                cliente.getFavoritos().forEach(produto -> {
                    System.out.println("  ⭐ " + produto.getNome() + " (R$ " + produto.getPreco() + ")");
                });
            } else {
                System.out.println("Nenhum favorito.");
            }

            System.out.println("\n--- Endereços (Nós Conectados) ---");
            if (cliente.getEnderecos() != null) {
                cliente.getEnderecos().forEach(e -> {
                    System.out.println("  📍 " + e.getCidade() + "/" + e.getEstado());
                });
            }

        } else {
            System.out.println("Cliente não encontrado.");
        }
    }

    private void atualizarCliente() {
        String id = selecionarClienteId();
        if (id == null) return;
        System.out.print("Novo e-mail: ");
        Cliente novosDados = new Cliente();
        novosDados.setEmail(scanner.nextLine());
        if (clienteService.atualizarCliente(id, novosDados) != null) System.out.println("Sucesso.");
        else System.out.println("Erro.");
    }

    private void deletarCliente() {
        String id = selecionarClienteId();
        if (id != null && clienteService.deletarCliente(id)) System.out.println("Deletado.");
        else System.out.println("Erro.");
    }

    private void listarTodosClientes() {
        System.out.println("--- Lista de Clientes ---");
        clienteService.listarTodos().forEach(c ->
                System.out.println("ID: " + c.getId() + ", Nome: " + c.getNome())
        );
    }

    public String selecionarClienteId() {
        List<Cliente> clientes = clienteService.listarTodos();
        if (clientes.isEmpty()) {
            System.out.println("\nNenhum cliente cadastrado.");
            return null;
        }
        System.out.println("\n--- Selecione o Cliente ---");
        for (int i = 0; i < clientes.size(); i++) {
            System.out.printf("%d. Nome: %s, ID: %s\n", (i + 1), clientes.get(i).getNome(), clientes.get(i).getId());
        }
        System.out.print("Digite o número (0 para cancelar): ");
        try {
            int idx = Integer.parseInt(scanner.nextLine()) - 1;
            if (idx >= 0 && idx < clientes.size()) return clientes.get(idx).getId();
        } catch (Exception e) {}
        return null;
    }

    private void menuFavoritos() {
        System.out.println("\n--- Gerenciar Favoritos ---");
        System.out.println("1. Adicionar | 2. Remover");
        String op = scanner.nextLine();
        String cliId = selecionarClienteId();
        if (cliId == null) return;

        System.out.println("Digite o ID do Produto (Copie do Menu Produtos): ");
        String prodId = scanner.nextLine();

        if (op.equals("1")) {
            if (clienteService.adicionarFavorito(cliId, prodId)) System.out.println("Relacionamento FAVORITOU criado!");
            else System.out.println("Erro ou já existe.");
        } else if (op.equals("2")) {
            if (clienteService.removerFavorito(cliId, prodId)) System.out.println("Relacionamento removido.");
            else System.out.println("Erro.");
        }
    }
}