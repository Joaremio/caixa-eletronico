package br.ufrn.imd;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Registro imutavel de uma operacao: tipo, valor e saldo apos a operacao.
 * Valores em centavos.
 */
public class Transacao {
    private final /*@ spec_public non_null @*/ String tipo;
    private final /*@ spec_public @*/ long valor;       // em centavos
    private final /*@ spec_public @*/ long saldoApos;   // em centavos
    private final /*@ spec_public non_null @*/ LocalDateTime dataHora;

    // Os campos sao final: uma transacao nunca muda depois de criada.
    //@ public constraint tipo == \old(tipo) && valor == \old(valor) && saldoApos == \old(saldoApos) && dataHora == \old(dataHora);

    /*@ public normal_behavior
      @   requires tipo != null;
      @   assignable \nothing;
      @   ensures this.tipo == tipo;
      @   ensures this.valor == valor;
      @   ensures this.saldoApos == saldoApos;
      @*/
    public Transacao(String tipo, long valor, long saldoApos) {
        this.tipo = tipo;
        this.valor = valor;
        this.saldoApos = saldoApos;
        this.dataHora = agora();
    }

    // Leitura do relogio: o resultado nao e previsivel, entao fica fora da verificacao estatica.
    /*@ private normal_behavior
      @   assignable \nothing;
      @   ensures \result != null;
      @*/
    //@ skipesc
    private static /*@ pure non_null @*/ LocalDateTime agora() {
        return LocalDateTime.now();
    }

    //@ public normal_behavior
    //@   assignable \nothing;
    //@   ensures \result == tipo;
    public /*@ pure @*/ String getTipo() { return tipo; }

    //@ public normal_behavior
    //@   assignable \nothing;
    //@   ensures \result == valor;
    public /*@ pure @*/ long getValor() { return valor; }

    //@ public normal_behavior
    //@   assignable \nothing;
    //@   ensures \result == saldoApos;
    public /*@ pure @*/ long getSaldoApos() { return saldoApos; }

    //@ public normal_behavior
    //@   assignable \nothing;
    //@   ensures \result == dataHora;
    public /*@ pure @*/ LocalDateTime getDataHora() { return dataHora; }

    // Converte centavos para reais, apenas para exibicao.
    // Fora da verificacao estatica: depende de BigDecimal.
    /*@ normal_behavior
      @   assignable \nothing;
      @*/
    //@ skipesc
    static /*@ pure non_null @*/ BigDecimal emReais(long centavos) {
        return BigDecimal.valueOf(centavos, 2);
    }

    // Formatacao de texto para o extrato: fora da verificacao estatica.
    //@ skipesc
    @Override
    public /*@ pure non_null @*/ String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return String.format("[%s] %-18s | Valor: R$ %8.2f | Saldo: R$ %8.2f",
                dataHora.format(formatter), tipo, emReais(valor), emReais(saldoApos));
    }
}
