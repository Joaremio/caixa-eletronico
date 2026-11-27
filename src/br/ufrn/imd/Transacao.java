package br.ufrn.imd;



import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transacao {
    private final String tipo;
    private final double valor;
    private final double saldoApos;
    private final LocalDateTime dataHora;

    public Transacao(String tipo, double valor, double saldoApos) {
        this.tipo = tipo;
        this.valor = valor;
        this.saldoApos = saldoApos;
        this.dataHora = LocalDateTime.now();
    }

    public String getTipo() { return tipo; }
    public double getValor() { return valor; }
    public double getSaldoApos() { return saldoApos; }
    public LocalDateTime getDataHora() { return dataHora; }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return String.format("[%s] %-18s | Valor: R$ %8.2f | Saldo: R$ %8.2f",
                dataHora.format(formatter), tipo, valor, saldoApos);
    }
}