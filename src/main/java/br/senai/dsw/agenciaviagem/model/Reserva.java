package br.senai.dsw.agenciaviagem.model;

import java.time.LocalDate;

/**
 * Representa a reserva de um pacote de viagem para um determinado destino.
 */
public class Reserva {

    private Long id;
    private Long destinoId;
    private String nomeCliente;
    private LocalDate dataViagem;
    private Integer quantidadePessoas;

    public Reserva() {
    }

    public Reserva(Long id, Long destinoId, String nomeCliente, LocalDate dataViagem, Integer quantidadePessoas) {
        this.id = id;
        this.destinoId = destinoId;
        this.nomeCliente = nomeCliente;
        this.dataViagem = dataViagem;
        this.quantidadePessoas = quantidadePessoas;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDestinoId() {
        return destinoId;
    }

    public void setDestinoId(Long destinoId) {
        this.destinoId = destinoId;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }

    public LocalDate getDataViagem() {
        return dataViagem;
    }

    public void setDataViagem(LocalDate dataViagem) {
        this.dataViagem = dataViagem;
    }

    public Integer getQuantidadePessoas() {
        return quantidadePessoas;
    }

    public void setQuantidadePessoas(Integer quantidadePessoas) {
        this.quantidadePessoas = quantidadePessoas;
    }
}
