package br.senai.dsw.agenciaviagem.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * DTO para receber uma avaliacao de destino.
 * A nota deve estar entre 1 e 10.
 */
public class AvaliacaoDTO {

    @NotNull(message = "A nota e obrigatoria")
    @Min(value = 1, message = "A nota minima e 1")
    @Max(value = 10, message = "A nota maxima e 10")
    private Double nota;

    public AvaliacaoDTO() {
    }

    public AvaliacaoDTO(Double nota) {
        this.nota = nota;
    }

    public Double getNota() {
        return nota;
    }

    public void setNota(Double nota) {
        this.nota = nota;
    }
}
