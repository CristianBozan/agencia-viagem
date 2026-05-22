package br.senai.dsw.agenciaviagem.exception;

/**
 * Excecao lancada quando um recurso solicitado nao e encontrado.
 * Mapeada para HTTP 404 pelo GlobalExceptionHandler.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String mensagem) {
        super(mensagem);
    }
}
