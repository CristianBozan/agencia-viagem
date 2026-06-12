package br.senai.dsw.agenciaviagem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Entidade JPA que representa a reserva de um pacote de viagem para um destino.
 * O vinculo com o destino e feito por um relacionamento @ManyToOne
 * (em vez do antigo campo Long destinoId).
 */
@Entity
@Table(name = "reserva")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "destino_id", nullable = false)
    private Destino destino;

    @Column(name = "nome_cliente", nullable = false)
    private String nomeCliente;

    @Column(name = "data_viagem", nullable = false)
    private LocalDate dataViagem;

    @Column(name = "quantidade_pessoas", nullable = false)
    private Integer quantidadePessoas;

    public Reserva() {
    }

    public Reserva(Long id, Destino destino, String nomeCliente, LocalDate dataViagem, Integer quantidadePessoas) {
        this.id = id;
        this.destino = destino;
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

    public Destino getDestino() {
        return destino;
    }

    public void setDestino(Destino destino) {
        this.destino = destino;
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
