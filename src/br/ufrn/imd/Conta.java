package br.ufrn.imd;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Conta {
    // Teto de saldo e de valor por operacao: R$ 1 bilhao, em centavos.
    public static final long SALDO_MAXIMO = 100_000_000_000L;

    private final String numero;
    protected long saldo; // em centavos
    private final List<Transacao> historico;

    public Conta(String numero, long saldoInicial) {
        if (saldoInicial < -SALDO_MAXIMO || saldoInicial > SALDO_MAXIMO) {
            throw new IllegalArgumentException("Saldo inicial fora do intervalo permitido.");
        }
        this.numero = numero;
        this.saldo = saldoInicial;
        this.historico = new ArrayList<>();
        if (saldoInicial > 0) {
            historico.add(new Transacao("DEPOSITO_INICIAL", saldoInicial, saldoInicial));
        }
    }

    public String getNumero() { return numero; }
    public long getSaldo() { return saldo; }
    public List<Transacao> getHistorico() { return Collections.unmodifiableList(historico); }

    public void depositar(long valor) {
        creditar(valor);
        registrarHistorico("DEPOSITO", valor);
    }

    public boolean sacar(long valor) {
        if (!retirar(valor)) {
            return false;
        }
        registrarHistorico("SAQUE", valor);
        return true;
    }

    // Altera o saldo sem registrar historico: quem chama registra a operacao.
    void creditar(long valor) {
        validarCredito(valor);
        this.saldo += valor;
    }

    // Lanca excecao se o valor nao puder ser creditado nesta conta.
    void validarCredito(long valor) {
        exigirValorPositivo(valor, "O valor do deposito deve ser positivo.");
        if (valor > SALDO_MAXIMO - this.saldo) {
            throw new IllegalArgumentException("A operacao excede o saldo maximo permitido.");
        }
    }

    // Debita o saldo conforme as regras de cada tipo de conta, sem registrar historico.
    protected abstract boolean retirar(long valor);

    protected static void exigirValorPositivo(long valor, String mensagem) {
        if (valor <= 0) {
            throw new IllegalArgumentException(mensagem);
        }
    }

    protected void registrarHistorico(String tipo, long valor) {
        this.historico.add(new Transacao(tipo, valor, this.saldo));
    }

    public void exibirExtrato() {
        System.out.println("\n=== Extrato da Conta: " + numero + " ===");
        if (historico.isEmpty()) {
            System.out.println("Nenhuma transacao registrada.");
        } else {
            for (Transacao t : historico) {
                System.out.println(t);
            }
        }
        System.out.printf("Saldo atual: R$ %.2f\n", Transacao.emReais(saldo));
    }
}
