package br.ufrn.imd;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Scanner;

/**
 * Caixa eletronico: autenticacao, saque com cedulas, limite diario e menu de console.
 *
 * Verificacao: a logica de negocio (estoque de cedulas e limite diario) e verificada
 * estaticamente. Os metodos de console (Scanner e System.out) e de data ficam fora da
 * verificacao estatica (skipesc).
 */
public class CaixaEletronico {
    private final /*@ spec_public non_null @*/ Banco banco;
    private final /*@ spec_public @*/ long limiteDiarioSaque; // em centavos
    private /*@ spec_public @*/ long valorSacadoHoje;        // em centavos
    private /*@ spec_public non_null @*/ LocalDate dataDosSaques;

    private /*@ spec_public @*/ int notas100;
    private /*@ spec_public @*/ int notas50;
    private /*@ spec_public @*/ int notas20;
    private /*@ spec_public @*/ int notas10;

    //@ public invariant notas100 >= 0 && notas50 >= 0 && notas20 >= 0 && notas10 >= 0;
    //@ public invariant 0 <= valorSacadoHoje && valorSacadoHoje <= limiteDiarioSaque;
    //@ public initially valorSacadoHoje == 0;
    //@ public constraint banco == \old(banco) && limiteDiarioSaque == \old(limiteDiarioSaque);
    // O estoque de cedulas so diminui.
    //@ public constraint notas100 <= \old(notas100) && notas50 <= \old(notas50) && notas20 <= \old(notas20) && notas10 <= \old(notas10);

    /*@ public normal_behavior
      @   requires limiteDiarioSaque >= 0;
      @   requires n100 >= 0 && n50 >= 0 && n20 >= 0 && n10 >= 0;
      @   assignable \nothing;
      @   ensures this.banco == banco && this.limiteDiarioSaque == limiteDiarioSaque;
      @   ensures notas100 == n100 && notas50 == n50 && notas20 == n20 && notas10 == n10;
      @ also
      @ public exceptional_behavior
      @   requires limiteDiarioSaque < 0 || n100 < 0 || n50 < 0 || n20 < 0 || n10 < 0;
      @   assignable \nothing;
      @   signals_only IllegalArgumentException;
      @*/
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
        this.dataDosSaques = hoje();
        this.notas100 = n100;
        this.notas50 = n50;
        this.notas20 = n20;
        this.notas10 = n10;
    }

    // Leitura do relogio: o resultado nao e previsivel, entao fica fora da verificacao estatica.
    /*@ private normal_behavior
      @   assignable \nothing;
      @   ensures \result != null;
      @*/
    //@ skipesc
    private static /*@ pure non_null @*/ LocalDate hoje() {
        return LocalDate.now();
    }

    //@ skipesc
    public static void main(String[] args) {
        Banco banco = inicializarDadosBanco();
        CaixaEletronico atm = new CaixaEletronico(banco, 200_000, 50, 50, 50, 50);
        atm.iniciar();
    }

    //@ skipesc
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

    //@ skipesc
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

    //@ skipesc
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

    //@ skipesc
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

    //@ skipesc
    private void executarConsultaExtrato(Scanner scanner, Cliente cliente) {
        Conta conta = selecionarContaDoCliente(scanner, cliente);
        if (conta != null) {
            conta.exibirExtrato();
        }
    }

    //@ skipesc
    private void executarSaque(Scanner scanner, Cliente cliente) {
        Conta conta = selecionarContaDoCliente(scanner, cliente);
        if (conta == null) return;

        System.out.print("Informe o valor do saque (cedulas disponiveis: 100, 50, 20, 10): R$ ");
        try {
            long valor = lerValor(scanner);
            if (valor <= 0 || valor > Conta.SALDO_MAXIMO) {
                System.out.println("Valor de saque invalido.");
                return;
            }

            renovarLimiteSeNovoDia();

            if (!cabeNoLimiteDiario(valor)) {
                System.out.printf("ERRO: Saque excede o limite diario restante de R$ %.2f\n", Transacao.emReais(limiteDiarioSaque - valorSacadoHoje));
                return;
            }

            int[] cedulas = calcularCedulas(valor);
            if (cedulas == null) {
                System.out.println("ERRO: Nao e possivel fornecer esse valor com as cedulas/estoque disponiveis.");
                return;
            }

            if (conta.sacar(valor)) {
                deduzirCedulas(cedulas);
                registrarValorSacado(valor);
                System.out.println("Saque realizado com sucesso!");
                System.out.println("Cedulas entregues:");
                int[] denominacoes = {100, 50, 20, 10};
                for (int i = 0; i < denominacoes.length; i++) {
                    if (cedulas[i] > 0) {
                        System.out.printf(" - %d nota(s) de R$ %d\n", cedulas[i], denominacoes[i]);
                    }
                }
            } else {
                System.out.println("ERRO: Saque recusado (saldo insuficiente, limite excedido ou limite mensal de saques da poupanca atingido).");
            }
        } catch (NumberFormatException e) {
            System.out.println("Valor informado invalido.");
        }
    }

    // Zera o total sacado quando o dia muda. A comparacao de datas fica fora da
    // verificacao estatica, mas o contrato e conferido em execucao (RAC).
    /*@ private normal_behavior
      @   assignable valorSacadoHoje, dataDosSaques;
      @   ensures 0 <= valorSacadoHoje && valorSacadoHoje <= limiteDiarioSaque;
      @*/
    //@ skipesc
    private void renovarLimiteSeNovoDia() {
        LocalDate hoje = hoje();
        if (hoje.toEpochDay() != dataDosSaques.toEpochDay()) {
            dataDosSaques = hoje;
            valorSacadoHoje = 0;
        }
    }

    /*@ private normal_behavior
      @   assignable \nothing;
      @   ensures \result <==> valor <= limiteDiarioSaque - valorSacadoHoje;
      @*/
    private /*@ pure @*/ boolean cabeNoLimiteDiario(long valor) {
        return valor <= limiteDiarioSaque - valorSacadoHoje;
    }

    /*@ private normal_behavior
      @   requires 0 < valor && valor <= limiteDiarioSaque - valorSacadoHoje;
      @   assignable valorSacadoHoje;
      @   ensures valorSacadoHoje == \old(valorSacadoHoje) + valor;
      @*/
    private void registrarValorSacado(long valor) {
        valorSacadoHoje += valor;
    }

    // Busca uma combinacao de cedulas em estoque, preferindo as maiores.
    // Devolve a quantidade de notas de {100, 50, 20, 10}, ou null se nao houver
    // combinacao que some exatamente o valor.
    /*@ private normal_behavior
      @   requires 0 <= valor && valor <= Conta.SALDO_MAXIMO;
      @   assignable \nothing;
      @   ensures valor % 1000 != 0 ==> \result == null;
      @   ensures \result != null ==> \result.length == 4;
      @   ensures \result != null ==> 0 <= \result[0] && \result[0] <= notas100;
      @   ensures \result != null ==> 0 <= \result[1] && \result[1] <= notas50;
      @   ensures \result != null ==> 0 <= \result[2] && \result[2] <= notas20;
      @   ensures \result != null ==> 0 <= \result[3] && \result[3] <= notas10;
      @   // a soma das notas entregues e exatamente o valor pedido (em reais)
      @   ensures \result != null ==>
      @       100L * \result[0] + 50L * \result[1] + 20L * \result[2] + 10L * \result[3] == valor / 100;
      @*/
    private int /*@ nullable @*/ [] calcularCedulas(long valor) {
        if (valor % 1000 != 0) { // multiplo de R$ 10
            return null;
        }

        int total = (int) (valor / 100); // em reais
        int max100 = total / 100 < notas100 ? total / 100 : notas100;
        //@ maintaining -1 <= n100 && n100 <= notas100 && 100 * n100 <= total;
        //@ decreases n100 + 1;
        for (int n100 = max100; n100 >= 0; n100--) {
            int resto100 = total - 100 * n100;
            int max50 = resto100 / 50 < notas50 ? resto100 / 50 : notas50;
            //@ maintaining -1 <= n50 && n50 <= notas50 && 50 * n50 <= resto100;
            //@ decreases n50 + 1;
            for (int n50 = max50; n50 >= 0; n50--) {
                int resto50 = resto100 - 50 * n50;
                int max20 = resto50 / 20 < notas20 ? resto50 / 20 : notas20;
                //@ maintaining -1 <= n20 && n20 <= notas20 && 20 * n20 <= resto50;
                //@ decreases n20 + 1;
                for (int n20 = max20; n20 >= 0; n20--) {
                    int sobra = resto50 - 20 * n20;
                    // O total e multiplo de 10, entao o que sobra tambem e.
                    //@ assert sobra >= 0 && sobra % 10 == 0;
                    int n10 = sobra / 10;
                    if (n10 <= notas10) {
                        return new int[] {n100, n50, n20, n10};
                    }
                }
            }
        }
        return null;
    }

    /*@ private normal_behavior
      @   requires cedulas.length == 4;
      @   requires 0 <= cedulas[0] && cedulas[0] <= notas100;
      @   requires 0 <= cedulas[1] && cedulas[1] <= notas50;
      @   requires 0 <= cedulas[2] && cedulas[2] <= notas20;
      @   requires 0 <= cedulas[3] && cedulas[3] <= notas10;
      @   assignable notas100, notas50, notas20, notas10;
      @   ensures notas100 == \old(notas100) - cedulas[0];
      @   ensures notas50 == \old(notas50) - cedulas[1];
      @   ensures notas20 == \old(notas20) - cedulas[2];
      @   ensures notas10 == \old(notas10) - cedulas[3];
      @*/
    private void deduzirCedulas(int[] cedulas) {
        this.notas100 -= cedulas[0];
        this.notas50 -= cedulas[1];
        this.notas20 -= cedulas[2];
        this.notas10 -= cedulas[3];
    }

    // Le um valor em reais (aceita ponto ou virgula) e devolve em centavos.
    //@ skipesc
    private static long lerValor(Scanner scanner) {
        String texto = scanner.nextLine().trim().replace(',', '.');
        try {
            return new BigDecimal(texto).movePointRight(2).longValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            throw new NumberFormatException("Valor informado invalido.");
        }
    }

    //@ skipesc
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

    //@ skipesc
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

    //@ skipesc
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
