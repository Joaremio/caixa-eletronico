package br.ufrn.imd;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Classe base das contas. Valores em centavos.
 * Estado mutavel (saldo, historico e campos das subclasses) agrupado em {@code estado}.
 */
public abstract class Conta {
    // Teto de saldo e de valor por operacao: R$ 1 bilhao, em centavos.
    public static final long SALDO_MAXIMO = 100_000_000_000L;

    //@ public model instance \datagroup estado;

    // Quanto a conta ainda permite retirar. Definido por disponivel(), que cada
    // subclasse implementa com a sua regra.
    //@ public model instance long saldoDisponivel;
    //@ public represents saldoDisponivel = disponivel();

    private final /*@ spec_public non_null @*/ String numero;
    protected /*@ spec_public @*/ long saldo; //@ in estado, saldoDisponivel; // em centavos
    private final /*@ spec_public non_null @*/ List<Transacao> historico;
    //@ maps historico.objectState \into estado; // o conteudo da lista tambem e estado da conta

    //@ public invariant -SALDO_MAXIMO <= saldo && saldo <= SALDO_MAXIMO;
    //@ public initially historico.size() <= 1;
    //@ public constraint numero == \old(numero);
    //@ public constraint historico == \old(historico);
    //@ public constraint historico.size() >= \old(historico.size());

    /*@ public normal_behavior
      @   requires numero != null;
      @   requires -SALDO_MAXIMO <= saldoInicial && saldoInicial <= SALDO_MAXIMO;
      @   assignable \nothing;
      @   ensures this.numero == numero;
      @   ensures saldo == saldoInicial;
      @   ensures historico.size() == (saldoInicial > 0 ? 1 : 0);
      @ also
      @ public exceptional_behavior
      @   requires saldoInicial < -SALDO_MAXIMO || saldoInicial > SALDO_MAXIMO;
      @   assignable \nothing;
      @   signals_only IllegalArgumentException;
      @*/
    public Conta(String numero, long saldoInicial) {
        if (saldoInicial < -SALDO_MAXIMO || saldoInicial > SALDO_MAXIMO) {
            throw new IllegalArgumentException("Saldo inicial fora do intervalo permitido.");
        }
        this.numero = numero;
        this.saldo = saldoInicial;
        this.historico = new ArrayList<>();
        if (saldoInicial > 0) {
            historico.add(new Transacao("DEPOSITO_INICIAL", saldoInicial, saldoInicial));
        }
    }

    //@ public normal_behavior
    //@   assignable \nothing;
    //@   ensures \result == numero && \result != null;
    /*@ pure @*/ public String getNumero() { return numero; }

    //@ public normal_behavior
    //@   assignable \nothing;
    //@   ensures \result == saldo;
    public /*@ pure @*/ long getSaldo() { return saldo; }

    // Quanto ainda pode ser retirado: saldo mais cheque especial, na corrente;
    // apenas o saldo, na poupanca.
    //@ public normal_behavior
    //@   assignable \nothing;
    public abstract /*@ pure helper @*/ long disponivel();

    //@ public normal_behavior
    //@   assignable \nothing;
    //@   ensures \result != null;
    //@ skipesc
    public /*@ pure @*/ List<Transacao> getHistorico() { return Collections.unmodifiableList(historico); }

    /*@ public normal_behavior
      @   requires 0 < valor && valor <= SALDO_MAXIMO - saldo;
      @   assignable saldo, historico.objectState;
      @   ensures saldo == \old(saldo) + valor;
      @   ensures historico.size() == \old(historico.size()) + 1;
      @ also
      @ public exceptional_behavior
      @   requires valor <= 0 || valor > SALDO_MAXIMO - saldo;
      @   assignable \nothing;
      @   signals_only IllegalArgumentException;
      @*/
    public void depositar(long valor) {
        creditar(valor);
        registrarHistorico("DEPOSITO", valor);
    }

    /*@ public normal_behavior
      @   requires valor > 0;
      @   assignable estado;
      @   ensures \result ==> saldo == \old(saldo) - valor;
      @   ensures \result ==> valor <= \old(saldoDisponivel);
      @   ensures !\result ==> saldo == \old(saldo);
      @   ensures historico.size() == \old(historico.size()) + (\result ? 1 : 0);
      @ also
      @ public exceptional_behavior
      @   requires valor <= 0;
      @   assignable \nothing;
      @   signals_only IllegalArgumentException;
      @*/
    public boolean sacar(long valor) {
        if (!retirar(valor)) {
            return false;
        }
        registrarHistorico("SAQUE", valor);
        return true;
    }

    // Altera o saldo sem registrar historico: quem chama registra a operacao.
    /*@ normal_behavior
      @   requires 0 < valor && valor <= SALDO_MAXIMO - saldo;
      @   assignable saldo;
      @   ensures saldo == \old(saldo) + valor;
      @   ensures historico.size() == \old(historico.size());
      @ also
      @ exceptional_behavior
      @   requires valor <= 0 || valor > SALDO_MAXIMO - saldo;
      @   assignable \nothing;
      @   signals_only IllegalArgumentException;
      @*/
    void creditar(long valor) {
        validarCredito(valor);
        this.saldo += valor;
    }

    // Lanca excecao se o valor nao puder ser creditado nesta conta.
    /*@ normal_behavior
      @   requires 0 < valor && valor <= SALDO_MAXIMO - saldo;
      @   assignable \nothing;
      @ also
      @ exceptional_behavior
      @   requires valor <= 0 || valor > SALDO_MAXIMO - saldo;
      @   assignable \nothing;
      @   signals_only IllegalArgumentException;
      @*/
    void validarCredito(long valor) {
        exigirValorPositivo(valor, "O valor do deposito deve ser positivo.");
        if (valor > SALDO_MAXIMO - this.saldo) {
            throw new IllegalArgumentException("A operacao excede o saldo maximo permitido.");
        }
    }

    // Debita o saldo conforme as regras de cada tipo de conta, sem registrar historico.
    /*@ protected normal_behavior
      @   requires valor > 0;
      @   assignable estado;
      @   ensures \result ==> saldo == \old(saldo) - valor;
      @   ensures \result ==> valor <= \old(saldoDisponivel);
      @   ensures !\result ==> saldo == \old(saldo);
      @   ensures historico.size() == \old(historico.size());
      @ also
      @ protected exceptional_behavior
      @   requires valor <= 0;
      @   assignable \nothing;
      @   signals_only IllegalArgumentException;
      @*/
    protected abstract boolean retirar(long valor);

    /*@ protected normal_behavior
      @   requires valor > 0;
      @   assignable \nothing;
      @ also
      @ protected exceptional_behavior
      @   requires valor <= 0;
      @   assignable \nothing;
      @   signals_only IllegalArgumentException;
      @*/
    protected static void exigirValorPositivo(long valor, String mensagem) {
        if (valor <= 0) {
            throw new IllegalArgumentException(mensagem);
        }
    }

    /*@ protected normal_behavior
      @   requires tipo != null;
      @   assignable historico.objectState;
      @   ensures saldo == \old(saldo);
      @   ensures historico.size() == \old(historico.size()) + 1;
      @*/
    protected void registrarHistorico(String tipo, long valor) {
        this.historico.add(new Transacao(tipo, valor, this.saldo));
    }

    // Impressao no console: fora da verificacao estatica.
    //@ public normal_behavior
    //@   assignable \nothing;
    //@ skipesc
    public void exibirExtrato() {
        System.out.println("\n=== Extrato da Conta: " + numero + " ===");
        if (historico.isEmpty()) {
            System.out.println("Nenhuma transacao registrada.");
        } else {
            for (Transacao t : historico) {
                System.out.println(t);
            }
        }
        System.out.printf("Saldo atual: R$ %.2f\n", Transacao.emReais(saldo));
    }
}
