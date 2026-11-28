package br.ufrn.imd;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Conta {
    private final String numero;
    protected double saldo;
    private final List<Transacao> historico;

    public Conta(String numero, double saldoInicial) {
        if (!Double.isFinite(saldoInicial)) {
            throw new IllegalArgumentException("O saldo inicial deve ser um numero valido.");
        }
        this.numero = numero;
        this.saldo = saldoInicial;
        this.historico = new ArrayList<>();
        if (saldoInicial > 0) {
            historico.add(new Transacao("DEPOSITO_INICIAL", saldoInicial, saldoInicial));
        }
    }

    public String getNumero() { return numero; }
    public double getSaldo() { return saldo; }
    public List<Transacao> getHistorico() { return Collections.unmodifiableList(historico); }

    public void depositar(double valor) {
        creditar(valor);
        registrarHistorico("DEPOSITO", valor);
    }

    public boolean sacar(double valor) {
        if (!retirar(valor)) {
            return false;
        }
        registrarHistorico("SAQUE", valor);
        return true;
    }

    // Altera o saldo sem registrar historico: quem chama registra a operacao.
    void creditar(double valor) {
        exigirValorPositivo(valor, "O valor do deposito deve ser positivo.");
        this.saldo += valor;
    }

    // Debita o saldo conforme as regras de cada tipo de conta, sem registrar historico.
    protected abstract boolean retirar(double valor);

    protected static void exigirValorPositivo(double valor, String mensagem) {
        if (!Double.isFinite(valor) || valor <= 0) {
            throw new IllegalArgumentException(mensagem);
        }
    }

    protected void registrarHistorico(String tipo, double valor) {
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
        System.out.printf("Saldo atual: R$ %.2f\n", saldo);
    }
}