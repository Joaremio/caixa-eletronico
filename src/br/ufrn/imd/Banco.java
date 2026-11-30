package br.ufrn.imd;
import java.util.HashMap;
import java.util.Map;

public class Banco {
    private final String nome;
    private final Map<String, Cliente> clientesPorCpf;
    private final Map<String, Conta> contasPorNumero;

    public Banco(String nome) {
        this.nome = nome;
        this.clientesPorCpf = new HashMap<>();
        this.contasPorNumero = new HashMap<>();
    }

    public String getNome() { return nome; }

    public void cadastrarCliente(Cliente cliente) {
        if (cliente != null && !clientesPorCpf.containsKey(cliente.getCpf())) {
            clientesPorCpf.put(cliente.getCpf(), cliente);
        }
    }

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

    public Cliente autenticarCliente(String cpf, String pin) {
        Cliente cliente = clientesPorCpf.get(cpf);
        if (cliente == null) {
            return null;
        }
        if (cliente.autenticar(pin)) {
            return cliente;
        }
        return null;
    }

    public boolean realizarTransferencia(Conta origem, Conta destino, long valor) {
        if (origem == null || destino == null) {
            throw new IllegalArgumentException("Contas de origem e destino devem ser validas.");
        }
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor da transferencia deve ser positivo.");
        }
        if (origem.getNumero().equals(destino.getNumero())) {
            throw new IllegalArgumentException("Nao e possivel transferir para a mesma conta.");
        }

        // Valida o credito antes de debitar, para a origem nao perder o valor.
        destino.validarCredito(valor);

        if (origem.retirar(valor)) {
            destino.creditar(valor);
            origem.registrarHistorico("TRANSF_ENVIADA para " + destino.getNumero(), valor);
            destino.registrarHistorico("TRANSF_RECEBIDA de " + origem.getNumero(), valor);
            return true;
        }
        return false;
    }

    public Conta buscarConta(String numero) {
        return contasPorNumero.get(numero);
    }

    public Cliente buscarCliente(String cpf) {
        return clientesPorCpf.get(cpf);
    }
}