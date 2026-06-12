package br.senai.dsw.agenciaviagem.dto;

import br.senai.dsw.agenciaviagem.model.Reserva;

import java.time.LocalDate;

/**
 * DTO de saida para representar uma reserva na resposta da API.
 * Expoe apenas o id do destino (e nao a entidade Destino inteira), evitando
 * vazar dados internos e problemas de serializacao de entidades JPA.
 */
public class ReservaResponseDTO {

    private Long id;
    private Long destinoId;
    private String nomeCliente;
    private LocalDate dataViagem;
    private Integer quantidadePessoas;

    public ReservaResponseDTO() {
    }

    public ReservaResponseDTO(Reserva reserva) {
        this.id = reserva.getId();
        this.destinoId = reserva.getDestino() != null ? reserva.getDestino().getId() : null;
        this.nomeCliente = reserva.getNomeCliente();
        this.dataViagem = reserva.getDataViagem();
        this.quantidadePessoas = reserva.getQuantidadePessoas();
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
