package br.ufrn.imd;


public class ContaCorrente extends Conta {
    private double limite;

    public ContaCorrente(String numero, double saldoInicial, double limite) {
        super(numero, saldoInicial);
        setLimite(limite);
    }

    public double getLimite() { return limite; }

    public void setLimite(double limite) {
        if (!Double.isFinite(limite) || limite < 0) {
            throw new IllegalArgumentException("O limite do cheque especial nao pode ser negativo.");
        }
        if (this.saldo < -limite) {
            throw new IllegalArgumentException("O limite nao cobre o saldo atual da conta.");
        }
        this.limite = limite;
    }

    @Override
    protected boolean retirar(double valor) {
        exigirValorPositivo(valor, "O valor do saque deve ser positivo.");
        if (this.saldo - valor < -this.limite) {
            return false;
        }
        this.saldo -= valor;
        return true;
    }
}