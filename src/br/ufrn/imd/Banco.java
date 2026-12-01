package br.ufrn.imd;
import java.util.HashMap;

/**
 * Guarda clientes e contas e executa transferencias entre contas.
 */
public class Banco {
    private final /*@ spec_public non_null @*/ String nome;
    private final /*@ spec_public non_null @*/ HashMap<String, Cliente> clientesPorCpf;
    private final /*@ spec_public non_null @*/ HashMap<String, Conta> contasPorNumero;

    //@ public constraint nome == \old(nome) && clientesPorCpf == \old(clientesPorCpf) && contasPorNumero == \old(contasPorNumero);

    /*@ public normal_behavior
      @   requires nome != null;
      @   assignable \nothing;
      @   ensures this.nome == nome;
      @   ensures clientesPorCpf.isEmpty() && contasPorNumero.isEmpty();
      @*/
    public Banco(String nome) {
        this.nome = nome;
        this.clientesPorCpf = new HashMap<>();
        this.contasPorNumero = new HashMap<>();
    }

    //@ public normal_behavior
    //@   assignable \nothing;
    //@   ensures \result == nome;
    public /*@ pure @*/ String getNome() { return nome; }

    /*@ public normal_behavior
      @   assignable clientesPorCpf.objectState;
      @   ensures cliente != null ==> clientesPorCpf.containsKey(cliente.cpf);
      @*/
    // O OpenJML nao especifica os metodos de HashMap para a verificacao estatica;
    // este contrato e conferido em execucao (RAC).
    //@ skipesc
    public void cadastrarCliente(/*@ nullable @*/ Cliente cliente) {
        if (cliente != null && !clientesPorCpf.containsKey(cliente.getCpf())) {
            clientesPorCpf.put(cliente.getCpf(), cliente);
        }
    }

    /*@ public normal_behavior
      @   requires clientesPorCpf.get(cpfCliente) != null;
      @   requires !contasPorNumero.containsKey(conta.numero);
      @   assignable \everything; // altera o mapa de contas e a lista de contas do cliente
      @   ensures contasPorNumero.get(conta.numero) == conta;
      @ also
      @ public exceptional_behavior
      @   requires clientesPorCpf.get(cpfCliente) == null || contasPorNumero.containsKey(conta.numero);
      @   assignable \nothing;
      @   signals_only IllegalArgumentException;
      @*/
    // O OpenJML nao especifica os metodos de HashMap para a verificacao estatica;
    // este contrato e conferido em execucao (RAC).
    //@ skipesc
    public void cadastrarConta(String cpfCliente, Conta conta) {
        Cliente cliente = clientesPorCpf.get(cpfCliente);
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente nao encontrado para o CPF: " + cpfCliente);
        }
        if (contasPorNumero.containsKey(conta.getNumero())) {
            throw new IllegalArgumentException("Conta ja cadastrada: " + conta.getNumero());
        }
        cliente.adicionarConta(conta);
        contasPorNumero.put(conta.getNumero(), conta);
    }

    /*@ public normal_behavior
      @   assignable \everything; // altera as tentativas e o bloqueio do cliente encontrado
      @   ensures \result != null ==> \result == clientesPorCpf.get(cpf);
      @   ensures \result != null ==> !\result.bloqueado;
      @*/
    // O OpenJML nao especifica os metodos de HashMap para a verificacao estatica;
    // este contrato e conferido em execucao (RAC).
    //@ skipesc
    public /*@ nullable @*/ Cliente autenticarCliente(String cpf, /*@ nullable @*/ String pin) {
        Cliente cliente = clientesPorCpf.get(cpf);
        if (cliente == null) {
            return null;
        }
        if (cliente.autenticar(pin)) {
            return cliente;
        }
        return null;
    }

    /*@ public normal_behavior
      @   requires origem != null && destino != null && valor > 0;
      @   requires !mesmaConta(origem, destino);
      @   requires origem.historico != null && destino.historico != null; // ja garantido pelos invariantes de Conta
      @   requires valor <= Conta.SALDO_MAXIMO - destino.saldo;
      @   assignable \everything; // o estado exato alterado em cada conta depende do tipo da conta
      @   ensures \result ==> origem.saldo == \old(origem.saldo) - valor;
      @   ensures \result ==> destino.saldo == \old(destino.saldo) + valor;
      @   ensures !\result ==> origem.saldo == \old(origem.saldo);
      @   ensures !\result ==> destino.saldo == \old(destino.saldo);
      @   // a transferencia nao cria nem destroi dinheiro
      @   ensures origem.saldo + destino.saldo == \old(origem.saldo) + \old(destino.saldo);
      @ also
      @ public exceptional_behavior
      @   requires !(origem != null && destino != null && valor > 0
      @              && !mesmaConta(origem, destino)
      @              && valor <= Conta.SALDO_MAXIMO - destino.saldo);
      @   assignable \nothing;
      @   signals_only IllegalArgumentException;
      @*/
    public boolean realizarTransferencia(Conta origem, Conta destino, long valor) {
        if (origem == null || destino == null) {
            throw new IllegalArgumentException("Contas de origem e destino devem ser validas.");
        }
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor da transferencia deve ser positivo.");
        }
        if (mesmaConta(origem, destino)) {
            throw new IllegalArgumentException("Nao e possivel transferir para a mesma conta.");
        }

        // Valida o credito antes de debitar, para a origem nao perder o valor.
        destino.validarCredito(valor);

        if (origem.retirar(valor)) {
            destino.creditar(valor);
            origem.registrarHistorico(descricao("TRANSF_ENVIADA para ", destino), valor);
            destino.registrarHistorico(descricao("TRANSF_RECEBIDA de ", origem), valor);
            return true;
        }
        return false;
    }

    // Duas contas sao a mesma se forem o mesmo objeto ou tiverem o mesmo numero.
    // Comparacao de strings: fora da verificacao estatica, mas conferida em execucao (RAC).
    /*@ private normal_behavior
      @   assignable \nothing;
      @   ensures \result <==> (a == b || a.numero.equals(b.numero));
      @*/
    //@ skipesc
    private static /*@ spec_public pure @*/ boolean mesmaConta(/*@ non_null @*/ Conta a, /*@ non_null @*/ Conta b) {
        return a == b || a.getNumero().equals(b.getNumero());
    }

    // Monta o texto do historico (concatenacao de strings): fora da verificacao estatica.
    /*@ private normal_behavior
      @   assignable \nothing;
      @   ensures \result != null;
      @*/
    //@ skipesc
    private static /*@ pure non_null @*/ String descricao(String prefixo, Conta conta) {
        return prefixo + conta.getNumero();
    }

    //@ public normal_behavior
    //@   assignable \nothing;
    //@   ensures \result == contasPorNumero.get(numero);
    public /*@ pure nullable @*/ Conta buscarConta(String numero) {
        return contasPorNumero.get(numero);
    }

    //@ public normal_behavior
    //@   assignable \nothing;
    //@   ensures \result == clientesPorCpf.get(cpf);
    public /*@ pure nullable @*/ Cliente buscarCliente(String cpf) {
        return clientesPorCpf.get(cpf);
    }
}
