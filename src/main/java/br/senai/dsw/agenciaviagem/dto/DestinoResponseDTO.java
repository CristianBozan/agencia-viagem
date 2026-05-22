package br.senai.dsw.agenciaviagem.dto;

import br.senai.dsw.agenciaviagem.model.Destino;

/**
 * DTO de saida para representar um destino na resposta da API.
 * Inclui a media de avaliacoes ja calculada.
 */
public class DestinoResponseDTO {

    private Long id;
    private String nome;
    private String localizacao;
    private String descricao;
    private Double preco;
    private Double mediaAvaliacoes;
    private Integer quantidadeAvaliacoes;

    public DestinoResponseDTO() {
    }

    public DestinoResponseDTO(Destino destino) {
        this.id = destino.getId();
        this.nome = destino.getNome();
        this.localizacao = destino.getLocalizacao();
        this.descricao = destino.getDescricao();
        this.preco = destino.getPreco();
        this.mediaAvaliacoes = destino.getMediaAvaliacoes();
        this.quantidadeAvaliacoes = destino.getQuantidadeAvaliacoes();
    }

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

    public Double getMediaAvaliacoes() {
        return mediaAvaliacoes;
    }

    public void setMediaAvaliacoes(Double mediaAvaliacoes) {
        this.mediaAvaliacoes = mediaAvaliacoes;
    }

    public Integer getQuantidadeAvaliacoes() {
        return quantidadeAvaliacoes;
    }

    public void setQuantidadeAvaliacoes(Integer quantidadeAvaliacoes) {
        this.quantidadeAvaliacoes = quantidadeAvaliacoes;
    }
}
