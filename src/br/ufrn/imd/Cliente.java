package br.ufrn.imd;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Cliente {
    private final String cpf;
    private final String nome;
    private String pin;
    private int tentativasIncorretas;
    private boolean bloqueado;
    private final List<Conta> contas;
    private static final int MAX_TENTATIVAS = 3;

    public Cliente(String cpf, String nome, String pin) {
        this.cpf = cpf;
        this.nome = nome;
        this.pin = pin;
        this.tentativasIncorretas = 0;
        this.bloqueado = false;
        this.contas = new ArrayList<>();
    }

    public String getCpf() { return cpf; }
    public String getNome() { return nome; }
    public boolean isBloqueado() { return bloqueado; }
    public List<Conta> getContas() { return Collections.unmodifiableList(contas); }

    public void adicionarConta(Conta conta) {
        if (conta != null && !contas.contains(conta)) {
            contas.add(conta);
        }
    }

    public boolean autenticar(String pinInformado) {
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

    public void desbloquear() {
        this.bloqueado = false;
        this.tentativasIncorretas = 0;
    }

    public Conta buscarContaPorNumero(String numero) {
        for (Conta c : contas) {
            if (c.getNumero().equalsIgnoreCase(numero)) {
                return c;
            }
        }
        return null;
    }
}