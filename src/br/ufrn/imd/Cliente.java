package br.ufrn.imd;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Titular das contas: autenticacao por PIN, com bloqueio apos 3 tentativas erradas.
 */
public class Cliente {
    private static final /*@ spec_public @*/ int MAX_TENTATIVAS = 3;

    private final /*@ spec_public non_null @*/ String cpf;
    private final /*@ spec_public non_null @*/ String nome;
    private /*@ spec_public non_null @*/ String pin;
    private /*@ spec_public @*/ int tentativasIncorretas;
    private /*@ spec_public @*/ boolean bloqueado;
    private final /*@ spec_public non_null @*/ ArrayList<Conta> contas;

    //@ public invariant 0 <= tentativasIncorretas && tentativasIncorretas <= MAX_TENTATIVAS;
    // Bloqueado exatamente quando as tentativas erradas chegam ao maximo.
    //@ public invariant bloqueado <==> tentativasIncorretas == MAX_TENTATIVAS;
    //@ public invariant contas.size() >= 0;
    //@ public initially !bloqueado && tentativasIncorretas == 0 && contas.isEmpty();
    //@ public constraint cpf == \old(cpf) && nome == \old(nome) && contas == \old(contas);
    // As contas associadas so aumentam.
    //@ public constraint contas.size() >= \old(contas.size());

    /*@ public normal_behavior
      @   requires cpf != null && nome != null && pin != null;
      @   assignable \nothing;
      @   ensures this.cpf == cpf && this.nome == nome && this.pin == pin;
      @*/
    public Cliente(String cpf, String nome, String pin) {
        this.cpf = cpf;
        this.nome = nome;
        this.pin = pin;
        this.tentativasIncorretas = 0;
        this.bloqueado = false;
        this.contas = new ArrayList<>();
    }

    //@ public normal_behavior
    //@   assignable \nothing;
    //@   ensures \result == cpf;
    public /*@ pure @*/ String getCpf() { return cpf; }

    //@ public normal_behavior
    //@   assignable \nothing;
    //@   ensures \result == nome;
    public /*@ pure @*/ String getNome() { return nome; }

    //@ public normal_behavior
    //@   assignable \nothing;
    //@   ensures \result == bloqueado;
    public /*@ pure @*/ boolean isBloqueado() { return bloqueado; }

    // A lista devolvida e uma visao somente leitura: fora da verificacao estatica.
    //@ public normal_behavior
    //@   assignable \nothing;
    //@   ensures \result != null;
    //@ skipesc
    public /*@ pure @*/ List<Conta> getContas() { return Collections.unmodifiableList(contas); }

    /*@ public normal_behavior
      @   assignable contas.objectState;
      @   ensures contas.size() == \old(contas.size()) + (conta != null && !\old(contas.contains(conta)) ? 1 : 0);
      @*/
    public void adicionarConta(/*@ nullable @*/ Conta conta) {
        if (conta != null && !contas.contains(conta)) {
            contas.add(conta);
        }
    }

    /*@ public normal_behavior
      @   requires bloqueado;
      @   assignable \nothing;
      @   ensures !\result;
      @ also
      @ public normal_behavior
      @   requires !bloqueado && pin.equals(pinInformado);
      @   assignable tentativasIncorretas;
      @   ensures \result;
      @   ensures tentativasIncorretas == 0 && !bloqueado;
      @ also
      @ public normal_behavior
      @   requires !bloqueado && !pin.equals(pinInformado);
      @   assignable tentativasIncorretas, bloqueado;
      @   ensures !\result;
      @   ensures tentativasIncorretas == \old(tentativasIncorretas) + 1;
      @   ensures bloqueado <==> tentativasIncorretas == MAX_TENTATIVAS;
      @*/
    public boolean autenticar(/*@ nullable @*/ String pinInformado) {
        if (bloqueado) {
            return false;
        }

        if (this.pin.equals(pinInformado)) {
            this.tentativasIncorretas = 0;
            return true;
        } else {
            this.tentativasIncorretas++;
            if (this.tentativasIncorretas >= MAX_TENTATIVAS) {
                this.bloqueado = true;
            }
            return false;
        }
    }

    /*@ public normal_behavior
      @   assignable tentativasIncorretas, bloqueado;
      @   ensures !bloqueado && tentativasIncorretas == 0;
      @*/
    public void desbloquear() {
        this.bloqueado = false;
        this.tentativasIncorretas = 0;
    }

    /*@ public normal_behavior
      @   assignable \nothing;
      @   ensures \result != null ==>
      @       (\exists int i; 0 <= i && i < contas.size();
      @           contas.get(i) == \result && \result.numero.equalsIgnoreCase(numero));
      @   ensures \result == null ==>
      @       (\forall int i; 0 <= i && i < contas.size();
      @           !contas.get(i).numero.equalsIgnoreCase(numero));
      @*/
    public /*@ nullable @*/ Conta buscarContaPorNumero(String numero) {
        //@ maintaining 0 <= i && i <= contas.size();
        //@ maintaining (\forall int k; 0 <= k && k < i; !contas.get(k).numero.equalsIgnoreCase(numero));
        //@ decreases contas.size() - i;
        for (int i = 0; i < contas.size(); i++) {
            Conta c = contas.get(i);
            if (c.getNumero().equalsIgnoreCase(numero)) {
                return c;
            }
        }
        return null;
    }
}
