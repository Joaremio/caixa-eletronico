package br.ufrn.imd;

public class ContaPoupanca extends Conta {
    private double taxaRendimento;
    private int saquesRealizadosNoMes;
    private static final int LIMITE_SAQUES_MES = 3;

    public ContaPoupanca(String numero, double saldoInicial, double taxaRendimento) {
        super(numero, saldoInicial);
        if (taxaRendimento < 0) {
            throw new IllegalArgumentException("A taxa de rendimento nao pode ser negativa.");
        }
        this.taxaRendimento = taxaRendimento;
        this.saquesRealizadosNoMes = 0;
    }

    public double getTaxaRendimento() { return taxaRendimento; }
    public int getSaquesRealizadosNoMes() { return saquesRealizadosNoMes; }

    @Override
    public boolean sacar(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor do saque deve ser positivo.");
        }
        if (saquesRealizadosNoMes >= LIMITE_SAQUES_MES) {
            return false;
        }
        if (this.saldo - valor < 0) {
            return false;
        }
        this.saldo -= valor;
        this.saquesRealizadosNoMes++;
        registrarSaqueHistorico(valor);
        return true;
    }

    public void aplicarRendimento() {
        if (this.saldo > 0) {
            double rendimento = this.saldo * this.taxaRendimento;
            this.saldo += rendimento;
            registrarTransferenciaHistorico("RENDIMENTO", rendimento);
        }
    }

    public void reiniciarSaquesMensais() {
        this.saquesRealizadosNoMes = 0;
    }
}