package br.ufrn.imd;

import java.time.YearMonth;

/**
 * Conta poupanca: saldo nunca negativo, no maximo 3 saques por mes e
 * rendimento mensal aplicado sobre o saldo. Valores em centavos.
 */
public class ContaPoupanca extends Conta {
    private static final /*@ spec_public @*/ int LIMITE_SAQUES_MES = 3;
    private static final /*@ spec_public @*/ int PONTOS_BASE = 10_000;

    private /*@ spec_public @*/ int taxaRendimento; // em pontos-base: 50 = 0,5% ao mes
    private /*@ spec_public @*/ int saquesRealizadosNoMes; //@ in estado;
    private /*@ spec_public non_null @*/ YearMonth mesDosSaques; //@ in estado;
    private /*@ spec_public nullable @*/ YearMonth mesUltimoRendimento; //@ in estado;

    //@ public invariant saldo >= 0;
    //@ public invariant 0 <= taxaRendimento && taxaRendimento <= PONTOS_BASE;
    //@ public invariant 0 <= saquesRealizadosNoMes && saquesRealizadosNoMes <= LIMITE_SAQUES_MES;
    //@ public initially saquesRealizadosNoMes == 0;
    //@ public constraint taxaRendimento == \old(taxaRendimento);


    /*@ public normal_behavior
      @   requires numero != null;
      @   requires 0 <= saldoInicial && saldoInicial <= SALDO_MAXIMO;
      @   requires 0 <= taxaRendimento && taxaRendimento <= PONTOS_BASE;
      @   assignable \nothing;
      @   ensures saldo == saldoInicial;
      @   ensures this.taxaRendimento == taxaRendimento;
      @   ensures saquesRealizadosNoMes == 0;
      @ also
      @ public exceptional_behavior
      @   requires numero != null;
      @   requires !(0 <= saldoInicial && saldoInicial <= SALDO_MAXIMO
      @              && 0 <= taxaRendimento && taxaRendimento <= PONTOS_BASE);
      @   assignable \nothing;
      @   signals_only IllegalArgumentException;
      @*/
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
        this.mesDosSaques = mesAtual();
        this.mesUltimoRendimento = null;
    }

    // Leitura do relogio: o resultado nao e previsivel, entao fica fora da verificacao estatica.
    /*@ private normal_behavior
      @   assignable \nothing;
      @   ensures \result != null;
      @*/
    //@ skipesc
    private static /*@ pure non_null @*/ YearMonth mesAtual() {
        return YearMonth.now();
    }

    // Comparacao de meses: YearMonth.equals nao tem especificacao, entao fica fora da verificacao estatica.
    /*@ private normal_behavior
      @   assignable \nothing;
      @*/
    //@ skipesc
    private static /*@ pure @*/ boolean mesmoMes(/*@ non_null @*/ YearMonth a, /*@ nullable @*/ YearMonth b) {
        return b != null && a.getYear() == b.getYear() && a.getMonthValue() == b.getMonthValue();
    }

    //@ public normal_behavior
    //@   assignable \nothing;
    //@   ensures \result == taxaRendimento;
    public /*@ pure @*/ int getTaxaRendimento() { return taxaRendimento; }

    // Na poupanca, so se pode retirar o que ha de saldo.
    /*@ also
      @ public normal_behavior
      @   assignable \nothing;
      @   ensures \result == saldo;
      @*/
    @Override
    public /*@ pure helper @*/ long disponivel() { return saldo; }

    // Saques ja feitos no mes corrente; zero se o ultimo saque foi em outro mes.
    //@ public normal_behavior
    //@   assignable \nothing;
    //@   ensures 0 <= \result && \result <= LIMITE_SAQUES_MES;
    public /*@ pure @*/ int getSaquesRealizadosNoMes() {
        return mesmoMes(mesDosSaques, mesAtual()) ? saquesRealizadosNoMes : 0;
    }

    /*@ also
      @ protected normal_behavior
      @   requires valor > 0;
      @   assignable saldo, saquesRealizadosNoMes, mesDosSaques;
      @   ensures \result ==> valor <= \old(saldo);
      @   ensures \result ==> \old(getSaquesRealizadosNoMes()) < LIMITE_SAQUES_MES;
      @   ensures \result ==> saldo == \old(saldo) - valor;
      @   ensures \result ==> saquesRealizadosNoMes == \old(getSaquesRealizadosNoMes()) + 1;
      @   ensures !\result ==> saldo == \old(saldo);
      @ also
      @ protected exceptional_behavior
      @   requires valor <= 0;
      @   assignable \nothing;
      @   signals_only IllegalArgumentException;
      @*/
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
        this.mesDosSaques = mesAtual();
        this.saquesRealizadosNoMes = saquesNoMes + 1;
        return true;
    }

    // Aplica o rendimento no maximo uma vez por mes. Fracoes de centavo sao descartadas.
    /*@ public normal_behavior
      @   assignable saldo, mesUltimoRendimento, historico.objectState;
      @   ensures \result ==> saldo > \old(saldo);
      @   ensures !\result ==> saldo == \old(saldo);
      @   ensures historico.size() == \old(historico.size()) + (\result ? 1 : 0);
      @*/
    public boolean aplicarRendimento() {
        YearMonth mesAtual = mesAtual();
        long rendimento = this.saldo * this.taxaRendimento / PONTOS_BASE;
        if (mesmoMes(mesAtual, mesUltimoRendimento) || rendimento <= 0
                || rendimento > SALDO_MAXIMO - this.saldo) {
            return false;
        }
        this.saldo += rendimento;
        this.mesUltimoRendimento = mesAtual;
        registrarHistorico("RENDIMENTO", rendimento);
        return true;
    }
}
