package br.ufrn.imd;

import java.time.YearMonth;

public class ContaPoupanca extends Conta {
    private double taxaRendimento;
    private int saquesRealizadosNoMes;
    private YearMonth mesDosSaques;
    private YearMonth mesUltimoRendimento;
    private static final int LIMITE_SAQUES_MES = 3;

    public ContaPoupanca(String numero, double saldoInicial, double taxaRendimento) {
        super(numero, saldoInicial);
        if (saldoInicial < 0) {
            throw new IllegalArgumentException("O saldo da poupanca nao pode ser negativo.");
        }
        if (!Double.isFinite(taxaRendimento) || taxaRendimento < 0) {
            throw new IllegalArgumentException("A taxa de rendimento nao pode ser negativa.");
        }
        this.taxaRendimento = taxaRendimento;
        this.saquesRealizadosNoMes = 0;
        this.mesDosSaques = YearMonth.now();
        this.mesUltimoRendimento = null;
    }

    public double getTaxaRendimento() { return taxaRendimento; }

    public int getSaquesRealizadosNoMes() {
        return mesDosSaques.equals(YearMonth.now()) ? saquesRealizadosNoMes : 0;
    }

    @Override
    protected boolean retirar(double valor) {
        exigirValorPositivo(valor, "O valor do saque deve ser positivo.");
        int saquesNoMes = getSaquesRealizadosNoMes();
        if (saquesNoMes >= LIMITE_SAQUES_MES) {
            return false;
        }
        if (this.saldo - valor < 0) {
            return false;
        }
        this.saldo -= valor;
        this.mesDosSaques = YearMonth.now();
        this.saquesRealizadosNoMes = saquesNoMes + 1;
        return true;
    }

    // Aplica o rendimento no maximo uma vez por mes.
    public boolean aplicarRendimento() {
        YearMonth mesAtual = YearMonth.now();
        double rendimento = this.saldo * this.taxaRendimento;
        if (mesAtual.equals(mesUltimoRendimento) || rendimento <= 0) {
            return false;
        }
        this.saldo += rendimento;
        this.mesUltimoRendimento = mesAtual;
        registrarHistorico("RENDIMENTO", rendimento);
        return true;
    }
}