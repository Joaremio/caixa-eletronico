package br.ufrn.imd;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transacao {
    private final String tipo;
    private final long valor;       // em centavos
    private final long saldoApos;   // em centavos
    private final LocalDateTime dataHora;

    public Transacao(String tipo, long valor, long saldoApos) {
        this.tipo = tipo;
        this.valor = valor;
        this.saldoApos = saldoApos;
        this.dataHora = LocalDateTime.now();
    }

    public String getTipo() { return tipo; }
    public long getValor() { return valor; }
    public long getSaldoApos() { return saldoApos; }
    public LocalDateTime getDataHora() { return dataHora; }

    // Converte centavos para reais, apenas para exibicao.
    static BigDecimal emReais(long centavos) {
        return BigDecimal.valueOf(centavos, 2);
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return String.format("[%s] %-18s | Valor: R$ %8.2f | Saldo: R$ %8.2f",
                dataHora.format(formatter), tipo, emReais(valor), emReais(saldoApos));
    }
}
