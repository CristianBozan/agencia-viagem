package br.senai.dsw.agenciaviagem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/**
 * Entidade JPA que representa um destino de viagem.
 * Persistida na tabela "destino" do PostgreSQL.
 * Mantem o controle da media de avaliacoes a partir da soma das notas recebidas.
 */
@Entity
@Table(name = "destino")
public class Destino {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String localizacao;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(nullable = false)
    private Double preco;

    // Campos auxiliares para o calculo da media de avaliacoes
    @Column(name = "soma_avaliacoes", nullable = false)
    private Double somaAvaliacoes = 0.0;

    @Column(name = "quantidade_avaliacoes", nullable = false)
    private Integer quantidadeAvaliacoes = 0;

    public Destino() {
        this.somaAvaliacoes = 0.0;
        this.quantidadeAvaliacoes = 0;
    }

    public Destino(Long id, String nome, String localizacao, String descricao, Double preco) {
        this();
        this.id = id;
        this.nome = nome;
        this.localizacao = localizacao;
        this.descricao = descricao;
        this.preco = preco;
    }

    /**
     * Retorna a media atual de avaliacoes do destino.
     * Campo calculado (nao persistido) - se nao houver avaliacao, retorna 0.0.
     */
    @Transient
    public Double getMediaAvaliacoes() {
        if (quantidadeAvaliacoes == null || quantidadeAvaliacoes == 0) {
            return 0.0;
        }
        return somaAvaliacoes / quantidadeAvaliacoes;
    }

    /**
     * Adiciona uma nova avaliacao ao destino, recalculando a media.
     *
     * @param nota nota recebida (entre 1 e 10)
     */
    public void adicionarAvaliacao(double nota) {
        if (this.somaAvaliacoes == null) {
            this.somaAvaliacoes = 0.0;
        }
        if (this.quantidadeAvaliacoes == null) {
            this.quantidadeAvaliacoes = 0;
        }
        this.somaAvaliacoes += nota;
        this.quantidadeAvaliacoes++;
    }

    // Getters e Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLocalizacao() {
        return localizacao;
    }

    public void setLocalizacao(String localizacao) {
        this.localizacao = localizacao;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Double getPreco() {
        return preco;
    }

    public void setPreco(Double preco) {
        this.preco = preco;
    }

    public Double getSomaAvaliacoes() {
        return somaAvaliacoes;
    }

    public void setSomaAvaliacoes(Double somaAvaliacoes) {
        this.somaAvaliacoes = somaAvaliacoes;
    }

    public Integer getQuantidadeAvaliacoes() {
        return quantidadeAvaliacoes;
    }

    public void setQuantidadeAvaliacoes(Integer quantidadeAvaliacoes) {
        this.quantidadeAvaliacoes = quantidadeAvaliacoes;
    }
}
