package br.ufrn.imd;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class CaixaEletronico {
    private final Banco banco;
    private final long limiteDiarioSaque; // em centavos
    private long valorSacadoHoje;        // em centavos
    private LocalDate dataDosSaques;

    private int notas100;
    private int notas50;
    private int notas20;
    private int notas10;

    public CaixaEletronico(Banco banco, long limiteDiarioSaque, int n100, int n50, int n20, int n10) {
        if (limiteDiarioSaque < 0) {
            throw new IllegalArgumentException("O limite diario nao pode ser negativo.");
        }
        if (n100 < 0 || n50 < 0 || n20 < 0 || n10 < 0) {
            throw new IllegalArgumentException("O estoque de cedulas nao pode ser negativo.");
        }
        this.banco = banco;
        this.limiteDiarioSaque = limiteDiarioSaque;
        this.valorSacadoHoje = 0;
        this.dataDosSaques = LocalDate.now();
        this.notas100 = n100;
        this.notas50 = n50;
        this.notas20 = n20;
        this.notas10 = n10;
    }

    public static void main(String[] args) {
        Banco banco = inicializarDadosBanco();
        CaixaEletronico atm = new CaixaEletronico(banco, 200_000, 50, 50, 50, 50);
        atm.iniciar();
    }

    private static Banco inicializarDadosBanco() {
        Banco banco = new Banco("Banco Central JML");

        Cliente c1 = new Cliente("11122233344", "Joaremio Revoredo", "1234");
        ContaCorrente cc1 = new ContaCorrente("CC-1001", 150_000, 50_000);
        ContaPoupanca cp1 = new ContaPoupanca("CP-2001", 300_000, 50);
        banco.cadastrarCliente(c1);
        banco.cadastrarConta("11122233344", cc1);
        banco.cadastrarConta("11122233344", cp1);

        Cliente c2 = new Cliente("55566677788", "Klyfithon Paulo", "4321");
        ContaCorrente cc2 = new ContaCorrente("CC-1002", 80_000, 30_000);
        banco.cadastrarCliente(c2);
        banco.cadastrarConta("55566677788", cc2);

        return banco;
    }

    public void iniciar() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=========================================");
        System.out.println("   BEM-VINDO AO " + banco.getNome().toUpperCase());
        System.out.println("=========================================");

        while (true) {
            System.out.println("\n--- TELA DE LOGIN ---");
            System.out.print("Informe o CPF (ou 'sair' para encerrar): ");
            String cpf = scanner.nextLine().trim();

            if (cpf.equalsIgnoreCase("sair")) {
                System.out.println("Sistema encerrado. Ate logo!");
                break;
            }

            Cliente clienteCadastrado = banco.buscarCliente(cpf);
            if (clienteCadastrado != null && clienteCadastrado.isBloqueado()) {
                System.out.println("ERRO: Conta/Cliente bloqueado devido a 3 tentativas incorretas de PIN.");
                continue;
            }

            System.out.print("Informe a senha (PIN): ");
            String pin = scanner.nextLine().trim();

            Cliente cliente = banco.autenticarCliente(cpf, pin);

            if (cliente == null) {
                if (clienteCadastrado != null && clienteCadastrado.isBloqueado()) {
                    System.out.println("ERRO: Senha incorreta! Limite de 3 tentativas atingido. Cliente BLOQUEADO.");
                } else {
                    System.out.println("ERRO: CPF ou PIN incorretos.");
                }
                continue;
            }

            System.out.println("\nAutenticacao realizada com sucesso! Ola, " + cliente.getNome() + ".");
            menuCliente(scanner, cliente);
        }
        scanner.close();
    }

    private void menuCliente(Scanner scanner, Cliente cliente) {
        boolean logado = true;
        while (logado) {
            System.out.println("\n=== MENU PRINCIPAL ===");
            System.out.println("1. Consultar Saldo e Extrato");
            System.out.println("2. Realizar Saque");
            System.out.println("3. Realizar Deposito");
            System.out.println("4. Realizar Transferencia");
            System.out.println("5. Aplicar Rendimento (Conta Poupanca)");
            System.out.println("6. Sair (Logout)");
            System.out.print("Escolha uma opcao: ");

            String opcao = scanner.nextLine().trim();
            switch (opcao) {
                case "1":
                    executarConsultaExtrato(scanner, cliente);
                    break;
                case "2":
                    executarSaque(scanner, cliente);
                    break;
                case "3":
                    executarDeposito(scanner, cliente);
                    break;
                case "4":
                    executarTransferencia(scanner, cliente);
                    break;
                case "5":
                    executarAplicarRendimento(scanner, cliente);
                    break;
                case "6":
                    logado = false;
                    System.out.println("Logout efetuado com sucesso.");
                    break;
                default:
                    System.out.println("Opcao invalida.");
            }
        }
    }

    private Conta selecionarContaDoCliente(Scanner scanner, Cliente cliente) {
        if (cliente.getContas().isEmpty()) {
            System.out.println("Cliente nao possui contas associadas.");
            return null;
        }

        System.out.println("\nSuas contas:");
        for (int i = 0; i < cliente.getContas().size(); i++) {
            Conta c = cliente.getContas().get(i);
            String tipo = (c instanceof ContaCorrente) ? "Conta Corrente" : "Conta Poupanca";
            System.out.printf("[%d] %s (%s) - Saldo: R$ %.2f\n", (i + 1), c.getNumero(), tipo, Transacao.emReais(c.getSaldo()));
        }

        System.out.print("Selecione o numero da opcao da conta: ");
        try {
            int escolha = Integer.parseInt(scanner.nextLine().trim());
            if (escolha >= 1 && escolha <= cliente.getContas().size()) {
                return cliente.getContas().get(escolha - 1);
            }
        } catch (NumberFormatException e) {
            // Tratado abaixo
        }
        System.out.println("Opcao invalida.");
        return null;
    }

    private void executarConsultaExtrato(Scanner scanner, Cliente cliente) {
        Conta conta = selecionarContaDoCliente(scanner, cliente);
        if (conta != null) {
            conta.exibirExtrato();
        }
    }

    private void executarSaque(Scanner scanner, Cliente cliente) {
        Conta conta = selecionarContaDoCliente(scanner, cliente);
        if (conta == null) return;

        System.out.print("Informe o valor do saque (cedulas disponiveis: 100, 50, 20, 10): R$ ");
        try {
            long valor = lerValor(scanner);
            if (valor <= 0) {
                System.out.println("Valor de saque invalido.");
                return;
            }

            LocalDate hoje = LocalDate.now();
            if (!hoje.equals(dataDosSaques)) {
                dataDosSaques = hoje;
                valorSacadoHoje = 0;
            }

            if (valor > limiteDiarioSaque - valorSacadoHoje) {
                System.out.printf("ERRO: Saque excede o limite diario restante de R$ %.2f\n", Transacao.emReais(limiteDiarioSaque - valorSacadoHoje));
                return;
            }

            Map<Integer, Integer> cedulas = calcularCedulas(valor);
            if (cedulas == null) {
                System.out.println("ERRO: Nao e possivel fornecer esse valor com as cedulas/estoque disponiveis.");
                return;
            }

            if (conta.sacar(valor)) {
                deduzirCedulas(cedulas);
                valorSacadoHoje += valor;
                System.out.println("Saque realizado com sucesso!");
                System.out.println("Cedulas entregues:");
                for (Map.Entry<Integer, Integer> entry : cedulas.entrySet()) {
                    if (entry.getValue() > 0) {
                        System.out.printf(" - %d nota(s) de R$ %d\n", entry.getValue(), entry.getKey());
                    }
                }
            } else {
                System.out.println("ERRO: Saque recusado (saldo insuficiente, limite excedido ou limite mensal de saques da poupanca atingido).");
            }
        } catch (NumberFormatException e) {
            System.out.println("Valor informado invalido.");
        }
    }

    // Busca uma combinacao de cedulas em estoque, preferindo as maiores.
    // Retorna null se nao houver combinacao que some exatamente o valor.
    private Map<Integer, Integer> calcularCedulas(long valor) {
        if (valor % 1000 != 0) { // multiplo de R$ 10
            return null;
        }

        long total = valor / 100; // em reais
        for (int n100 = (int) Math.min(total / 100, notas100); n100 >= 0; n100--) {
            long resto100 = total - n100 * 100L;
            for (int n50 = (int) Math.min(resto100 / 50, notas50); n50 >= 0; n50--) {
                long resto50 = resto100 - n50 * 50L;
                for (int n20 = (int) Math.min(resto50 / 20, notas20); n20 >= 0; n20--) {
                    long n10 = (resto50 - n20 * 20L) / 10;
                    if (n10 <= notas10) {
                        Map<Integer, Integer> resultado = new HashMap<>();
                        resultado.put(100, n100);
                        resultado.put(50, n50);
                        resultado.put(20, n20);
                        resultado.put(10, (int) n10);
                        return resultado;
                    }
                }
            }
        }
        return null;
    }

    private void deduzirCedulas(Map<Integer, Integer> cedulas) {
        this.notas100 -= cedulas.getOrDefault(100, 0);
        this.notas50 -= cedulas.getOrDefault(50, 0);
        this.notas20 -= cedulas.getOrDefault(20, 0);
        this.notas10 -= cedulas.getOrDefault(10, 0);
    }

    // Le um valor em reais (aceita ponto ou virgula) e devolve em centavos.
    private static long lerValor(Scanner scanner) {
        String texto = scanner.nextLine().trim().replace(',', '.');
        try {
            return new BigDecimal(texto).movePointRight(2).longValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            throw new NumberFormatException("Valor informado invalido.");
        }
    }

    private void executarDeposito(Scanner scanner, Cliente cliente) {
        Conta conta = selecionarContaDoCliente(scanner, cliente);
        if (conta == null) return;

        System.out.print("Informe o valor do deposito: R$ ");
        try {
            long valor = lerValor(scanner);
            conta.depositar(valor);
            System.out.println("Deposito realizado com sucesso!");
        } catch (IllegalArgumentException e) {
            System.out.println("ERRO: " + e.getMessage());
        }
    }

    private void executarTransferencia(Scanner scanner, Cliente cliente) {
        System.out.println("\n--- Conta de Origem ---");
        Conta origem = selecionarContaDoCliente(scanner, cliente);
        if (origem == null) return;

        System.out.print("Informe o numero da conta de destino: ");
        String numDestino = scanner.nextLine().trim();

        Conta destino = banco.buscarConta(numDestino);
        if (destino == null) {
            System.out.println("ERRO: Conta de destino nao encontrada.");
            return;
        }

        System.out.print("Informe o valor da transferencia: R$ ");
        try {
            long valor = lerValor(scanner);
            if (banco.realizarTransferencia(origem, destino, valor)) {
                System.out.println("Transferencia realizada com sucesso!");
            } else {
                System.out.println("ERRO: Transferencia falhou (saldo/limite insuficiente na conta de origem).");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("ERRO: " + e.getMessage());
        }
    }

    private void executarAplicarRendimento(Scanner scanner, Cliente cliente) {
        Conta conta = selecionarContaDoCliente(scanner, cliente);
        if (conta instanceof ContaPoupanca) {
            ContaPoupanca cp = (ContaPoupanca) conta;
            if (cp.aplicarRendimento()) {
                System.out.println("Rendimento mensal aplicado com sucesso! Novo saldo: R$ " + String.format("%.2f", Transacao.emReais(cp.getSaldo())));
            } else {
                System.out.println("ERRO: Rendimento ja aplicado neste mes ou nao ha rendimento a aplicar.");
            }
        } else if (conta != null) {
            System.out.println("ERRO: Aplicacao de rendimento disponivel apenas para Conta Poupanca.");
        }
    }
}