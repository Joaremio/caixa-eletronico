package br.ufrn.imd;

import java.time.YearMonth;

public class ContaPoupanca extends Conta {
    private int taxaRendimento; // em pontos-base: 50 = 0,5% ao mes
    private int saquesRealizadosNoMes;
    private YearMonth mesDosSaques;
    private YearMonth mesUltimoRendimento;
    private static final int LIMITE_SAQUES_MES = 3;
    private static final int PONTOS_BASE = 10_000;

    public ContaPoupanca(String numero, long saldoInicial, int taxaRendimento) {
        super(numero, saldoInicial);
        if (saldoInicial < 0) {
            throw new IllegalArgumentException("O saldo da poupanca nao pode ser negativo.");
        }
        if (taxaRendimento < 0 || taxaRendimento > PONTOS_BASE) {
            throw new IllegalArgumentException("A taxa de rendimento deve estar entre 0% e 100%.");
        }
        this.taxaRendimento = taxaRendimento;
        this.saquesRealizadosNoMes = 0;
        this.mesDosSaques = YearMonth.now();
        this.mesUltimoRendimento = null;
    }

    public int getTaxaRendimento() { return taxaRendimento; }

    public int getSaquesRealizadosNoMes() {
        return mesDosSaques.equals(YearMonth.now()) ? saquesRealizadosNoMes : 0;
    }

    @Override
    protected boolean retirar(long valor) {
        exigirValorPositivo(valor, "O valor do saque deve ser positivo.");
        int saquesNoMes = getSaquesRealizadosNoMes();
        if (saquesNoMes >= LIMITE_SAQUES_MES) {
            return false;
        }
        if (valor > this.saldo) {
            return false;
        }
        this.saldo -= valor;
        this.mesDosSaques = YearMonth.now();
        this.saquesRealizadosNoMes = saquesNoMes + 1;
        return true;
    }

    // Aplica o rendimento no maximo uma vez por mes. Fracoes de centavo sao descartadas.
    public boolean aplicarRendimento() {
        YearMonth mesAtual = YearMonth.now();
        long rendimento = this.saldo * this.taxaRendimento / PONTOS_BASE;
        if (mesAtual.equals(mesUltimoRendimento) || rendimento <= 0
                || rendimento > SALDO_MAXIMO - this.saldo) {
            return false;
        }
        this.saldo += rendimento;
        this.mesUltimoRendimento = mesAtual;
        registrarHistorico("RENDIMENTO", rendimento);
        return true;
    }
}
