package com.fatec.mercadolivre.console;

import com.fatec.mercadolivre.model.entidades.Vendedor;
import com.fatec.mercadolivre.service.VendedorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Component
public class MenuVendedores {

    @Autowired
    private VendedorService vendedorService;

    private final Scanner scanner = new Scanner(System.in);

    public void exibirMenu() {
        while (true) {
            System.out.println("\n--- Menu de Vendedores (Neo4j) ---");
            System.out.println("1. Cadastrar novo Vendedor");
            System.out.println("2. Ler dados de um Vendedor");
            System.out.println("3. Atualizar um Vendedor");
            System.out.println("4. Deletar um Vendedor");
            System.out.println("5. Listar todos os Vendedores");
            System.out.println("6. Voltar ao Menu Principal");

            String escolha = scanner.nextLine();
            switch (escolha) {
                case "1": criarVendedor(); break;
                case "2": lerVendedor(); break;
                case "3": atualizarVendedor(); break;
                case "4": deletarVendedor(); break;
                case "5": listarTodosVendedores(); break;
                case "6": return;
                default: System.out.println("Opção inválida.");
            }
        }
    }

    private void criarVendedor() {
        System.out.println("\n-- Cadastro de novo vendedor --");
        Vendedor v = new Vendedor();

        System.out.print("Nome completo: ");
        v.setNome(scanner.nextLine());

        // --- CORREÇÃO: ADICIONADO INPUT DE CPF ---
        System.out.print("CPF: ");
        v.setCpf(scanner.nextLine());

        System.out.print("CNPJ: ");
        v.setCnpj(scanner.nextLine());

        System.out.print("E-mail: ");
        v.setEmail(scanner.nextLine());

        // Lógica de Endereço simplificada para o menu (Seeder já faz completo)

        try {
            vendedorService.criarVendedor(v);
            System.out.println("Vendedor criado no Grafo!");
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void lerVendedor() {
        String id = selecionarVendedorId();
        if (id == null) return;

        Optional<Vendedor> vendedorOpt = vendedorService.buscarPorId(id);
        if (vendedorOpt.isPresent()) {
            Vendedor v = vendedorOpt.get();
            System.out.println("\n--- Dados do Vendedor ---");
            System.out.println("ID: " + v.getId());
            System.out.println("Nome: " + v.getNome());
            System.out.println("CPF: " + v.getCpf()); // Mostrando CPF na leitura também
            System.out.println("CNPJ: " + v.getCnpj());
            System.out.println("Loja: " + v.getNomeLoja());

            // Exibir produtos que ele vende (via relacionamento)
            if (v.getProdutosVenda() != null && !v.getProdutosVenda().isEmpty()) {
                System.out.println("Produtos à venda (Grafo):");
                v.getProdutosVenda().forEach(p -> System.out.println(" - " + p.getNome()));
            }
        } else {
            System.out.println("Vendedor não encontrado.");
        }
    }

    private void atualizarVendedor() {
        String id = selecionarVendedorId();
        if (id == null) return;

        System.out.print("Novo e-mail: ");
        Vendedor novosDados = new Vendedor();
        novosDados.setEmail(scanner.nextLine());

        if (vendedorService.atualizarVendedor(id, novosDados) != null) {
            System.out.println("Vendedor atualizado.");
        } else {
            System.out.println("Erro ao atualizar.");
        }
    }

    private void deletarVendedor() {
        String id = selecionarVendedorId();
        if (id == null) return;
        if (vendedorService.deletarVendedor(id)) System.out.println("Vendedor deletado.");
        else System.out.println("Erro.");
    }

    private void listarTodosVendedores() {
        System.out.println("--- Lista de Vendedores ---");
        vendedorService.listarTodos().forEach(v ->
                System.out.println("ID: " + v.getId() + ", Nome: " + v.getNome() + ", CNPJ: " + v.getCnpj())
        );
    }

    public String selecionarVendedorId() {
        List<Vendedor> lista = vendedorService.listarTodos();
        if (lista.isEmpty()) {
            System.out.println("\nNenhum vendedor cadastrado.");
            return null;
        }

        System.out.println("\n--- Selecione um Vendedor ---");
        for (int i = 0; i < lista.size(); i++) {
            // Adicionei o CPF na listagem para facilitar a identificação
            System.out.printf("%d. Nome: %s (CNPJ: %s)\n", (i+1), lista.get(i).getNome(), lista.get(i).getCnpj());
        }

        System.out.print("Digite o número (ou '0' para cancelar): ");
        try {
            int idx = Integer.parseInt(scanner.nextLine()) - 1;
            if (idx >= 0 && idx < lista.size()) return lista.get(idx).getId();
        } catch (Exception e) {}

        System.out.println("Inválido.");
        return null;
    }
}