package com.nicolasDomingos.finances.ui;

import com.nicolasDomingos.finances.exception.*;
import com.nicolasDomingos.finances.model.*;
import com.nicolasDomingos.finances.service.FinanceTracker;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Menu {
    private final FinanceTracker financeTracker;
    private final Scanner scanner;

    public Menu(FinanceTracker financeTracker) {
        this.financeTracker = financeTracker;
        this.scanner = new Scanner(System.in);
    }

    public void iniciar() {
        int opcao;
        do {
            exibirMenuPrincipal();
            opcao = lerOpcao();

            switch (opcao) {
                case 1 -> adicionarTransacao();
                case 2 -> removerTransacao();
                case 3 -> listarTodasTransacoes();
                case 4 -> buscarTransacoes();
                case 5 -> verSaldo();
                case 6 -> verResumoPorCategoria();
                case 7 -> definirOrcamento();
                case 8 -> verificarOrcamento();
                case 0 -> System.out.println("Encerrando...");
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    private void exibirMenuPrincipal() {
        System.out.println("\n=== CONTROLE FINANCEIRO ===");
        System.out.println("1 - Adicionar transação");
        System.out.println("2 - Remover transação");
        System.out.println("3 - Listar todas as transações");
        System.out.println("4 - Buscar transações (filtros)");
        System.out.println("5 - Ver saldo");
        System.out.println("6 - Ver resumo por categoria");
        System.out.println("7 - Definir orçamento mensal");
        System.out.println("8 - Verificar orçamento");
        System.out.println("0 - Sair");
        System.out.print("Escolha: ");
    }

    private int lerOpcao() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }


    private void adicionarTransacao() {
        System.out.print("Descrição: ");
        String description = scanner.nextLine().trim();

        BigDecimal amount = lerValor();
        if (amount == null) return;

        TransactionType type = lerTipo();
        if (type == null) return;

        Category category = lerCategoria();
        if (category == null) return;

        LocalDate date = lerData();
        if (date == null) return;

        try {
            financeTracker.addTransaction(description, amount, type, category, date);
            System.out.println("Transação registrada com sucesso!");
        } catch (InvalidAmountException e) {
            System.out.println("Erro: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Erro ao acessar o banco de dados.");
        }
    }

    private void removerTransacao() {
        Long id = lerId();
        if (id == null) return;

        try {
            Transaction transaction = financeTracker.getTransactionById(id);

            System.out.printf("Confirma a remoção de: [%s] %s — R$ %.2f — %s?%n",
                    transaction.getDate(), transaction.getDescription(),
                    transaction.getAmount(), transaction.getCategory());
            System.out.print("Digite 'sim' para confirmar: ");
            String confirmacao = scanner.nextLine().trim();

            if (!confirmacao.equalsIgnoreCase("sim")) {
                System.out.println("Remoção cancelada.");
                return;
            }

            financeTracker.removeTransaction(id);
            System.out.println("Transação removida com sucesso!");

        } catch (InvalidTransactionException e) {
            System.out.println("Erro: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Erro ao acessar o banco de dados.");
        }
    }


    private void listarTodasTransacoes() {
        try {
            exibirTransacoes(financeTracker.listAllTransactions());
        } catch (SQLException e) {
            System.out.println("Erro ao acessar o banco de dados.");
        }
    }

    private void buscarTransacoes() {
        System.out.println("Deixe em branco (Enter) para ignorar um filtro.");

        System.out.print("Data inicial (AAAA-MM-DD): ");
        LocalDate startDate = lerDataOpcional();

        System.out.print("Data final (AAAA-MM-DD): ");
        LocalDate endDate = lerDataOpcional();

        System.out.print("Tipo (INCOME/EXPENSE): ");
        TransactionType type = lerTipoOpcional();

        System.out.print("Categoria: ");
        Category category = lerCategoriaOpcional();

        try {
            List<Transaction> resultado = financeTracker.searchTransactions(startDate, endDate, type, category);
            exibirTransacoes(resultado);
        } catch (SQLException e) {
            System.out.println("Erro ao acessar o banco de dados.");
        }
    }

    private void exibirTransacoes(List<Transaction> transacoes) {
        if (transacoes.isEmpty()) {
            System.out.println("Nenhuma transação encontrada.");
            return;
        }
        for (Transaction t : transacoes) {
            System.out.printf("#%d [%s] %s — %s — R$ %.2f — %s (%s)%n",
                    t.getId(), t.getDate(), t.getDescription(),
                    t.getType(), t.getAmount(), t.getCategory(), t.getType());
        }
    }


    private void verSaldo() {
        try {
            BigDecimal saldo = financeTracker.calculateBalance();
            System.out.printf("Saldo atual: R$ %.2f%n", saldo);
        } catch (SQLException e) {
            System.out.println("Erro ao acessar o banco de dados.");
        }
    }

    private void verResumoPorCategoria() {
        System.out.println("Deixe em branco (Enter) para considerar todo o período.");

        System.out.print("Data inicial (AAAA-MM-DD): ");
        LocalDate startDate = lerDataOpcional();

        System.out.print("Data final (AAAA-MM-DD): ");
        LocalDate endDate = lerDataOpcional();

        try {
            Map<Category, BigDecimal> resumo = financeTracker.summarizeByCategory(startDate, endDate);

            if (resumo.isEmpty()) {
                System.out.println("Nenhuma despesa encontrada nesse período.");
                return;
            }

            List<Map.Entry<Category, BigDecimal>> entradas = new java.util.ArrayList<>(resumo.entrySet());
            entradas.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue())); // maior gasto primeiro

            System.out.println("\n=== RESUMO POR CATEGORIA ===");
            for (Map.Entry<Category, BigDecimal> entrada : entradas) {
                System.out.printf("%-15s R$ %.2f%n", entrada.getKey(), entrada.getValue());
            }
        } catch (SQLException e) {
            System.out.println("Erro ao acessar o banco de dados.");
        }
    }


    private void definirOrcamento() {
        System.out.print("Ano (AAAA): ");
        int ano = lerAno();
        if (ano < 0) return;

        System.out.print("Mês (1-12): ");
        int mes = lerMes();
        if (mes < 0) return;

        System.out.print("Valor do orçamento: ");
        BigDecimal valor = lerValor();
        if (valor == null) return;

        try {
            financeTracker.setMonthlyBudget(ano, mes, valor);
            System.out.println("Orçamento definido com sucesso!");
        } catch (InvalidAmountException e) {
            System.out.println("Erro: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Erro ao acessar o banco de dados.");
        }
    }

    private void verificarOrcamento() {
        System.out.print("Ano (AAAA): ");
        int ano = lerAno();
        if (ano < 0) return;

        System.out.print("Mês (1-12): ");
        int mes = lerMes();
        if (mes < 0) return;

        try {
            BudgetStatus status = financeTracker.checkBudget(ano, mes);

            if (!status.isBudgetDefined()) {
                System.out.println("Nenhum orçamento definido para esse mês.");
                return;
            }

            System.out.printf("Orçamento: R$ %.2f%n", status.getLimitAmount());
            System.out.printf("Gasto até agora: R$ %.2f%n", status.getSpentAmount());

            if (status.isExceeded()) {
                System.out.println("orçamento ultrapassado!");
            } else {
                System.out.println("Dentro do orçamento.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao acessar o banco de dados.");
        }
    }


    private BigDecimal lerValor() {
        System.out.print("Valor: ");
        try {
            String input = scanner.nextLine().trim().replace(",", ".");
            return new BigDecimal(input);
        } catch (NumberFormatException e) {
            System.out.println("Valor inválido.");
            return null;
        }
    }

    private TransactionType lerTipo() {
        System.out.print("Tipo (INCOME/EXPENSE): ");
        String input = scanner.nextLine().trim().toUpperCase();
        try {
            return TransactionType.valueOf(input);
        } catch (IllegalArgumentException e) {
            System.out.println("Tipo inválido.");
            return null;
        }
    }

    private Category lerCategoria() {
        System.out.println("Categorias: " + java.util.Arrays.toString(Category.values()));
        System.out.print("Categoria: ");
        String input = scanner.nextLine().trim().toUpperCase();
        try {
            return Category.valueOf(input);
        } catch (IllegalArgumentException e) {
            System.out.println("Categoria inválida.");
            return null;
        }
    }

    private LocalDate lerData() {
        System.out.print("Data (AAAA-MM-DD, Enter para hoje): ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return LocalDate.now();
        try {
            return LocalDate.parse(input);
        } catch (Exception e) {
            System.out.println("Data inválida.");
            return null;
        }
    }

    private Long lerId() {
        System.out.print("ID da transação: ");
        try {
            return Long.parseLong(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("ID inválido.");
            return null;
        }
    }

    private int lerAno() {
        try {

            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Ano inválido.");
            return -1;
        }
    }

    private int lerMes() {
        try {
            int mes = Integer.parseInt(scanner.nextLine().trim());
            if (mes < 1 || mes > 12) {
                System.out.println("Mês deve ser entre 1 e 12.");
                return -1;
            }
            return mes;
        } catch (NumberFormatException e) {
            System.out.println("Mês inválido.");
            return -1;
        }
    }



    private LocalDate lerDataOpcional() {
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return null;
        try {
            return LocalDate.parse(input);
        } catch (Exception e) {
            System.out.println("Data inválida, ignorando filtro.");
            return null;
        }
    }

    private TransactionType lerTipoOpcional() {
        String input = scanner.nextLine().trim().toUpperCase();
        if (input.isEmpty()) return null;
        try {
            return TransactionType.valueOf(input);
        } catch (IllegalArgumentException e) {
            System.out.println("Tipo inválido, ignorando filtro.");
            return null;
        }
    }

    private Category lerCategoriaOpcional() {
        String input = scanner.nextLine().trim().toUpperCase();
        if (input.isEmpty()) return null;
        try {
            return Category.valueOf(input);
        } catch (IllegalArgumentException e) {
            System.out.println("Categoria inválida, ignorando filtro.");
            return null;
        }
    }
}