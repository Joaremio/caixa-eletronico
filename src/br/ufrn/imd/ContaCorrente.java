package br.ufrn.imd;


public class ContaCorrente extends Conta {
    private double limite;

    public ContaCorrente(String numero, double saldoInicial, double limite) {
        super(numero, saldoInicial);
        if (limite < 0) {
            throw new IllegalArgumentException("O limite do cheque especial nao pode ser negativo.");
        }
        this.limite = limite;
    }

    public double getLimite() { return limite; }
    public void setLimite(double limite) { this.limite = limite; }

    @Override
    public boolean sacar(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor do saque deve ser positivo.");
        }
        if (this.saldo - valor < -this.limite) {
            return false;
        }
        this.saldo -= valor;
        registrarSaqueHistorico(valor);
        return true;
    }
}