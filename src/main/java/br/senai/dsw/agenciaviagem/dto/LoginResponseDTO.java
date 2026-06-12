package br.senai.dsw.agenciaviagem.dto;

import java.util.List;

/**
 * Resposta de um login bem-sucedido. Devolve o token JWT e dados nao sensiveis
 * do usuario (nunca a senha).
 */
public class LoginResponseDTO {

    private String token;
    private String tipo = "Bearer";
    private String username;
    private List<String> perfis;

    public LoginResponseDTO() {
    }

    public LoginResponseDTO(String token, String username, List<String> perfis) {
        this.token = token;
        this.username = username;
        this.perfis = perfis;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<String> getPerfis() {
        return perfis;
    }

    public void setPerfis(List<String> perfis) {
        this.perfis = perfis;
    }
}
