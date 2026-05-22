package br.senai.dsw.agenciaviagem.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

/**
 * DTO usado para reservar um pacote de viagem para um determinado destino.
 */
public class ReservaRequestDTO {

    @NotBlank(message = "O nome do cliente e obrigatorio")
    private String nomeCliente;

    @NotNull(message = "A data da viagem e obrigatoria")
    @Future(message = "A data da viagem deve ser futura")
    private LocalDate dataViagem;

    @NotNull(message = "A quantidade de pessoas e obrigatoria")
    @Positive(message = "A quantidade de pessoas deve ser maior que zero")
    private Integer quantidadePessoas;

    public ReservaRequestDTO() {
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
