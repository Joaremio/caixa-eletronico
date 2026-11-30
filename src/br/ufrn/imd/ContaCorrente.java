package br.ufrn.imd;


public class ContaCorrente extends Conta {
    private long limite; // em centavos

    public ContaCorrente(String numero, long saldoInicial, long limite) {
        super(numero, saldoInicial);
        validarLimite(limite, saldoInicial);
        this.limite = limite;
    }

    public long getLimite() { return limite; }

    public void setLimite(long limite) {
        validarLimite(limite, this.saldo);
        this.limite = limite;
    }

    private static void validarLimite(long limite, long saldo) {
        if (limite < 0 || limite > SALDO_MAXIMO) {
            throw new IllegalArgumentException("Limite do cheque especial fora do intervalo permitido.");
        }
        if (saldo < -limite) {
            throw new IllegalArgumentException("O limite nao cobre o saldo atual da conta.");
        }
    }

    @Override
    protected boolean retirar(long valor) {
        exigirValorPositivo(valor, "O valor do saque deve ser positivo.");
        if (valor > this.saldo + this.limite) {
            return false;
        }
        this.saldo -= valor;
        return true;
    }
}
