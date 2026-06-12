package br.senai.dsw.agenciaviagem.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Dados de entrada para autenticacao (login).
 */
public class LoginRequestDTO {

    @NotBlank(message = "O username e obrigatorio")
    private String username;

    @NotBlank(message = "A senha e obrigatoria")
    private String password;

    public LoginRequestDTO() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
