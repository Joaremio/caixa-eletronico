package br.ufrn.imd;


/**
 * Conta corrente: permite cheque especial. O saldo nunca fica abaixo de -limite.
 * Valores em centavos.
 */
public class ContaCorrente extends Conta {
    private /*@ spec_public @*/ long limite; //@ in estado, saldoDisponivel; // em centavos

    //@ public invariant 0 <= limite && limite <= SALDO_MAXIMO;
    //@ public invariant saldo >= -limite;


    /*@ public normal_behavior
      @   requires numero != null;
      @   requires -SALDO_MAXIMO <= saldoInicial && saldoInicial <= SALDO_MAXIMO;
      @   requires 0 <= limite && limite <= SALDO_MAXIMO && saldoInicial >= -limite;
      @   assignable \nothing;
      @   ensures this.limite == limite;
      @   ensures saldo == saldoInicial;
      @ also
      @ public exceptional_behavior
      @   requires numero != null;
      @   requires !(-SALDO_MAXIMO <= saldoInicial && saldoInicial <= SALDO_MAXIMO
      @              && 0 <= limite && limite <= SALDO_MAXIMO && saldoInicial >= -limite);
      @   assignable \nothing;
      @   signals_only IllegalArgumentException;
      @*/
    public ContaCorrente(String numero, long saldoInicial, long limite) {
        super(numero, saldoInicial);
        validarLimite(limite, saldoInicial);
        this.limite = limite;
    }

    //@ public normal_behavior
    //@   assignable \nothing;
    //@   ensures \result == limite;
    public /*@ pure @*/ long getLimite() { return limite; }

    // Na corrente, pode-se retirar o saldo mais o limite do cheque especial.
    /*@ also
      @ public normal_behavior
      @   requires -SALDO_MAXIMO <= saldo && saldo <= SALDO_MAXIMO;
      @   requires 0 <= limite && limite <= SALDO_MAXIMO;
      @   assignable \nothing;
      @   ensures \result == saldo + limite;
      @*/
    //@ code_bigint_math
    @Override
    public /*@ pure helper @*/ long disponivel() { return saldo + limite; }

    /*@ public normal_behavior
      @   requires 0 <= limite && limite <= SALDO_MAXIMO && saldo >= -limite;
      @   assignable this.limite;
      @   ensures this.limite == limite;
      @   ensures saldo == \old(saldo);
      @ also
      @ public exceptional_behavior
      @   requires !(0 <= limite && limite <= SALDO_MAXIMO && saldo >= -limite);
      @   assignable \nothing;
      @   signals_only IllegalArgumentException;
      @*/
    public void setLimite(long limite) {
        validarLimite(limite, this.saldo);
        this.limite = limite;
    }

    // Auxiliar: pode ser chamado enquanto o objeto ainda esta sendo construido,
    // por isso e helper (nao exige nem preserva os invariantes).
    /*@ private normal_behavior
      @   requires 0 <= limite && limite <= SALDO_MAXIMO && saldo >= -limite;
      @   assignable \nothing;
      @ also
      @ private exceptional_behavior
      @   requires !(0 <= limite && limite <= SALDO_MAXIMO && saldo >= -limite);
      @   assignable \nothing;
      @   signals_only IllegalArgumentException;
      @*/
    private static /*@ helper @*/ void validarLimite(long limite, long saldo) {
        if (limite < 0 || limite > SALDO_MAXIMO) {
            throw new IllegalArgumentException("Limite do cheque especial fora do intervalo permitido.");
        }
        if (saldo < -limite) {
            throw new IllegalArgumentException("O limite nao cobre o saldo atual da conta.");
        }
    }

    //@ private normal_behavior
    //@   requires -SALDO_MAXIMO <= saldo && saldo <= SALDO_MAXIMO && 0 <= limite && limite <= SALDO_MAXIMO;
    //@   assignable \nothing;
    //@   ensures \result <==> valor <= saldo + limite;
    private /*@ pure helper @*/ boolean cabeNoLimite(long valor) {
        return valor <= this.saldo + this.limite;
    }

    /*@ also
      @ protected normal_behavior
      @   requires valor > 0;
      @   assignable saldo;
      @   ensures \result <==> valor <= \old(saldo) + limite;
      @   ensures \result ==> saldo == \old(saldo) - valor;
      @   ensures !\result ==> saldo == \old(saldo);
      @   ensures limite == \old(limite);
      @ also
      @ protected exceptional_behavior
      @   requires valor <= 0;
      @   assignable \nothing;
      @   signals_only IllegalArgumentException;
      @*/
    @Override
    protected boolean retirar(long valor) {
        exigirValorPositivo(valor, "O valor do saque deve ser positivo.");
        if (!cabeNoLimite(valor)) {
            return false;
        }
        this.saldo -= valor;
        return true;
    }
}
