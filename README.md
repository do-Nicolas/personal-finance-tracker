# Personal Finance Tracker

Aplicativo de controle financeiro pessoal em Java com persistência em SQLite, permitindo registro de receitas e despesas, categorização, cálculo de saldo e acompanhamento de orçamento mensal.

Projeto pessoal desenvolvido para praticar orientação a objetos, uso de BigDecimal para valores monetários, Stream API e arquitetura em camadas (UI, Service, DAO, Banco de Dados).

## Funcionalidades

- Registro de receitas e despesas, com categoria obrigatória
- Remoção de transações, com confirmação antes de excluir
- Busca de transações com filtros combináveis (período, tipo, categoria)
- Cálculo de saldo total
- Resumo de despesas agrupado por categoria, ordenado por maior gasto
- Definição de orçamento mensal e verificação se foi ultrapassado
- Persistência local em SQLite; o banco é criado automaticamente na primeira execução

## Tecnologias

- Java 25
- Maven
- JDBC + SQLite

## Estrutura do projeto

```
src/main/java/com/nicolasDomingos/finances/
├── Main.java
├── model/       # Transaction, TransactionType, Category, Budget, BudgetStatus
├── service/     # FinanceTracker: regras de negócio
├── dao/         # TransactionDAO, BudgetDAO, ConnectionFactory
├── exception/   # exceções customizadas de regra de negócio
└── ui/          # Menu
```

## Como executar

Pré-requisitos: JDK 25 e Maven instalados.

```
git clone https://github.com/do-Nicolas/personal-finance-tracker.git
cd personal-finance-tracker

mvn clean compile

mvn exec:java -Dexec.mainClass="com.nicolasDomingos.finances.Main"
```

O arquivo do banco SQLite é criado automaticamente na primeira execução.

## Regras de negócio

- Toda transação deve ter valor maior que zero.
- Toda transação deve ter uma categoria definida (inclusive receitas; existe a categoria OUTROS para casos sem categoria específica).
- O resumo por categoria considera apenas despesas.
- Só pode existir um orçamento por mês; definir um novo sobrescreve o anterior.
- Quando não há orçamento definido para o mês consultado, o sistema informa isso claramente, sem comparar contra zero.

## Decisões de design

- Valores monetários são representados com BigDecimal, e não double, para evitar erros de arredondamento em ponto flutuante. No banco, são armazenados como texto para preservar a precisão exata.
- O saldo e os resumos não são armazenados; são sempre calculados a partir do histórico de transações, evitando inconsistência entre um valor guardado e a soma real dos registros.
- A busca de transações usa um único método com filtros opcionais (período, tipo, categoria), em vez de um método fechado por filtro, permitindo combinar critérios livremente.
- A definição de orçamento usa upsert (INSERT ... ON CONFLICT) no banco, garantindo unicidade por mês sem lógica condicional adicional em código.

## Autor

Nicolas Domingos
https://github.com/do-Nicolas
