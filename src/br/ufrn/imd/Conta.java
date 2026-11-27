package br.ufrn.imd;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Conta {
    private final String numero;
    protected double saldo;
    private final List<Transacao> historico;

    public Conta(String numero, double saldoInicial) {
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
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor do deposito deve ser positivo.");
        }
        this.saldo += valor;
        this.historico.add(new Transacao("DEPOSITO", valor, this.saldo));
    }

    public abstract boolean sacar(double valor);

    protected void registrarSaqueHistorico(double valor) {
        this.historico.add(new Transacao("SAQUE", valor, this.saldo));
    }

    protected void registrarTransferenciaHistorico(String tipo, double valor) {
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