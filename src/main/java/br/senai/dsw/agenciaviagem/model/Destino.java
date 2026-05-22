package br.senai.dsw.agenciaviagem.model;

/**
 * Entidade que representa um destino de viagem.
 * Armazena informacoes basicas do destino e mantem o controle da
 * media de avaliacoes a partir da soma das notas recebidas.
 */
public class Destino {

    private Long id;
    private String nome;
    private String localizacao;
    private String descricao;
    private Double preco;

    // Campos auxiliares para o calculo da media de avaliacoes
    private Double somaAvaliacoes;
    private Integer quantidadeAvaliacoes;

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
     * Se nao houver nenhuma avaliacao, retorna 0.0.
     */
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
