package br.com.guisleri.domain;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

public class Pix implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final long id;
    private final BigDecimal valor;
    private final String chaveDestinatario;
    private final Instant dataHora;
    private final String mensagem;

    public Pix(long id, BigDecimal valor, String chaveDestinatario, Instant dataHora, String mensagem) {
        this.id = id;
        this.valor = valor;
        this.chaveDestinatario = chaveDestinatario;
        this.dataHora = dataHora;
        this.mensagem = mensagem;
    }

    @Override
    public String toString() {
        return "Pix{" +
                "id=" + id +
                ", valor=" + valor +
                ", chaveDestinatario='" + chaveDestinatario + '\'' +
                ", dataHora=" + dataHora +
                ", mensagem='" + mensagem + '\'' +
                '}';
    }

    public long getId() {
        return id;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public String getChaveDestinatario() {
        return chaveDestinatario;
    }

    public Instant getDataHora() {
        return dataHora;
    }

    public String getMensagem() {
        return mensagem;
    }
}
